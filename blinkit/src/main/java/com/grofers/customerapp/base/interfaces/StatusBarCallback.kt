package com.grofers.customerapp.base.interfaces

import com.blinkit.blinkitCommonsKit.common.QdStatusBarConfig

interface StatusBarCallback {
    fun update(statusBarConfig: QdStatusBarConfig?)
}