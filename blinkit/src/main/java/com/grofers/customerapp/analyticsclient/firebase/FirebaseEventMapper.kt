package com.grofers.customerapp.analyticsclient.firebase

import android.os.Bundle
import android.os.Parcelable
import com.blinkit.blinkitCommonsKit.utils.extensions.toBundle
import com.blinkit.blinkitCommonsKit.utils.extensions.toDoubleOrZero
import com.google.firebase.analytics.FirebaseAnalytics.Event
import com.google.firebase.analytics.FirebaseAnalytics.Param
import com.grofers.blinkitanalytics.base.mapper.EventNameMapper
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.quickdelivery.base.tracking.Constants

class FirebaseEventMapper: EventNameMapper<String> {

	var propertyMapperConfig: HashMap<String, String> = HashMap()

	private var eventNameMappingConfig: HashMap<String, String> = HashMap()

	init {
		eventNameMappingConfig[EventConstants.Name.PRODUCT_ADDED] = Event.ADD_TO_CART
		eventNameMappingConfig[EventConstants.Name.PRODUCT_VIEWED] = Event.VIEW_ITEM

		propertyMapperConfig[Constants.PRODUCT_ID] = Param.ITEM_ID
		propertyMapperConfig[Constants.NAME] = Param.ITEM_NAME
		propertyMapperConfig[Constants.BRAND] = Param.ITEM_BRAND
		propertyMapperConfig[Constants.L0_CATEGORY] = Param.ITEM_CATEGORY
		propertyMapperConfig[Constants.L1_CATEGORY] = Param.ITEM_CATEGORY2
		propertyMapperConfig[Constants.L2_CATEGORY] = Param.ITEM_CATEGORY3
		propertyMapperConfig[Constants.PTYPE] = Param.ITEM_CATEGORY4
		propertyMapperConfig[Constants.PRICE] = Param.PRICE
		propertyMapperConfig[Constants.QUANTITY] = Param.QUANTITY
	}

	override fun getEventName(key: String): String? {
		return eventNameMappingConfig[key]
	}

	fun getModifiedPropertyBundle(
		eventName: String, eventProperties: Map<String, Any?>?
	): Bundle? {

		val mappedEventProperties =
			eventProperties?.filterKeys { propertyMapperConfig.contains(it) }?.mapNotNull { (key, value) ->
				propertyMapperConfig[key]?.let { mappedKey ->
					mappedKey to value
				}
			}?.associateTo(HashMap()) { it } ?: return null

		addEventSpecificProperties(eventName, eventProperties, mappedEventProperties)

		return getFirebaseDocSpecificFormattedBundle(eventName, eventProperties, mappedEventProperties)
	}

	private fun getFirebaseDocSpecificFormattedBundle(
		eventName: String, eventProperties: Map<String, Any?>?, mappedEventProperties: HashMap<String, Any?>
	): Bundle? = when (eventName) {
		EventConstants.Name.PRODUCT_ADDED, EventConstants.Name.PRODUCT_VIEWED -> getBundleForProductEvents(
			eventName, eventProperties, mappedEventProperties
		)
		else -> null
	}

	private fun addEventSpecificProperties(
		eventName: String, eventProperties: Map<String, Any?>, mappedEventProperties: HashMap<String, Any?>
	) {
		when (eventName) {
			EventConstants.Name.PRODUCT_ADDED, EventConstants.Name.PRODUCT_VIEWED -> addPropertiesForProductEvent(
				eventProperties, mappedEventProperties
			)
			else -> {}
		}
	}

	private fun addPropertiesForProductEvent(
		eventProperties: Map<String, Any?>, mappedEventProperties: HashMap<String, Any?>
	) {
		if (mappedEventProperties[Param.ITEM_ID] == null) {
			mappedEventProperties[Param.ITEM_ID] =
				eventProperties["${EventConstants.Key.Prefix.CHILD}${EventConstants.Key.WIDGET_ID}"]
		}

		if (mappedEventProperties[Param.ITEM_NAME] == null) {
			mappedEventProperties[Param.ITEM_NAME] =
				eventProperties["${EventConstants.Key.Prefix.CHILD}${EventConstants.Key.WIDGET_TITLE}"]
		}
	}

	private fun getBundleForProductEvents(
		eventName: String, eventProperties: Map<String, Any?>?, mappedEventProperties: HashMap<String, Any?>
	) = Bundle().apply {
		eventProperties?.get(EventConstants.Key.CURRENCY)?.let {
			putString(Param.CURRENCY, eventProperties[EventConstants.Key.CURRENCY].toString())
		}
		putParcelableArray(Param.ITEMS, arrayOf<Parcelable>(mappedEventProperties.toBundle()))
		putDouble(Param.VALUE, eventProperties?.get(EventConstants.Key.PRICE).toDoubleOrZero())
	}

}
