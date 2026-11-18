package com.example.frd_potabee.siksp.layanan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.frd_potabee.databinding.ItemLayananBinding

class LayananAdapter(
    private val daftarLayanan: List<LayananModel>,
    private val onItemClick: (LayananModel) -> Unit
) : RecyclerView.Adapter<LayananAdapter.LayananViewHolder>() {

    // ViewHolder: menyimpan view satu item agar bisa dipakai ulang
    inner class LayananViewHolder(val binding: ItemLayananBinding) :
        RecyclerView.ViewHolder(binding.root)

    // Membuat tampilan satu item dari item_layanan.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LayananViewHolder {
        val binding = ItemLayananBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return LayananViewHolder(binding)
    }

    // Mengisi data ke tampilan item sesuai posisinya
    override fun onBindViewHolder(holder: LayananViewHolder, position: Int) {
        val layanan = daftarLayanan[position]

        holder.binding.tvKategori.text = layanan.kategori
        holder.binding.tvNama.text = layanan.nama
        holder.binding.tvDeskripsi.text = layanan.deskripsi

        holder.binding.root.setOnClickListener {
            onItemClick(layanan)
        }
    }

    // Jumlah seluruh item
    override fun getItemCount(): Int = daftarLayanan.size
}