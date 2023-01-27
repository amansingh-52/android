package com.grofers.customerapp.analyticsclient.appsflyer

import com.appsflyer.AFInAppEventParameterName
import com.appsflyer.AFInAppEventType
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.grofers.blinkitanalytics.base.mapper.EventNameMapper
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.customerapp.common.CommonLib
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
import com.grofers.quickdelivery.base.tracking.Constants
import com.zomato.commons.logging.ZCrashLogger
import org.json.JSONArray
import org.json.JSONObject

const val CONTENT_TYPE_PRODUCT = "product,local_service_business"

class AppsflyerEventMapper : EventNameMapper<String> {

    var propertyMapperConfig: HashMap<String, String> = HashMap()

    private var eventNameMappingConfig: HashMap<String, String> = HashMap()

    init {
        // Event Name Mapping
        eventNameMappingConfig[EventConstants.Name.PRODUCT_ADDED] = AFInAppEventType.ADD_TO_CART
        eventNameMappingConfig[EventConstants.Name.PRODUCT_VIEWED] = AFInAppEventType.CONTENT_VIEW
        eventNameMappingConfig[EventConstants.Name.ORDER_ACKNOWLEDGED] = AFInAppEventType.PURCHASE

        //  Generic Property Mapping
        propertyMapperConfig[EventConstants.Key.CURRENCY] = AFInAppEventParameterName.CURRENCY
        propertyMapperConfig[EventConstants.Key.ORDER_ID] = AFInAppEventParameterName.ORDER_ID
        propertyMapperConfig[EventConstants.Key.PRODUCT_ID] = AFInAppEventParameterName.CONTENT_ID
        propertyMapperConfig[EventConstants.Key.QUANTITY] = AFInAppEventParameterName.QUANTITY
    }

    override fun getEventName(key: String): String? {
        return eventNameMappingConfig[key]
    }

    fun getModifiedPropertyMap(
        eventName: String,
        eventProperties: Map<String, Any?>?
    ): Map<String, Any?> {
        val mappedEventProperties = HashMap<String, Any?>()

        eventProperties?.let {
            it.forEach { (key, value) ->
                if (propertyMapperConfig.contains(key)) {
                    val mappedKey = propertyMapperConfig[key]
                    if (mappedKey != null) {
                        mappedEventProperties[mappedKey] = value
                    }
                }
            }
            addEventSpecificProperties(eventName, eventProperties, mappedEventProperties)
        }
        return mappedEventProperties
    }

    fun isInAppEvent(key: String): Boolean {
        return eventNameMappingConfig.contains(key)
    }

    private fun addEventSpecificProperties(
        eventName: String,
        eventProperties: Map<String, Any?>,
        mappedEventProperties: HashMap<String, Any?>
    ) {
        when (eventName) {
            EventConstants.Name.PRODUCT_ADDED -> addPropertiesForProductAddedEvent(
                eventProperties,
                mappedEventProperties
            )
            EventConstants.Name.PRODUCT_VIEWED -> addPropertiesForProductViewedEvent(
                eventProperties,
                mappedEventProperties
            )
            EventConstants.Name.ORDER_ACKNOWLEDGED -> addPropertiesForOrderAcknowledgedEvent(
                eventProperties,
                mappedEventProperties
            )
        }
    }

    private fun addPropertiesForProductAddedEvent(
        eventProperties: Map<String, Any?>,
        mappedEventProperties: HashMap<String, Any?>
    ) {
        val contentId = getContentId(eventProperties[Constants.PRODUCT_ID])
        val price = eventProperties[EventConstants.Key.PRICE] ?: 0
        mappedEventProperties[AFInAppEventParameterName.CONTENT_ID] = contentId
        mappedEventProperties[AFInAppEventParameterName.CONTENT_TYPE] = CONTENT_TYPE_PRODUCT
        mappedEventProperties[AFInAppEventParameterName.CONTENT] = getAfProductContent(
            contentId,
            price,
             1
        )
        mappedEventProperties[AFInAppEventParameterName.PRICE] = price
    }

    private fun getAfProductContent(contentId: Any, price: Any?, quantity: Any?): String {
        val contentObj = JSONObject()
        val jsonArray = JSONArray()
        try {
            contentObj.put("id", contentId)
            quantity?.let {
                contentObj.put("quantity", it)
            }
            price?.let {
                contentObj.put("item_price", it)
            }
            jsonArray.put(contentObj)
        } catch (e: Exception) {
            ZCrashLogger.logAndPrintException(e)
        }
        return jsonArray.toString()
    }

    private fun addPropertiesForProductViewedEvent(
        eventProperties: Map<String, Any?>,
        mappedEventProperties: HashMap<String, Any?>
    ) {
        val contentId = getContentId(eventProperties[Constants.PRODUCT_ID])
        val price = eventProperties[EventConstants.Key.PRICE]
        mappedEventProperties[AFInAppEventParameterName.CONTENT_ID] = contentId
        mappedEventProperties[AFInAppEventParameterName.CONTENT_TYPE] = CONTENT_TYPE_PRODUCT
        mappedEventProperties[AFInAppEventParameterName.CONTENT] = getAfProductContent(
            contentId,
            price,
            eventProperties[EventConstants.Key.QUANTITY]
        )
        mappedEventProperties[AFInAppEventParameterName.PRICE] = price
    }

    private fun addPropertiesForOrderAcknowledgedEvent(
        eventProperties: Map<String, Any?>,
        mappedEventProperties: HashMap<String, Any?>
    ) {
        mappedEventProperties[AFInAppEventParameterName.CONTENT_ID] =
            eventProperties[Constants.CART_ID] ?: AnalyticsDefaultValue.STRING.value
        mappedEventProperties[AFInAppEventParameterName.CONTENT_TYPE] = CONTENT_TYPE_PRODUCT
        if (eventProperties.contains(Constants.PRICE)) {
            mappedEventProperties[AFInAppEventParameterName.REVENUE] =
                eventProperties[Constants.PRICE] as Float * 3.14
        }
    }

    private fun getContentId(productId: Any?): Any {
        val merchantId = PreferencesManager.get(CommonLib.MERCHANT_ID, "")
        if (productId != null && merchantId.isNotEmpty()) {
            return merchantId + "_" + productId
        }
        if (productId == null) {
            ZCrashLogger.logAndPrintException(Throwable("Product Id not Found"))
        }
        if (merchantId.isEmpty()) {
            ZCrashLogger.logAndPrintException(Throwable("Merchant Id not Found"))
        }
        return AnalyticsDefaultValue.STRING.value
    }
}