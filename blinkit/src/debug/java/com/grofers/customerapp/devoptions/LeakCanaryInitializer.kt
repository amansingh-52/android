package com.grofers.customerapp.devoptions

import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants
import leakcanary.LeakCanary

internal object LeakCanaryInitializer {

    fun configureLeakCanary() {
        setConfig(getLeakCanaryEnabledStatus())
    }

    private fun setConfig(shouldDump: Boolean) {
        LeakCanary.config = LeakCanary.config.run {
            copy(
                eventListeners = eventListeners,
                dumpHeap = shouldDump
            )
        }
        LeakCanary.showLeakDisplayActivityLauncherIcon(shouldDump)
    }

    fun getLeakCanaryEnabledStatus(): Boolean {
        return PreferencesManager.getBoolean(
            Constants.Common.PREF_KEY_IS_LEAK_CANARY_ENABLED,
            false
        )
    }
}
