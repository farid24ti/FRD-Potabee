package com.example.frd_potabee.siksp.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.frd_potabee.databinding.ActivityOnboardingBinding
import com.example.frd_potabee.siksp.LoginActivity

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Daftar halaman onboarding
        val daftarHalaman = listOf(
            Onboarding1Fragment(),
            Onboarding2Fragment(),
            Onboarding3Fragment()
        )

        // 2. Pasang adapter ke ViewPager2 dan hubungkan titik indikator
        binding.viewPager.adapter = OnboardingFragmentAdapter(this, daftarHalaman)
        binding.dotIndicator.attachTo(binding.viewPager)

        // 3. Teks tombol: "Lewati" di halaman 1-2, "Mulai" di halaman terakhir
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                binding.btnMulai.text =
                    if (position == daftarHalaman.size - 1) "Mulai" else "Lewati"
            }
        })

        // 4. Tombol Lewati / Mulai -> selesai onboarding
        binding.btnMulai.setOnClickListener {
            selesaiOnboarding()
        }
    }

    private fun selesaiOnboarding() {
        // Simpan penanda agar onboarding tidak muncul lagi
        val appPref = getSharedPreferences("app_pref", MODE_PRIVATE)
        val editor = appPref.edit()
        editor.putBoolean("onboardingSelesai", true)
        editor.apply()

        // Lanjut ke halaman Login
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}