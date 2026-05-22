package com.salmaamarir.aiscanner

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.salmaamarir.aiscanner.databinding.ActivityMapsBinding
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker

class MapsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMapsBinding
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance("https://aiscanner-843d4-default-rtdb.europe-west1.firebasedatabase.app/").reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Correction : Utilisation d'un SharedPreferences standard au lieu de PreferenceManager déprécié
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid_prefs", Context.MODE_PRIVATE))
        
        binding = ActivityMapsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.mapViewOSM.setMultiTouchControls(true)
        binding.mapViewOSM.controller.setZoom(12.0)
        
        // Centre sur Casablanca
        val startPoint = GeoPoint(33.5731, -7.5898)
        binding.mapViewOSM.controller.setCenter(startPoint)

        fetchScansAndAddMarkers()
    }

    private fun fetchScansAndAddMarkers() {
        val userId = auth.currentUser?.uid ?: return
        database.child("users").child(userId).child("scans")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for (scanSnapshot in snapshot.children) {
                        val scan = scanSnapshot.getValue(Scan::class.java)
                        if (scan?.latitude != null && scan.longitude != null) {
                            val marker = Marker(binding.mapViewOSM)
                            marker.position = GeoPoint(scan.latitude, scan.longitude)
                            marker.title = scan.label ?: "Objet"
                            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            binding.mapViewOSM.overlays.add(marker)
                        }
                    }
                    binding.mapViewOSM.invalidate()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    override fun onResume() {
        super.onResume()
        binding.mapViewOSM.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapViewOSM.onPause()
    }
}
