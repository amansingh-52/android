package com.grofers.customerapp.ui.webviews

import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.common.deeplink.QDBaseModel

data class QDCustomTabModel(
    val url: String?, val remoteConfigUtils: RemoteConfigUtils?,
) : QDBaseModel