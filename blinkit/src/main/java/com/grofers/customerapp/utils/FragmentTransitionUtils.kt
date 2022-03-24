package com.grofers.customerapp.utils

import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import com.grofers.customerapp.R

object FragmentTransitionUtil {
    @JvmStatic
    fun getForwardAnimatedFragmentTransaction(fragmentManager: FragmentManager): FragmentTransaction {
        return fragmentManager.beginTransaction()
            .setCustomAnimations(R.anim.slide_in_from_right, R.anim.slide_out_to_left)
    }

    @JvmStatic
    fun getBackwardAnimatedFragmentTransaction(fragmentManager: FragmentManager): FragmentTransaction {
        return fragmentManager.beginTransaction()
            .setCustomAnimations(R.anim.slide_in_from_left, R.anim.slide_out_to_right)
    }
}