package com.grofers.customerapp.utils

import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.common.api.ApiConstants

object ApiUtils {
    fun getBuildVariant(): String {
        return if (BuildConfig.DEBUG) ApiConstants.VARIANT_DEBUG else ApiConstants.VARIANT_RELEASE
    }
}