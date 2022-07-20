package com.grofers.customerapp.ui.webviews

import com.blinkit.blinkitCommonsKit.models.base.QDBaseModel
import com.grofers.customerapp.utils.RemoteConfigUtils

data class QDCustomTabModel(
    val url: String?, val remoteConfigUtils: RemoteConfigUtils?,
) : QDBaseModel