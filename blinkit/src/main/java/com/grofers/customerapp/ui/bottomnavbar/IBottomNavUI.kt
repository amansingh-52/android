package com.grofers.customerapp.ui.bottomnavbar

import android.content.Context
import com.grofers.quickdelivery.config.response.BottomTabData

interface IBottomNavUI {

	fun onTabClicked(context: Context, data: BottomTabData) {}
	fun onTabSelected(position: Int, data: BottomTabData, animate: Boolean) {}
	fun onTabReselected(position: Int, data: BottomTabData) {}
}
