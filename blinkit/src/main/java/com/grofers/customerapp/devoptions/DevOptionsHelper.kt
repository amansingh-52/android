package com.grofers.customerapp.devoptions

import android.os.Bundle
import androidx.fragment.app.FragmentManager
import com.blinkit.blinkitCommonsKit.utils.extensions.showSafely

object DevOptionsHelper {

	fun showFragment(
		manager: FragmentManager,
	) {
		val arguments = Bundle()
		val fragment = DevOptionsFragment()
		fragment.arguments = arguments
		fragment.showSafely(manager, DevOptionsFragment.TAG)
	}
}
