package com.example.frd_potabee.siksp.simpanan

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.frd_potabee.databinding.ActivitySimpananBinding
import com.example.frd_potabee.databinding.DialogSimpananBinding
import com.example.frd_potabee.siksp.data.Simpanan
import com.example.frd_potabee.siksp.data.SupabaseClient
import com.example.frd_potabee.siksp.data.pesanGagal
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import retrofit2.Response

class SimpananActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySimpananBinding
    private lateinit var adapter: SimpananAdapter
    private var username: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySimpananBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        // Username pengguna yang sedang login
        val userPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        username = userPref.getString("username", "") ?: ""

        // RecyclerView + Adapter
        adapter = SimpananAdapter(
            onEdit = { item -> tampilkanForm(item) },
            onDelete = { item -> konfirmasiHapus(item) }
        )
        binding.rvSimpanan.layoutManager = LinearLayoutManager(this)
        binding.rvSimpanan.adapter = adapter

        binding.btnTambah.setOnClickListener { tampilkanForm(null) }

        muatData()
    }

    // ===== READ: ambil data simpanan dari Supabase =====
    private fun muatData() {
        binding.progress.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = SupabaseClient.service.getSimpanan("eq.$username")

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

    // ===== CREATE: tambah simpanan baru =====
    private fun tambah(data: Simpanan) {
        jalankan("Simpanan berhasil ditambahkan") {
            SupabaseClient.service.tambahSimpanan(data)
        }
    }

    // ===== UPDATE: ubah simpanan berdasarkan id =====
    private fun ubah(id: Long, data: Simpanan) {
        jalankan("Simpanan berhasil diubah") {
            SupabaseClient.service.ubahSimpanan("eq.$id", data)
        }
    }

    // ===== DELETE: hapus simpanan berdasarkan id =====
    private fun hapus(id: Long) {
        jalankan("Simpanan berhasil dihapus") {
            SupabaseClient.service.hapusSimpanan("eq.$id")
        }
    }

    // Menjalankan satu operasi (create/update/delete) lalu menyegarkan daftar
    private fun jalankan(pesanSukses: String, aksi: suspend () -> Response<Unit>) {
        lifecycleScope.launch {
            try {
                val response = aksi()

                if (response.isSuccessful) {
                    Toast.makeText(this@SimpananActivity, pesanSukses, Toast.LENGTH_SHORT).show()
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

    // Form untuk Tambah (item == null) atau Ubah (item berisi data lama)
    private fun tampilkanForm(item: Simpanan?) {
        val form = DialogSimpananBinding.inflate(layoutInflater)

        val daftarJenis = listOf("Simpanan Pokok", "Simpanan Wajib", "Simpanan Sukarela")
        form.spJenis.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, daftarJenis
        )

        // Mode ubah: isi form dengan data lama
        if (item != null) {
            form.spJenis.setSelection(daftarJenis.indexOf(item.jenis).coerceAtLeast(0))
            form.inputJumlah.setText(item.jumlah?.toString())
            form.inputKeterangan.setText(item.keterangan)
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (item == null) "Tambah Simpanan" else "Ubah Simpanan")
            .setView(form.root)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {

                val jumlah = form.inputJumlah.text.toString().toLongOrNull()
                if (jumlah == null || jumlah <= 0) {
                    form.inputJumlah.error = "Jumlah harus diisi dan lebih dari 0"
                    return@setOnClickListener
                }

                val data = Simpanan(
                    username = if (item == null) username else null,
                    jenis = form.spJenis.selectedItem.toString(),
                    jumlah = jumlah,
                    keterangan = form.inputKeterangan.text.toString().trim()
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

    private fun konfirmasiHapus(item: Simpanan) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Simpanan")
            .setMessage("Apakah Anda yakin ingin menghapus data simpanan ini?")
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