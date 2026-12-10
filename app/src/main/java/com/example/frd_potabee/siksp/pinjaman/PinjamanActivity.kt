package com.example.frd_potabee.siksp.pinjaman

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.frd_potabee.databinding.ActivityPinjamanBinding
import com.example.frd_potabee.databinding.DialogPinjamanBinding
import com.example.frd_potabee.siksp.data.Pinjaman
import com.example.frd_potabee.siksp.data.SupabaseClient
import com.example.frd_potabee.siksp.data.pesanGagal
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import retrofit2.Response

class PinjamanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPinjamanBinding
    private lateinit var adapter: PinjamanAdapter
    private var username: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPinjamanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        // Username pengguna yang sedang login
        val userPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        username = userPref.getString("username", "") ?: ""

        // RecyclerView + Adapter
        adapter = PinjamanAdapter(
            onEdit = { item -> tampilkanForm(item) },
            onDelete = { item -> konfirmasiHapus(item) }
        )
        binding.rvPinjaman.layoutManager = LinearLayoutManager(this)
        binding.rvPinjaman.adapter = adapter

        binding.btnTambah.setOnClickListener { tampilkanForm(null) }

        muatData()
    }

    // ===== READ: ambil data pinjaman dari Supabase =====
    private fun muatData() {
        binding.progress.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = SupabaseClient.service.getPinjaman("eq.$username")

                if (response.isSuccessful) {
                    val data = response.body() ?: emptyList()
                    adapter.setData(data)
                    binding.tvKosong.visibility =
                        if (data.isEmpty()) View.VISIBLE else View.GONE
                } else {
                    Log.e("SUPABASE", response.errorBody()?.string() ?: "-")
                    tampilkanPesan(response.pesanGagal())
                }
            } catch (e: Exception) {
                Log.e("SUPABASE", "Gagal terhubung", e)
                tampilkanPesan("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
            } finally {
                binding.progress.visibility = View.GONE
            }
        }
    }

    // ===== CREATE: ajukan pinjaman baru =====
    private fun tambah(data: Pinjaman) {
        jalankan("Pengajuan pinjaman berhasil ditambahkan") {
            SupabaseClient.service.tambahPinjaman(data)
        }
    }

    // ===== UPDATE: ubah pinjaman berdasarkan id =====
    private fun ubah(id: Long, data: Pinjaman) {
        jalankan("Pengajuan pinjaman berhasil diubah") {
            SupabaseClient.service.ubahPinjaman("eq.$id", data)
        }
    }

    // ===== DELETE: hapus pinjaman berdasarkan id =====
    private fun hapus(id: Long) {
        jalankan("Pengajuan pinjaman berhasil dihapus") {
            SupabaseClient.service.hapusPinjaman("eq.$id")
        }
    }

    // Menjalankan satu operasi (create/update/delete) lalu menyegarkan daftar
    private fun jalankan(pesanSukses: String, aksi: suspend () -> Response<Unit>) {
        lifecycleScope.launch {
            try {
                val response = aksi()

                if (response.isSuccessful) {
                    Toast.makeText(this@PinjamanActivity, pesanSukses, Toast.LENGTH_SHORT).show()
                    muatData()
                } else {
                    Log.e("SUPABASE", response.errorBody()?.string() ?: "-")
                    tampilkanPesan(response.pesanGagal())
                }
            } catch (e: Exception) {
                Log.e("SUPABASE", "Gagal terhubung", e)
                tampilkanPesan("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
            }
        }
    }

    // Form untuk Ajukan (item == null) atau Ubah (item berisi data lama)
    private fun tampilkanForm(item: Pinjaman?) {
        val form = DialogPinjamanBinding.inflate(layoutInflater)

        val daftarTenor = listOf(3, 6, 12, 24)
        form.spTenor.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            daftarTenor.map { "$it bulan" }
        )

        // Mode ubah: isi form dengan data lama
        if (item != null) {
            form.inputJumlah.setText(item.jumlah?.toString())
            form.spTenor.setSelection(daftarTenor.indexOf(item.tenor).coerceAtLeast(0))
            form.inputTujuan.setText(item.tujuan)
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (item == null) "Ajukan Pinjaman" else "Ubah Pengajuan")
            .setView(form.root)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {

                val jumlah = form.inputJumlah.text.toString().toLongOrNull()
                val tujuan = form.inputTujuan.text.toString().trim()

                if (jumlah == null || jumlah <= 0) {
                    form.inputJumlah.error = "Jumlah harus diisi dan lebih dari 0"
                    return@setOnClickListener
                }

                if (tujuan.isEmpty()) {
                    form.inputTujuan.error = "Tujuan harus diisi"
                    return@setOnClickListener
                }

                val data = Pinjaman(
                    username = if (item == null) username else null,
                    jumlah = jumlah,
                    tenor = daftarTenor[form.spTenor.selectedItemPosition],
                    tujuan = tujuan
                )

                dialog.dismiss()

                if (item == null) {
                    tambah(data)
                } else {
                    item.id?.let { ubah(it, data) }
                }
            }
        }

        dialog.show()
    }

    private fun konfirmasiHapus(item: Pinjaman) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Pengajuan")
            .setMessage("Apakah Anda yakin ingin menghapus pengajuan pinjaman ini?")
            .setPositiveButton("Ya") { dialog, _ ->
                dialog.dismiss()
                item.id?.let { hapus(it) }
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun tampilkanPesan(pesan: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Pemberitahuan")
            .setMessage(pesan)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}