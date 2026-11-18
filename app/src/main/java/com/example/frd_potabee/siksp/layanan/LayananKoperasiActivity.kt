package com.example.frd_potabee.siksp.layanan

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.frd_potabee.databinding.ActivityLayananKoperasiBinding

class LayananKoperasiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLayananKoperasiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLayananKoperasiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Tombol kembali pada Toolbar
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // 1. Data layanan koperasi (contoh)
        val daftarLayanan = listOf(
            LayananModel(
                "Simpanan Pokok",
                "Simpanan yang dibayarkan satu kali oleh anggota saat pertama kali bergabung menjadi anggota koperasi.",
                "Simpanan"
            ),
            LayananModel(
                "Simpanan Wajib",
                "Simpanan yang disetor anggota secara berkala dengan jumlah yang sama selama masih menjadi anggota.",
                "Simpanan"
            ),
            LayananModel(
                "Simpanan Sukarela",
                "Simpanan yang jumlah dan waktu setorannya ditentukan sendiri oleh anggota dan dapat diambil sewaktu-waktu.",
                "Simpanan"
            ),
            LayananModel(
                "Simpanan Berjangka",
                "Simpanan dengan jangka waktu tertentu dan hanya dapat diambil setelah jatuh tempo.",
                "Simpanan"
            ),
            LayananModel(
                "Pinjaman Konsumtif",
                "Pinjaman untuk memenuhi kebutuhan konsumsi anggota, seperti kebutuhan rumah tangga.",
                "Pinjaman"
            ),
            LayananModel(
                "Pinjaman Produktif",
                "Pinjaman modal untuk mengembangkan usaha atau kegiatan yang menghasilkan pendapatan.",
                "Pinjaman"
            ),
            LayananModel(
                "Pinjaman Darurat",
                "Pinjaman berjangka pendek untuk kebutuhan mendesak anggota.",
                "Pinjaman"
            ),
            LayananModel(
                "Pinjaman Pendidikan",
                "Pinjaman untuk membiayai kebutuhan pendidikan anggota atau keluarganya.",
                "Pinjaman"
            ),
            LayananModel(
                "Sisa Hasil Usaha (SHU)",
                "Pembagian keuntungan koperasi kepada anggota sesuai dengan jasa dan simpanannya dalam satu tahun buku.",
                "Layanan"
            )
        )

        // 2. Adapter + aksi saat item diklik
        val adapter = LayananAdapter(daftarLayanan) { layanan ->
            Toast.makeText(this, "Anda memilih ${layanan.nama}", Toast.LENGTH_SHORT).show()
        }

        // 3. Pasang ke RecyclerView (tampilan daftar ke bawah)
        binding.rvLayanan.layoutManager = LinearLayoutManager(this)
        binding.rvLayanan.adapter = adapter
    }
}