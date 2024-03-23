package com.grofers.customerapp.common;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.provider.BaseColumns;
import android.text.TextUtils;
import android.util.DisplayMetrics;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.grofers.customerapp.BuildConfig;
import com.grofers.customerapp.ui.screens.login.models.Verification;

import timber.log.Timber;

/**
 * Created by satyamkrishna on 06/12/14.
 */

public class CommonLib {

	public static final String APP_VERSION_NAME = BuildConfig.VERSION_NAME;
	public static final String DEEPLINK_BRAND_SUGGESTION_TYPE = "5";
	public static final String AF_DP = "af_dp";
	public static final String DEEPLINK_SUB_1 = "deep_link_sub1";
	public static final float PI = 3.14159f;
	public static final String DEFAULT = "-NA-";
	public static final String COLLECTION_ID = "collection_id";
	public static final String COLLECTION_CAT_ID = "cat";
	public static final String LISITNG_PRIMARY_CAT_ID = "l0_cat";
	public static final String LISITNG_SECONDARY_CAT_ID = "l1_cat";
	public static final String MERCHANT_ID = "merchant_id";

	/**
	 * The name of the SharedPreferences file
	 */

	public static final long MS_IN_SECOND = 1000;
	public static final long MINUTE = 60 * MS_IN_SECOND;
	public static final long HOUR = 60 * MINUTE;
	public static final long DAY = 24 * HOUR;
	public static final String EMPTY_STRING = "";
	public static final int PHONE_NUMBER_LENGTH = 10;
	public static final String CUSTOM_HANDLING = "custom_handling";
	public static final String COLLECT_REWARDS = "collect_rewards";
	public static final String NU_REFERRAL = "nu_referral";
	public static final String REQUIRES_LOGIN = "requires_login";
	public static final String USECASE = "use_case";
	private final static int PLAY_SERVICES_RESOLUTION_REQUEST = 10000;
	/**
	 * The constant LOG_TAG.
	 */
	private static final String LOG_TAG = CommonLib.class.getSimpleName();

	public static float convertDpToPixel(float dp, Context context) {
		Resources resources = context.getResources();
		DisplayMetrics metrics = resources.getDisplayMetrics();
		return dp * (metrics.densityDpi / 160f);
	}

	/**
	 * converts an integer to device independent density pixel
	 *
	 * @param context is the application context
	 * @param dps     is the
	 *                to be converted
	 * @return screen independent density pixels
	 */
	public static int getDensityPixels(Context context, int dps) {
		final float scale = context.getResources().getDisplayMetrics().density;
		return (int) (dps * scale + 0.5f);
	}

	/**
	 * Gets screen width.
	 *
	 * @param context the context
	 * @return the screen width
	 */
	public static int getScreenWidth(Context context) {
		DisplayMetrics metrics = context.getResources().getDisplayMetrics();
		return metrics.widthPixels;
	}

	/**
	 * Gets screen height.
	 *
	 * @param context the context
	 * @return the screen height
	 */
	public static int getScreenHeight(Context context) {
		DisplayMetrics metrics = context.getResources().getDisplayMetrics();
		return metrics.heightPixels;
	}

	/**
	 * Check the device to make sure it has the Google Play Services APK. If
	 * it doesn't, display a dialog that allows users to download the APK from
	 * the Google Play Store or enable it in the device's system settings.
	 */
	public static boolean checkPlayServices(final Context context) {
		try {
			final GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
			final int resultCode = googleApiAvailability.isGooglePlayServicesAvailable(context);
			if (resultCode != ConnectionResult.SUCCESS) {
				if (googleApiAvailability.isUserResolvableError(resultCode)) {
					Timber.tag(LOG_TAG).e(new Exception("Google Play Services out of date"));
					if (context instanceof Activity) {
						((Activity) context).runOnUiThread(() -> {
							try {
								Dialog dialog = googleApiAvailability.getErrorDialog((Activity) context, resultCode,
									PLAY_SERVICES_RESOLUTION_REQUEST);
								if (dialog != null) dialog.show();
							} catch (Exception e) {
								e.printStackTrace();
							}
						});
					}
				} else {
					Timber.tag(LOG_TAG).e(new Exception("Google Play Services can't be installed"));
					if (context instanceof Activity) {
						((Activity) context).finish();
					}
				}
				return false;
			}
			return true;
		} catch (Exception e) {
			Timber.tag(LOG_TAG).e(e);
			return false;
		}
	}

