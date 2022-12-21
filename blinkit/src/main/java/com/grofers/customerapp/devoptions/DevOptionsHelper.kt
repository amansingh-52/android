package com.grofers.customerapp.devoptions

import android.os.Bundle
import androidx.fragment.app.FragmentManager

object DevOptionsHelper {
    fun showFragment(
        manager: FragmentManager,
    ) {
        val arguments = Bundle()
        val fragment = DevOptionsFragment()
        fragment.arguments = arguments
        fragment.show(manager, DevOptionsFragment.TAG)
    }
}