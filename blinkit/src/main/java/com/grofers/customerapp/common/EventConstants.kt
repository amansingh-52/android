package com.grofers.customerapp.common

class EventConstants {

	/**
	 * make sure to add event schema in molde (https://github.com/grofers/molde) when adding a new event
	 */
	object Name {

		private const val VIEWED_SUFFIX = " Viewed"
		const val CLICKED_SUFFIX = " Clicked"

		const val ENTER_ADDRESS_DETAILS = "Enter Address Details"
		const val DELIVERY_ADDRESS_CHANGED = "Delivery Address Changed"

		// browsing
		const val CLEVERTAP_NOTIFICATION_VIEWED = "Clevertap Notification"
		const val CLEVERTAP_NOTIFICATION_CLICKED = "Clevertap Notification$CLICKED_SUFFIX"
		const val NOTIFICATION_VIEWED = "Notification$VIEWED_SUFFIX"
		const val NOTIFICATION_CLICKED = "Notification$CLICKED_SUFFIX"

		// InApp updates Dialog
		const val IN_APP_UPDATE_DIALOG_CLICK = "In App Update Click"
		const val IN_APP_UPDATE_DIALOG_SHOWN = "In App Update Shown"
		const val IN_APP_UPDATE_FAILED = "In App Update Failed"

		// Address
		const val MAP_PAGE_PIN_SHIFTED: String = "Map Pin Shifted"
		const val LOCATION_CHANGED = "Location Changed"
		const val LOCATION_SELECTED = "Location Selected"
		const val PICK_LOCALITY_CLICKED = "Pick Locality${CLICKED_SUFFIX}"
		const val MAP_WARNING_SHOWN = "Map Warning Shown"
		const val LOCATION_DISABLED_WARNING_SHOWN = "Location Disabled Warning Shown"
		const val LOCATION_DISABLED_WARNING_CLICKED = "Location Disabled Warning Clicked"
		const val IMPORT_ADDRESS_VISIT = "Import Address Visit"
		const val SHARE_ADDRESS_CLICKED = "Share Address Clicked"
		const val FAR_AWAY_ADDRESS_BOTTOM_SHEET_VISIT = "Far Away Address Bottom Sheet Visit"
		const val COUNTRY_SELECTION_BOTTOM_SHEET_VISIT = "Country Selection Bottom Sheet Visit"
		const val FAR_AWAY_LOCATION_CLICKED = "Far Away Location Clicked"
		const val NEAR_BY_LOCATION_CLICKED = "Near By Location Clicked"

		const val HTTP_ERROR = "Http Error"
	}

	object Key {

		object Global {

			// user
			const val USER_ID = "user_id"

			// Frontend Properties
			const val CART_ID = "cart_id"
			const val ORDER_STATE = "order_state"
		}

		const val SOURCE = "source"

		/** ID of the order */
		const val ORDER_ID = "order_id"

		/** Extra information to identify a widget/view on a page for a click/action event**/
		const val EVENT_SOURCE_IDENTIFIER = "event_source_identifier"

		/** Unique Readable Identifier of click on a page**/
		const val CLICK_SOURCE = "click_source"

		const val ADDRESS_ID = "address_id"

		const val ADDRESS_COUNT = "address_count"

		const val LOCATION_SELECTED = "location_selected"

		/** Enabled Features **/
		const val ENABLED_FEATURES_APP_LEVEL = "segment_enabled_features"

		const val POST_CHANGE_LATITUDE = "post_change_latitude"

		const val POST_CHANGE_LONGITUDE = "post_change_longitude"

		const val LOCATION_UPDATE_TYPE = "location_update_type"

		const val LOCATION_FETCH_ACCURACY = "location_fetch_accuracy"

		const val LOCATION_FETCH_ALTITUDE = "location_fetch_altitude"

		// App Permission
		const val TYPE = "type"

		const val MESSAGE = "message"

		const val DEVICE_LAT = "device_lat"

		const val DEVICE_LON = "device_lon"

		const val STATE = "state"
	}

	object Value {

		const val LOGIN_WITH_ZOMATO = "Login with Zomato"

		const val DUMMY_STRING = "#-NA"
		const val DUMMY_INT = -1
		const val NO = "NO"

		const val BODY = "body"
		const val CTA1 = "cta1"
		const val CTA2 = "cta2"
		const val SEARCH_RESULT = "search_result"
		const val DETECT_MY_LOCATION = "detect_my_location"
		const val RECENT_SEARCH = "recent_search"
		const val SAVED_ADDRESS = "saved_address"
		const val SAVED_ADDRESS_IN_SEARCH = "saved_address_in_search"
		const val RATING_BAR = "rating_bar"
		object DialogClickSource {

			const val POSITIVE_BUTTON = "positive_button"
			const val NEGATIVE_BUTTON = "negative_button"
		}

		object NotificationType {

			const val PUSH = "push"
		}
	}
}
