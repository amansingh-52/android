package com.grofers.customerapp.devoptions

import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants
import leakcanary.LeakCanary

internal object LeakCanaryInitializer {

    fun configureLeakCanary() {
        val enableStatus = getLeakCanaryEnabledStatus()
        LeakCanary.config = LeakCanary.config.run {
            copy(
                eventListeners = eventListeners,
                dumpHeap = enableStatus
            )
        }
        LeakCanary.showLeakDisplayActivityLauncherIcon(enableStatus)
    }

    fun getLeakCanaryEnabledStatus(): Boolean {
        return PreferencesManager.getBoolean(
            Constants.Common.PREF_KEY_IS_LEAK_CANARY_ENABLED,
            false
        )
    }
}
