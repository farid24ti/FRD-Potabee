package com.example.frd_potabee.siksp

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.example.frd_potabee.databinding.FragmentProfilBinding
import java.io.File

class ProfilFragment : Fragment() {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    private var username: String = ""
    private var nama: String = ""

    // File tempat kamera menyimpan hasil jepretan (penting!)
    private var fotoSementara: File? = null

    // Menangani hasil kamera
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val sementara = fotoSementara
        val tujuan = FotoProfil.fileFoto(requireContext(), username)

        if (result.resultCode == Activity.RESULT_OK &&
            sementara != null && tujuan != null &&
            sementara.exists() && sementara.length() > 0
        ) {
            // Foto baru menggantikan foto lama
            tujuan.delete()
            sementara.renameTo(tujuan)

            tampilkanFoto()
            Toast.makeText(requireContext(), "Foto profil berhasil diperbarui", Toast.LENGTH_SHORT).show()
        } else {
            // Dibatalkan: buang file sementara, foto lama tetap aman
            sementara?.delete()
        }
    }

    // Menangani jawaban izin kamera
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            bukaKamera()
        } else {
            Toast.makeText(requireContext(), "Izin kamera diperlukan untuk mengambil foto", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Data anggota dari SharedPreferences
        val userPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val akunPref = requireContext().getSharedPreferences("akun_pref", Context.MODE_PRIVATE)

        username = userPref.getString("username", "") ?: ""
        nama = userPref.getString("nama", username) ?: username

        // Email hanya ada jika login memakai akun yang didaftarkan
        val email = if (akunPref.getString("username", null) == username) {
            akunPref.getString("email", "-") ?: "-"
        } else {
            "-"
        }

        binding.txtNamaHeader.text = nama
        binding.txtNama.text = nama
        binding.txtUsername.text = username
        binding.txtEmail.text = email

        // 2. Tampilkan foto (atau inisial)
        tampilkanFoto()

        // 3. Tombol Ganti Foto -> cek izin -> buka kamera
        binding.btnGantiFoto.setOnClickListener {
            if (hasCameraPermission()) {
                bukaKamera()
            } else {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun tampilkanFoto() {
        FotoProfil.tampilkan(requireContext(), username, nama, binding.imgFoto, binding.tvInisial)
    }

    // Cek apakah izin kamera sudah diberikan
    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    // Membuka kamera dan menyimpan hasilnya ke file sementara
    private fun bukaKamera() {
        val file = FotoProfil.fileSementara(requireContext(), username)

        if (file == null) {
            Toast.makeText(requireContext(), "Penyimpanan tidak tersedia", Toast.LENGTH_SHORT).show()
            return
        }

        file.delete()
        fotoSementara = file

        val uri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            file
        )

        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, uri)
            addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        try {
            cameraLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireContext(), "Aplikasi kamera tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    // Hapus binding saat view dihancurkan untuk mencegah memory leak
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}