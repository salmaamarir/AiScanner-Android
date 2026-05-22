package com.salmaamarir.aiscanner

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.salmaamarir.aiscanner.databinding.ActivityHistoryBinding

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private val auth = FirebaseAuth.getInstance()
    // Utilisation de l'URL correcte pour la base de données
    private val database = FirebaseDatabase.getInstance("https://aiscanner-843d4-default-rtdb.europe-west1.firebasedatabase.app/").reference
    private val scanList = mutableListOf<Scan>()
    private lateinit var adapter: ScanHistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = ScanHistoryAdapter(scanList)
        binding.rvHistory.layoutManager = LinearLayoutManager(this)
        binding.rvHistory.adapter = adapter

        fetchScans()
    }

    private fun fetchScans() {
        val userId = auth.currentUser?.uid ?: return
        database.child("users").child(userId).child("scans")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    scanList.clear()
                    for (scanSnapshot in snapshot.children) {
                        val scan = scanSnapshot.getValue(Scan::class.java)
                        scan?.let { scanList.add(it) }
                    }
                    scanList.reverse() // Afficher le plus récent en premier
                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@HistoryActivity, "Erreur historique: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
