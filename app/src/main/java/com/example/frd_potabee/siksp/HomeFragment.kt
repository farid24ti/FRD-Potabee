package com.example.frd_potabee.siksp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SimpleAdapter
import androidx.fragment.app.Fragment
import com.example.frd_potabee.R
import com.example.frd_potabee.databinding.FragmentHomeBinding
import com.example.frd_potabee.siksp.layanan.LayananKoperasiActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.frd_potabee.siksp.pinjaman.PinjamanActivity
import com.example.frd_potabee.siksp.simpanan.SimpananActivity

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Tampilkan nama pengguna dari SharedPreferences
        val sharedPref = requireContext()
            .getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val username = sharedPref.getString("username", "") ?: ""
        val nama = sharedPref.getString("nama", "Pengguna") ?: "Pengguna"
        binding.txtNama.text = nama

        // Foto profil di header (atau huruf inisial bila belum ada foto)
        FotoProfil.tampilkan(
            requireContext(), username, nama,
            binding.imgFotoHome, binding.tvInisialHome
        )

        // ===== GRID MENU (SimpleAdapter) =====
        // 1. Data menu: setiap item berupa Map (key -> nilai)
        val dataMenu = listOf(
            mapOf("ikon" to R.drawable.ic_nav_profil, "judul" to "Profil Saya"),
            mapOf("ikon" to R.drawable.ic_nav_info, "judul" to "Informasi Koperasi"),
            mapOf("ikon" to R.drawable.ic_kartu, "judul" to "Kartu Anggota"),
            mapOf("ikon" to R.drawable.ic_layanan, "judul" to "Layanan Koperasi"),
            mapOf("ikon" to R.drawable.ic_simpanan, "judul" to "Simpanan Saya"),
            mapOf("ikon" to R.drawable.ic_pinjaman, "judul" to "Pinjaman Saya")
        )

        // 2. SimpleAdapter: hubungkan key data (from) dengan id view item (to)
        val adapter = SimpleAdapter(
            requireContext(),
            dataMenu,
            R.layout.item_menu_grid,
            arrayOf("ikon", "judul"),
            intArrayOf(R.id.imgMenu, R.id.tvMenu)
        )
        binding.gridMenu.adapter = adapter

        // 3. Aksi saat salah satu menu di grid diklik
        binding.gridMenu.setOnItemClickListener { _, _, position, _ ->
            when (position) {
                0 -> (requireActivity() as BaseActivity).pilihMenu(R.id.nav_profil)
                1 -> (requireActivity() as BaseActivity).pilihMenu(R.id.nav_info)
                2 -> startActivity(Intent(requireContext(), KartuAnggotaActivity::class.java))
                3 -> startActivity(Intent(requireContext(), LayananKoperasiActivity::class.java))
                4 -> startActivity(Intent(requireContext(), SimpananActivity::class.java))
                5 -> startActivity(Intent(requireContext(), PinjamanActivity::class.java))
            }
        }

        // Logout: hapus sesi login lalu kembali ke halaman Login
        binding.btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin logout?")
                .setPositiveButton("Ya") { dialog, _ ->
                    val editor = sharedPref.edit()
                    editor.clear()
                    editor.apply()
                    dialog.dismiss()

                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    requireActivity().finish()
                }
                .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}