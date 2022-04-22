package com.grofers.customerapp.common.deeplink

import android.net.Uri
import com.grofers.quickdelivery.common.convertToNonNullableMap
import com.grofers.quickdelivery.common.deeplink.QDBaseModel
import com.zomato.commons.helpers.getSafely

/**
 * Created by sachin on 09/03/22.
 */
class BlinkitModelFetcher {
    fun getModel(uriString: String, extraParams: Map<String, Any>? = null): QDBaseModel? {
        val uri = Uri.parse(uriString)
        val hostPage: String? = if (uri.host!=PageConstant.GROCERY) uri.host else uri.pathSegments.getSafely(0)
        val queryParameters = uri.queryParameterNames.map {
            Pair(it, uri.getQueryParameter(it) as Any)
        }.toMap().convertToNonNullableMap().toMutableMap().apply {
            extraParams?.let { putAll(it) }
        }
        return when (hostPage) {
//            PageConstant.LOGIN -> ActivityLogin.getModel(queryParameters)
            else -> null
        }
    }
}