	public static boolean isPackageInstalled(String packageName, Context context) {
		if (TextUtils.isEmpty(packageName))
			return false;

		PackageManager packageManager = context.getPackageManager();
		try {
			return packageManager.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES).activities != null;
		} catch (PackageManager.NameNotFoundException e) {

		}

		return false;
	}

	public static boolean isUserVerifiedByServer(Verification verification) {
		return verification.isSuccess() && verification.isVerified();
	}

	public static class OrderStates {
		public static final String DELIVERED = "DELIVERED";
		public static final String CANCELLED = "CANCELLED";
	}

	public static class UserAttributeConstants {
		public static final String CART_COUNT = "cart_count";

		public static final String IS_FIRST_ORDER_DELIVERED = "is_first_order_delivered";

		public static final String IS_DEVICE_ID_NEW = "is_device_id_new";

		public static final String IS_UNDELIVERED_ORDER_PRESENT = "is_undelivered_order_present";

		public static final String IS_FIRST_ORDER_PLACED = "is_first_order_placed";
	}

	public static class Firebase {

		public static final String TAG_SOURCE = "Source";

		public static final String TAG_PRODUCT_ID_LIST = "Product IDS";

		public static final String TAG_ROOT_CAT_ID_LIST = "Root Category IDS";

		public static final String TAG_SUB_CAT_ID_LIST = "Sub Category IDS";

		public static final String TAG_ORDER_AMOUNT = "Order Amount";

		public static final String SOURCE_NOTIFICATION = "Source Notification";
	}

	public static class SharedPrefsKeys {

		public static final String HAS_ASKED_BEFORE = "has_asked_before";

		public static final String SENT_TOKEN_TO_SERVER = "sent_token_to_server";
		public static final String SHOW_ONBOARDING = "show_onboarding";
		public static final String GAME_IDENTIFIER = "game_identifier";
		public static final String OFFER_ZONE_LAST_VISIT_TS = "offer_zone_last_visit_ts";
		public static final String PRELOADED_CART_SYNCED = "preloaded_cart_synced";

		/**
		 * Min Delivery overlay related prefs keys.
		 */
		public static final String REORDER_ELIGIBLE = "reorder_eligible";

		/**
		 * The constant USER_PHONE.
		 */
		public static final String USER_PHONE = "cell";

		/**
		 * The constant STARTED_FIRST_TIME.
		 */
		public static final String IS_SESSION_START = "is_session_start"; //to read unique session
		/**
		 * The constant ORDER_ID.
		 */
		public static final String ORDER_ID = "orderid";
		/**
		 * The constant USER_EMAIL.
		 */
		public static final String USER_EMAIL = "email";

		/**
		 * The constant USER_ID
		 */
		public static final String USER_ID = "user_id";

		/**
		 * The constant AUTH_KEY.
		 */
		public static final String AUTH_KEY = "auth_key";

		/**
		 * The constant WALLET_ID
		 */
		public static final String WALLET_ID = "wallet_id";
		/**
		 * The constant USER_IMAGE.
		 */
		public static final String USER_IMAGE = "user_image";
		/**
		 * The constant USER_NAME.
		 */
		public static final String USER_NAME = "user_name";

		public static final String APP_LAUNCH_TO_FEED_RENDER_COUNT = "app_launch_to_feed_render_count";

		public static final String ACQUIRE_SOURCE = "acquire_source";

		public static final String ACQUIRE_CAMPAIGN = "acquire_campaign";

		public static final String ACQUIRE_MEDIUM = "acquire_medium";

		public static final String ADDRESS_LINE_FIRST = "address_line_first";

	}

	public static class DialogConstants {

		public static final String LAUNCH_PERM_SETTINGS = "launch_permissions_settings";
	}

	public static class DialogIds {
		public static final int ID_DIALOG_POST_NEVER_ASK_AGAIN = 207;
	}

	public static class BundleConstants {
		public static final String ONE_TAP_OTP_REQUEST = "paytm_one_tap_otp_request";

		public static final String MAP_ENTRY_SOURCE = "map_entry_source";

		public static final String MAP_TITLE = "map_title";

		public static final String TITLE = "title";

		public static final String ADDRESS_ID = "address_id";

		public static final String RATING = "rating";

		public static final String FETCH_CONFIG_STATE = "fetch_config_state";

		public static final String IMPORTED_ADDRESS_IDS = "imported_address_ids";

		public static final String POST_LOGIN_ACTIONS = "post_login_actions";

		/**
		 * source of the activity
		 */
		public static final String SOURCE = "source";

		public static final String ENTRY_SOURCE = "entry_source";

		public static final String SCREEN_UUID = "screen_uuid";

		/**
		 * The constant PHONE.
		 */
		public static final String PHONE = "phone_number";
		/**
		 * The constant ADDRESS.
		 */
		public static final String ADDRESS = "address";

		public static final String ADDRESS_SELECTION_TYPE = "address_selection_type";

		public static final String CITY_ID = "city_id";

		public static final String DEEPLINK = "deeplink";

		public static final String HOME_INTENT_DEEPLINK = "home_intent_deeplink";

		public static final String SEARCH_SUGGESTION_TYPE = "suggestion_type";

		/**
		 * The constant USER.
		 */
		public static final String USER = "user";

		/**
		 * The constant is used to detect if app is started from notification
		 */
		public static final String FROM_NOTIFICATION = "from_notification";

		public static final String NOTIFICATION_TYPE_ID = "notification_type_id";

		/**
		 * The constant denoted whether notification action button was clicked
		 */
		public static final String NOTIFICATION_ACTION_MAIN = "notification_action_main";

		public static final String NOTIFICATION_BUNDLE = "notification_bundle";

		/**
		 * The constant URL.
		 */
		public static final String URL = "about_us_url";

		public static final String ORDER_ID = "order_id";

		public static final String CART_ID = "cart_id";
		public static final String QUERY_PARAMS = "query_params";
		public static final String REFERRAL_CODE = "referral_code";
		public static final String REDIRECT_DEEPLINK = "redirect_deeplink";
		public static final String IS_REFERRAL_FLOW_ENABLED = "is_referral_flow_enabled";

		/**
		 * The constant AMOUNT.
		 */
		public static final String AMOUNT = "amount";
		public static final String SEARCH_PHRASE = "q";
		public static final String DEEPLINK_URI = "deeplinked_uri";
		public static final String DEEPLINK_TYPE = "type";
		public static final String PRODUCT_ID = "productId";
		public static final String INTERNAL_WEB_URL = "url";
		public static final String SHOW_TOOLBAR = "show_toolbar";
		public static final String API_CALL_ID = "api_call_id";
		public static final String IS_WEBLINK = "is_weblink";
		public static final String LOGIN_TYPE_KEY = "login_type_key";
		public static final String QUERY_META = "query_meta";
	}

	public static class NotificationEntry implements BaseColumns {
		public static final int NOTIFICATION_PENDING_CHECKOUT = 2;
		public static final int NOTIFICATION_APP_UPDATE = 3;

		public static final int NOTIFICATION_TYPE_OFFER = 7;
		public static final int NOTIFICATION_CANCEL_NOTIFICATION = 8;
		public static final int NOTIFICATION_TYPE_MESSAGE = 9;
		public static final int NOTIFICATION_TYPE_DELIVERY = 11;
		public static final int NOT_LOCATION_SPECIFIC = 0;
		public static final int LOCATION_SPECIFIC = 1;
		public static final String NOTIFICATION_TEXT = "text";
		public static final String NOTIFICATION_TITLE = "title";
		public static final String EXPIRY_TIMESTAMP = "expiry_timestamp";
		public static final String TYPE = "type";
		public static final String DATA = "data";
		public static final String OFFER_TIMESTAMP = "offer_timestamp";
		public static final String SORT_GROUP = "sort_order";
		public static final String IS_LOCATION_SPECIFIC = "is_location_specific";
		public static final String NOTIFICATION_ID = "notification_id";
	}
}
