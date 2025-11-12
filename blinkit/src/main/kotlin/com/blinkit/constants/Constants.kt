package com.blinkit.constants

object Constants {

	const val PLAY_STORE_PACKAGE_NAME = "com.grofers.customerapp"

	object Network {

		const val APP_CLIENT = "consumer_android"

		const val API_ENDPOINT = "https://api2.grofers.com"
		const val API_ENDPOINT_PREPROD = "https://api.blinkit.dev"

		const val DYNAMIC_API_HOST_CONFIG_ENDPOINT = "https://api.blinkit.com/config/domains"

		object Headers {

			const val APP_FLAVOR = "app_flavor"

			const val X_BISTRO_INSTALLED = "x-bistro-installed"
		}

		object LoggingInterceptor {

			const val CLASS_NAME = "com.blinkit.network.NetworkLogger"

			const val METHOD_NAME = "getNetworkLoggerInstance"
		}
	}

	object Analytics {

		const val IDENTIFY_TABLE_NAME = "blinkit_identify_events"
	}

	object Loader {

		const val PAGE_LOADER_LOTTIE = "loader/page.json"
		const val PAGINATION_LOADER_LOTTIE = "loader/pagination.json"
	}

	object Location {

		const val DEFAULT_TEMPLATE_NAME_PATH = "location/default_template.json"

		const val HOME_IMAGE = "https://cdn.grofers.com/layout-engine/v2/2025-01/address_home_icon_v4_1/light.png"
		const val WORK_IMAGE = "https://cdn.grofers.com/layout-engine/v2/2025-01/address_work_icon_v4_1/light.png"
		const val HOTEL_IMAGE = "https://cdn.grofers.com/layout-engine/v2/2025-01/address_hotel_icon_v4_1/light.png"
		const val FAMILY_IMAGE = "https://cdn.grofers.com/layout-engine/v2/2025-01/address_ofse_icon_v4_1/light.png"
		const val OTHER_IMAGE = "https://cdn.grofers.com/layout-engine/v2/2025-01/address_other_icon_v4_1/light.png"
		const val OTHER_BG_IMAGE = "https://cdn.grofers.com/layout-engine/v2/2025-01/address_other_icon_v4_1/light.png"

		const val CONFIRM_BG_IMAGE =
			"https://cdn.grofers.com/layout-engine/v2/2024-12/Location_different_location_v1/light.png"
	}

	object Login {

		const val LOTTIE_NAME = "login/background_lottie.json"
		const val LOTTIE_NAME_DARK = "login/background_lottie_dark.json"
		const val LOTTIE_ASPECT_RATIO = 0.81F

		const val DEFAULT_LOGIN_CLIENT_ID = "blinkit"
		const val LIT_LOGIN_CLIENT_ID = "blinkit_lit"
	}

	object Profile {

		const val LOGGED_IN_PAGE_PATH = "profile/logged_in_page.json"
		const val LOGGED_OUT_PAGE_PATH = "profile/logged_out_page.json"
		const val CW_PAGE_PATH = "profile/cw_page.json"
	}

	object DeleteAccount {

		const val FEEDBACK_PAGE_PATH = "delete_account/feedback_page.json"
		const val FEEDBACK_PAGE_PATH_V2 = "delete_account/feedback_page_v2.json"

		const val PRIVACY_PAGE_PATH = "delete_account/privacy_page.json"
		const val REASONS_PAGE_PATH = "delete_account/reasons_page.json"
	}

	object Crystal {

		const val WATERMARK_LOGO = "https://cdn.grofers.com/assets/ui/live_order/blinkit_logo.png"
		const val WATERMARK_HEIGHT = 30
		const val WATERMARK_ASPECT_RATIO = 3.8125F
	}
}
