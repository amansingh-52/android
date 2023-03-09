package com.grofers.customerapp.utils.appupdateutil

import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle

interface AppUpdateInterface {
    fun init(lifecycle: Lifecycle, activity: FragmentActivity)
    fun checkForUpdate(isForceUpdate: Boolean, allowMultipleChecks: Boolean = false)
    fun handleActivityResult(resultCode: Int)
}