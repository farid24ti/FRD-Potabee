package com.example.frd_potabee.siksp.pinjaman

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.frd_potabee.databinding.ItemPinjamanBinding
import com.example.frd_potabee.siksp.data.Pinjaman
import java.text.NumberFormat
import java.util.Locale

class PinjamanAdapter(
    private val onEdit: (Pinjaman) -> Unit,
    private val onDelete: (Pinjaman) -> Unit
) : RecyclerView.Adapter<PinjamanAdapter.PinjamanViewHolder>() {

    private var daftar: List<Pinjaman> = emptyList()

    inner class PinjamanViewHolder(val binding: ItemPinjamanBinding) :
        RecyclerView.ViewHolder(binding.root)

    // Mengganti seluruh data lalu menyegarkan daftar
    fun setData(data: List<Pinjaman>) {
        daftar = data
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PinjamanViewHolder {
        val binding = ItemPinjamanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PinjamanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PinjamanViewHolder, position: Int) {
        val item = daftar[position]
        val rupiah = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))

        with(holder.binding) {
            tvStatus.text = item.status ?: "Menunggu"
            tvJumlah.text = "Rp " + rupiah.format(item.jumlah ?: 0L)
            tvTenor.text = "Tenor ${item.tenor ?: 0} bulan"
            tvTujuan.text = "Tujuan: ${item.tujuan ?: "-"}"
            tvTanggal.text = item.createdAt?.take(10) ?: "-"

            btnEdit.setOnClickListener { onEdit(item) }
            btnHapus.setOnClickListener { onDelete(item) }
        }
    }

    override fun getItemCount(): Int = daftar.size
}