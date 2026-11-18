package com.example.frd_potabee.siksp.onboarding

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class OnboardingFragmentAdapter(
    activity: OnboardingActivity,
    private val fragments: List<Fragment>
) : FragmentStateAdapter(activity) {

    // Jumlah halaman
    override fun getItemCount(): Int = fragments.size

    // Fragment yang ditampilkan pada posisi tertentu
    override fun createFragment(position: Int): Fragment = fragments[position]
}