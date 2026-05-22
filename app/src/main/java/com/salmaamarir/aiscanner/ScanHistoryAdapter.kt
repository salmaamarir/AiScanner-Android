package com.salmaamarir.aiscanner

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.salmaamarir.aiscanner.databinding.ItemScanBinding
import java.text.SimpleDateFormat
import java.util.*

class ScanHistoryAdapter(private val scans: List<Scan>) :
    RecyclerView.Adapter<ScanHistoryAdapter.ScanViewHolder>() {

    class ScanViewHolder(val binding: ItemScanBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScanViewHolder {
        val binding = ItemScanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ScanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ScanViewHolder, position: Int) {
        val scan = scans[position]
        holder.binding.tvScanLabel.text = scan.label
        
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        holder.binding.tvScanDate.text = scan.timestamp?.let { sdf.format(Date(it)) } ?: "N/A"
        
        holder.binding.tvScanLocation.text = "Lat: ${scan.latitude}, Lon: ${scan.longitude}"

        if (!scan.imageBase64.isNullOrEmpty()) {
            val imageBytes = Base64.decode(scan.imageBase64, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
            Glide.with(holder.itemView.context)
                .load(bitmap)
                .into(holder.binding.ivScanImage)
        }
    }

    override fun getItemCount() = scans.size
}
