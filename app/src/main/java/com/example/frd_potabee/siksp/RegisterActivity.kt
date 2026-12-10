package com.example.frd_potabee.siksp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.frd_potabee.databinding.ActivityRegisterBinding
import com.example.frd_potabee.siksp.data.SupabaseClient
import com.example.frd_potabee.siksp.data.UserRequest
import com.example.frd_potabee.siksp.data.pesanGagal
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Tombol kembali pada Toolbar
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        val email = intent.getStringExtra("email") ?: ""
        binding.inputEmail.setText(email)

        // Tombol Daftar
        binding.btnDaftar.setOnClickListener {

            val nama = binding.inputNama.text.toString().trim()
            val username = binding.inputUsername.text.toString()
            val password = binding.inputPassword.text.toString()

            if (nama.isEmpty()) {
                binding.inputNama.error = "Nama lengkap harus diisi"
                binding.inputNama.requestFocus()
                return@setOnClickListener
            }

            if (username.isEmpty()) {
                binding.inputUsername.error = "Username harus diisi"
                binding.inputUsername.requestFocus()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                binding.inputPassword.error = "Password harus diisi"
                binding.inputPassword.requestFocus()
                return@setOnClickListener
            }

            if (password.length < 6) {
                binding.inputPassword.error = "Password minimal 6 karakter"
                binding.inputPassword.requestFocus()
                return@setOnClickListener
            }

            if (username.contains(" ")) {
                binding.inputUsername.error = "Username tidak boleh mengandung spasi"
                binding.inputUsername.requestFocus()
                return@setOnClickListener
            }

            // ===== INSERT KE TABEL users (SUPABASE) =====
            binding.btnDaftar.isEnabled = false

            lifecycleScope.launch {
                try {
                    val response = SupabaseClient.service.registerUser(
                        UserRequest(nama, email, username, password)
                    )

                    if (response.isSuccessful) {

                        // Simpan juga secara lokal (dipakai halaman Login)
                        val akunPref = getSharedPreferences("akun_pref", MODE_PRIVATE)
                        val editor = akunPref.edit()
                        editor.putString("nama", nama)
                        editor.putString("email", email)
                        editor.putString("username", username)
                        editor.putString("password", password)
                        editor.apply()

                        startActivity(
                            Intent(this@RegisterActivity, RegistrasiBerhasilActivity::class.java)
                        )
                        finish()

                    } else if (response.code() == 409) {
                        // username sudah ada di tabel users
                        binding.inputUsername.error = "Username sudah digunakan"
                        binding.inputUsername.requestFocus()

                    } else {
                        Log.e("SUPABASE", response.errorBody()?.string() ?: "-")
                        tampilkanDialog("Registrasi Gagal", response.pesanGagal())
                    }

                } catch (e: Exception) {
                    Log.e("SUPABASE", "Gagal terhubung", e)
                    tampilkanDialog(
                        "Registrasi Gagal",
                        "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."
                    )
                } finally {
                    binding.btnDaftar.isEnabled = true
                }
            }
        }

        // Kembali ke Login
        binding.txtLogin.setOnClickListener {
            finish()
        }
    }

    private fun tampilkanDialog(judul: String, pesan: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(judul)
            .setMessage(pesan)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}