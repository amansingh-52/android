package com.grofers.customerapp.utils

import com.blinkit.blinkitCommonsKit.init.BlinkitCommonsKitInit
import com.blinkit.blinkitCommonsKit.utils.CommonUtils

object AppInfoUtils {

	private const val PACKAGE_NAME_BLINKIT = "com.grofers.customerapp"
	private const val PACKAGE_NAME_LIT = "com.grofers.customerapp.lit"
	private const val APP_NAME_BLINKIT = "blinkit"
	private const val APP_NAME_LIT = "lit"

	fun getAppInstalledList(): ArrayList<String?> = getOrgPackageNameMap().filter { (packageName, _) ->
		CommonUtils.isPackageInstalled(BlinkitCommonsKitInit.applicationContext, packageName)
	}.mapTo(ArrayList()) { it.value }

	private fun getOrgPackageNameMap() = hashMapOf<String, String>().apply {

		getOrgPackagesList().forEach { packageName ->
			when (packageName) {
				PACKAGE_NAME_BLINKIT -> APP_NAME_BLINKIT
				PACKAGE_NAME_LIT -> APP_NAME_LIT
				else -> null
			}?.also { appName ->
				this[packageName] = appName
			}
		}
	}

	private fun getOrgPackagesList() = listOf(
		PACKAGE_NAME_BLINKIT, PACKAGE_NAME_LIT
	)
}
