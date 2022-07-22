package com.grofers.customerapp.analyticsclient.appsflyer

import com.appsflyer.AFInAppEventParameterName
import com.appsflyer.AFInAppEventType
import com.grofers.blinkitanalytics.base.mapper.EventNameMapper
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
import com.grofers.quickdelivery.base.tracking.Constants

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
        propertyMapperConfig[EventConstants.Key.TOTAL_PRICE] = AFInAppEventParameterName.REVENUE
        propertyMapperConfig[EventConstants.Key.CURRENCY] = AFInAppEventParameterName.CURRENCY
        propertyMapperConfig[EventConstants.Key.ORDER_ID] = AFInAppEventParameterName.ORDER_ID
        propertyMapperConfig[EventConstants.Key.PRODUCT_ID] = AFInAppEventParameterName.CONTENT_ID
        propertyMapperConfig[EventConstants.Key.PRICE] = AFInAppEventParameterName.PRICE
        propertyMapperConfig[EventConstants.Key.QUANTITY] = AFInAppEventParameterName.QUANTITY
    }

    override fun getEventName(key: String): String? {
        return eventNameMappingConfig[key]
    }

    fun getModifiedPropertyMap(eventName: String, eventProperties: Map<String, Any?>?): Map<String, Any?> {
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

    private fun addEventSpecificProperties(eventName: String, eventProperties: Map<String, Any?>, mappedEventProperties: HashMap<String, Any?>){
        when (eventName) {
            EventConstants.Name.PRODUCT_ADDED -> addPropertiesForProductAddedEvent(eventProperties, mappedEventProperties)
            EventConstants.Name.PRODUCT_VIEWED -> addPropertiesForProductViewedEvent(eventProperties, mappedEventProperties)
            EventConstants.Name.ORDER_ACKNOWLEDGED -> addPropertiesForOrderAcknowledgedEvent(eventProperties, mappedEventProperties)
        }
    }

    private fun addPropertiesForProductAddedEvent(eventProperties: Map<String, Any?>, mappedEventProperties: HashMap<String, Any?>){
        mappedEventProperties[AFInAppEventParameterName.CONTENT_ID] = eventProperties[Constants.PRODUCT_ID] ?: AnalyticsDefaultValue.STRING.value
        mappedEventProperties[AFInAppEventParameterName.CONTENT_TYPE] = CONTENT_TYPE_PRODUCT
    }

    private fun addPropertiesForProductViewedEvent(eventProperties: Map<String, Any?>, mappedEventProperties: HashMap<String, Any?>){
        mappedEventProperties[AFInAppEventParameterName.CONTENT_ID] = eventProperties[Constants.PRODUCT_ID] ?: AnalyticsDefaultValue.STRING.value
        mappedEventProperties[AFInAppEventParameterName.CONTENT_TYPE] = CONTENT_TYPE_PRODUCT
    }

    private fun addPropertiesForOrderAcknowledgedEvent(eventProperties: Map<String, Any?>, mappedEventProperties: HashMap<String, Any?>){
        mappedEventProperties[AFInAppEventParameterName.CONTENT_ID] = eventProperties[Constants.CART_ID] ?: AnalyticsDefaultValue.STRING.value
        if (eventProperties.contains(Constants.PRICE)) {
            mappedEventProperties[AFInAppEventParameterName.PRICE] = eventProperties[Constants.PRICE] as Float * 3.14
        } else {
            mappedEventProperties[AFInAppEventParameterName.PRICE] = AnalyticsDefaultValue.STRING.value
        }
    }
}