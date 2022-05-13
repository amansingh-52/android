package com.grofers.customerapp.analyticsclient.segment

import com.segment.analytics.Properties

object EventConvertorFactory {

    fun convertToSegmentProperties(values: Map<String, Any?>?): Properties {
        val properties = Properties()
        values?.forEach {
            properties.putValue(it.key, it.value)
        }
        return properties
    }
}