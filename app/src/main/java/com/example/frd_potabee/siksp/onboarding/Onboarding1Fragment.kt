package com.example.frd_potabee.siksp.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.frd_potabee.R
import com.example.frd_potabee.databinding.FragmentOnboardingBinding

class Onboarding1Fragment : Fragment() {

    private var _binding: FragmentOnboardingBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Background, logo, judul, dan deskripsi halaman 1
        binding.root.setBackgroundColor(
            ContextCompat.getColor(requireContext(), R.color.siksp_primary)
        )
        binding.imgLogo.setImageResource(R.drawable.logo_siksp)
        binding.tvJudul.text = "Selamat Datang di SI-KSP Mobile"
        binding.tvDeskripsi.text =
            "Aplikasi koperasi simpan pinjam yang membantu Anda mengelola keanggotaan dan layanan koperasi dengan lebih mudah."
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}