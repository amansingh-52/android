package com.grofers.customerapp.base.interfaces

import com.grofers.quickdelivery.common.QdStatusBarConfig

interface StatusBarCallback {
    fun update(statusBarConfig: QdStatusBarConfig?)
}