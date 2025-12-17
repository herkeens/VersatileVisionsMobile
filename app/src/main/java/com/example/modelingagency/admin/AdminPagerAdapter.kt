package com.example.modelingagency.admin

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.modelingagency.admin.fragment.AdminCastingsFragment
import com.example.modelingagency.admin.fragment.AdminTrainingsFragment
import com.example.modelingagency.admin.fragment.AdminMessagesFragment
import com.example.modelingagency.admin.fragment.AdminApplicationsFragment
import com.example.modelingagency.admin.fragment.AdminCastingApplicationsFragment

class AdminPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    private val castingsFragment = AdminCastingsFragment()
    private val trainingsFragment = AdminTrainingsFragment()
    private val messagesFragment = AdminMessagesFragment()
    private val castingApplicationsFragment = AdminCastingApplicationsFragment()
    private val applicationsFragment = AdminApplicationsFragment()

    override fun getItemCount(): Int = 5

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> castingsFragment
            1 -> trainingsFragment
            2 -> messagesFragment
            3 -> castingApplicationsFragment
            4 -> applicationsFragment
            else -> castingsFragment
        }
    }

    fun getCastingsFragment(): AdminCastingsFragment = castingsFragment
    fun getTrainingsFragment(): AdminTrainingsFragment = trainingsFragment
    fun getMessagesFragment(): AdminMessagesFragment = messagesFragment
    fun getApplicationsFragment(): AdminApplicationsFragment = applicationsFragment
    fun getCastingApplicationsFragment(): AdminCastingApplicationsFragment = castingApplicationsFragment
}
