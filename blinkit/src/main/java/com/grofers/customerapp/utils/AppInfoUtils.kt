package com.grofers.customerapp.utils

import com.blinkit.blinkitCommonsKit.R
import com.blinkit.blinkitCommonsKit.init.BlinkitCommonsKitInit
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.zomato.commons.helpers.ResourceUtils

object AppInfoUtils {

	private const val PACKAGE_NAME_BLINKIT = "com.grofers.customerapp"
	private const val PACKAGE_NAME_LIT = "com.grofers.customerapp.lit"
	private const val APP_NAME_BLINKIT = "blinkit"
	private const val APP_NAME_LIT = "lit"
	private const val APP_NAME_ZOMATO = "zomato"

	fun getAppInstalledList(): List<String?> {
		return getOrgPackageNameMap().filter { (packageName, _) ->
			CommonUtils.isPackageInstalled(BlinkitCommonsKitInit.applicationContext, packageName)
		}.map { it.value }.sorted()
	}

	private fun getOrgPackageNameMap() = hashMapOf<String, String>().apply {

		getOrgPackagesList().forEach { packageName ->
			when (packageName) {
				PACKAGE_NAME_BLINKIT -> APP_NAME_BLINKIT
				PACKAGE_NAME_LIT -> APP_NAME_LIT
				ResourceUtils.getString(R.string.package_name_zomato) -> APP_NAME_ZOMATO
				else -> null
			}?.also { appName ->
				this[packageName] = appName
			}
		}
	}

	private fun getOrgPackagesList() = listOf(
		PACKAGE_NAME_BLINKIT, PACKAGE_NAME_LIT, ResourceUtils.getString(R.string.package_name_zomato)
	)
}
