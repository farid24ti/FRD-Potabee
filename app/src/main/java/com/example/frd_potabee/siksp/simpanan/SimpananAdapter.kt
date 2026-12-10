package com.example.frd_potabee.siksp.simpanan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.frd_potabee.databinding.ItemSimpananBinding
import com.example.frd_potabee.siksp.data.Simpanan
import java.text.NumberFormat
import java.util.Locale

class SimpananAdapter(
    private val onEdit: (Simpanan) -> Unit,
    private val onDelete: (Simpanan) -> Unit
) : RecyclerView.Adapter<SimpananAdapter.SimpananViewHolder>() {

    private var daftar: List<Simpanan> = emptyList()

    inner class SimpananViewHolder(val binding: ItemSimpananBinding) :
        RecyclerView.ViewHolder(binding.root)

    // Mengganti seluruh data lalu menyegarkan daftar
    fun setData(data: List<Simpanan>) {
        daftar = data
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SimpananViewHolder {
        val binding = ItemSimpananBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SimpananViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SimpananViewHolder, position: Int) {
        val item = daftar[position]
        val rupiah = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))

        with(holder.binding) {
            tvJenis.text = item.jenis
            tvJumlah.text = "Rp " + rupiah.format(item.jumlah ?: 0L)
            tvKeterangan.text = item.keterangan
            tvKeterangan.visibility =
                if (item.keterangan.isNullOrEmpty()) View.GONE else View.VISIBLE
            tvTanggal.text = item.createdAt?.take(10) ?: "-"

            btnEdit.setOnClickListener { onEdit(item) }
            btnHapus.setOnClickListener { onDelete(item) }
        }
    }

    override fun getItemCount(): Int = daftar.size
}