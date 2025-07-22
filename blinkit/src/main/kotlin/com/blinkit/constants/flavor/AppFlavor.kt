package com.blinkit.constants.flavor

import com.blinkit.BuildConfig

enum class AppFlavor(val flavor: String, val shouldSendInHeaders: Boolean) {

	LIT("lit", true),
	BETA("beta", true),
	NORMAL("normal", false),
	DEV("dev", false);

	companion object {

		val current: AppFlavor
			get() = entries.first { it.flavor == BuildConfig.FLAVOR }
	}
}
