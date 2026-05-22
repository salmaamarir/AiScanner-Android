package com.salmaamarir.aiscanner

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.salmaamarir.aiscanner.databinding.ActivityScanBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class ScanActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityScanBinding
    private var imageCapture: ImageCapture? = null
    private lateinit var cameraExecutor: ExecutorService
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var tts: TextToSpeech
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance(
        "https://aiscanner-843d4-default-rtdb.europe-west1.firebasedatabase.app/"
    ).reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tts = TextToSpeech(this, this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        cameraExecutor = Executors.newSingleThreadExecutor()

        if (allPermissionsGranted()) {
            startCamera()
        } else {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS)
        }

        binding.btnCapture.setOnClickListener { takePhoto() }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.ENGLISH
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.previewView.surfaceProvider)
            }
            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture
                )
            } catch (e: Exception) {
                Log.e("ScanActivity", "Binding failed", e)
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        val imageCapture = imageCapture ?: return
        imageCapture.takePicture(
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val bitmap = image.toBitmap()
                    image.close()
                    classifyAndSave(bitmap)
                }
                override fun onError(exc: ImageCaptureException) {
                    Toast.makeText(baseContext, "Capture failed", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun classifyAndSave(bitmap: Bitmap) {
        val image = InputImage.fromBitmap(bitmap, 0)
        val labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)

        labeler.process(image)
            .addOnSuccessListener { labels ->
                val label = if (labels.isNotEmpty()) {
                    val top = labels[0]
                    "${top.text} (${(top.confidence * 100).toInt()}%)"
                } else {
                    "Unknown Object"
                }

                runOnUiThread {
                    binding.tvResult.text = "Result: $label"
                }

                tts.speak("Object detected: ${labels.firstOrNull()?.text ?: "unknown"}",
                    TextToSpeech.QUEUE_FLUSH, null, null)

                getLocationAndSave(bitmap, label)
            }
            .addOnFailureListener { e ->
                Log.e("ScanActivity", "ML Kit error: ${e.message}")
                getLocationAndSave(bitmap, "Unknown Object")
            }
    }

    private fun getLocationAndSave(bitmap: Bitmap, label: String) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            saveToFirebase(label, 0.0, 0.0, bitmap)
            return
        }
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            val lat = location?.latitude ?: 0.0
            val lon = location?.longitude ?: 0.0
            runOnUiThread {
                binding.tvLocation.text = "Lat: $lat, Lon: $lon"
            }
            saveToFirebase(label, lat, lon, bitmap)
        }.addOnFailureListener {
            saveToFirebase(label, 0.0, 0.0, bitmap)
        }
    }

    private fun saveToFirebase(label: String, lat: Double, lon: Double, bitmap: Bitmap) {
        val userId = auth.currentUser?.uid ?: return
        val scanRef = database.child("users").child(userId).child("scans").push()
        val scanId = scanRef.key ?: return

        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 30, baos)
        val imageBase64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)

        val scanData = hashMapOf(
            "id" to scanId,
            "label" to label,
            "latitude" to lat,
            "longitude" to lon,
            "timestamp" to System.currentTimeMillis(),
            "imageBase64" to imageBase64
        )

        scanRef.setValue(scanData)
            .addOnSuccessListener {
                runOnUiThread {
                    Toast.makeText(this, "Scan saved to Firebase: $label", Toast.LENGTH_LONG).show()
                }
                // Also send to REST API
                sendToApi(label, lat, lon, imageBase64)
            }
            .addOnFailureListener { e ->
                runOnUiThread {
                    Toast.makeText(this, "Firebase Save failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun sendToApi(label: String, lat: Double, lon: Double, imageBase64: String) {
        val userId = auth.currentUser?.uid ?: return
        val scanRequest = ScanRequest(label, lat, lon, imageBase64, userId)

        RetrofitClient.instance.saveScan(scanRequest).enqueue(object : Callback<ScanResponse> {
            override fun onResponse(call: Call<ScanResponse>, response: Response<ScanResponse>) {
                if (response.isSuccessful) {
                    Log.d("ScanActivity", "API Success: ${response.body()?.message}")
                } else {
                    Log.e("ScanActivity", "API Error: ${response.code()} ${response.message()}")
                }
            }

            override fun onFailure(call: Call<ScanResponse>, t: Throwable) {
                Log.e("ScanActivity", "API Failure: ${t.message}")
            }
        })
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (allPermissionsGranted()) startCamera()
            else {
                Toast.makeText(this, "Permissions not granted.", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
        tts.shutdown()
    }

    companion object {
        private const val REQUEST_CODE_PERMISSIONS = 10
        private val REQUIRED_PERMISSIONS = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }
}
