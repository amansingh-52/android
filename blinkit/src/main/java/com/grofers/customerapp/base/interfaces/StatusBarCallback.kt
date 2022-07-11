package com.grofers.customerapp.base.interfaces

import com.blinkit.blinkitCommonsKit.models.QdStatusBarConfig

interface StatusBarCallback {
    fun update(statusBarConfig: QdStatusBarConfig?)
}