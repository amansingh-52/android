package com.grofers.customerapp.utils;

import android.text.TextUtils;

import androidx.lifecycle.MutableLiveData;

import com.blinkit.blinkitCommonsKit.common.models.MissingLocationPermissionPromptData;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigValue;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.grofers.customerapp.BuildConfig;
import com.grofers.customerapp.R;
import com.grofers.customerapp.common.models.application.PrimaryConfigData;
import com.grofers.customerapp.common.models.application.SecondaryConfigData;
import com.grofers.customerapp.common.models.cart.DialogBoxData;
import com.grofers.customerapp.common.models.notification.NotificationChannels;
import com.grofers.customerapp.core.performanceMonitoring.PerformanceMonitoringManager;
import com.grofers.customerapp.performanceMonitoring.PerformanceTracesConstants;
import com.zomato.commons.logging.ZCrashLogger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

/**
 * Created by Rachit Watts on 17/05/17.
 */

@SuppressWarnings("unused")
public class RemoteConfigUtils {

    private final String LOG_TAG = RemoteConfigUtils.class.getSimpleName();
    private PrimaryConfigData serverConfig;
    private SecondaryConfigData secondaryData;
    private FirebaseRemoteConfig firebaseRemoteConfig;
    private List<String> httpErrorTrackingKeys;
    private List<Integer> httpErrorCodesToTrack;

    public PrimaryConfigData getServerConfig() {
        return serverConfig;
    }

    public SecondaryConfigData getSecondaryData() {
        return secondaryData;
    }

    private void initFirebaseRemoteConfig() {
        firebaseRemoteConfig = FirebaseRemoteConfig.getInstance();

        FirebaseRemoteConfigSettings configSettings = new FirebaseRemoteConfigSettings.Builder()
                .build();
        firebaseRemoteConfig.setConfigSettingsAsync(configSettings);

        //setting default values for config
        firebaseRemoteConfig.setDefaultsAsync(R.xml.remote_config_defaults);

        //activating last fetched config
        firebaseRemoteConfig.activate();

        fetchFirebaseRemoteConfig();
    }

    public void init() {
        initFirebaseRemoteConfig();
    }

    private void fetchFirebaseRemoteConfig() {
        //Fetch config from Firebase
        //setting cache_expiration to 0 in DEBUG mode and getting it from config in production.
        // @see <a href="https://firebase.google.com/docs/remote-config/android#caching">Official Doc</a>
        long firebaseCacheExpiration = BuildConfig.DEBUG ? 0L : firebaseRemoteConfig.getLong(Parameters.CACHE_EXPIRATION);
        firebaseRemoteConfig
                .fetch(firebaseCacheExpiration)
                .addOnSuccessListener(onSuccess -> {
                    firebaseRemoteConfig.activate();
                })
                .addOnFailureListener(e -> {
                    firebaseRemoteConfig.activate();
                    ZCrashLogger.logAndPrintException(e);
                });
    }

    /*public void refreshAnalyticsConfiguration() {
        com.grofers.customerapp.analyticsv2.AnalyticsManager.INSTANCE.refreshConfig();
    }*/

    public void onPrimaryConfigFetched() {
        PerformanceMonitoringManager.INSTANCE.stopTrace(PerformanceTracesConstants.APP_LAUNCH_TO_CONFIG_RESPONSE);
    }

    public void savePrimaryConfig(PrimaryConfigData configuration) {
        serverConfig = configuration;

    }

    public void onPrimaryConfigFailed() {
        PerformanceMonitoringManager.INSTANCE.stopTrace(PerformanceTracesConstants.APP_LAUNCH_TO_CONFIG_RESPONSE);
        serverConfig = null;
    }

    public Integer getMerchantId() {
        return serverConfig != null ? serverConfig.getMerchantId() : null;
    }

    public boolean isUpdateRequired() {
        return serverConfig != null && serverConfig.getUpdateRequired();
    }

    public String getTitle() {
        return serverConfig != null && !TextUtils.isEmpty(serverConfig.getTitle()) ? serverConfig.getTitle() : null;
    }

    public String getMessage() {
        return serverConfig != null && !TextUtils.isEmpty(serverConfig.getMessage()) ? serverConfig.getMessage() : null;
    }

    public boolean isForceUpdate() {
        return serverConfig != null && serverConfig.getForceUpdate();
    }

    public String getAppAboutUsText() {
        return serverConfig != null && !TextUtils.isEmpty(serverConfig.getAppAboutUsText()) ? serverConfig.getAppAboutUsText() : null;
    }

    public MissingLocationPermissionPromptData getMissingPermissionPromptInfo() {
        String jsonString = firebaseRemoteConfig.getString(Parameters.MISSING_PERMISSION_PROMPT_DATA);
        try {
            Gson gson = new GsonBuilder().create();
            return gson.fromJson(jsonString, new TypeToken<MissingLocationPermissionPromptData>() {
            }.getType());
        }
        catch (JsonSyntaxException json){
            return null;
        }
    }

    public Map<String, Integer> getProductSkuLimit() {
        return secondaryData == null ? null : secondaryData.getProductSkuLimit();
    }

    public boolean shouldShowEmailPermission() {
        return serverConfig != null && serverConfig.getShouldShowEmailPermission();
    }

    public boolean isPromiseTimeVisible() {
        return serverConfig != null && serverConfig.getPromiseTimeVisible();
    }

    public String getOrderCancellationChargesWarning() {
        return firebaseRemoteConfig.getString(Parameters.OD_CANCELLTION_CHARGES_WARNING);
    }

    public String getOrderRescheduleChargesWarning() {
        return firebaseRemoteConfig.getString(Parameters.OD_RESCHEDULE_CHARGES_WARNING);
    }

    public String getOrderCancelDialogText() {
        return firebaseRemoteConfig.getString(Parameters.OD_CANCEL_DIALOG_TEXT);
    }

    public String getOrderCancelInfoMessage() {
        return firebaseRemoteConfig.getString(Parameters.OD_CANCEL_INFO_MESSAGE);
    }

    public boolean isMilestoneReactScreenEnabled() {
        return firebaseRemoteConfig.getBoolean(Parameters.IS_MILESTONE_REACT_ENABLED);
    }

    public String getOrderRescheduleDialogText() {
        return firebaseRemoteConfig.getString(Parameters.OD_RESCHEDULE_DIALOG_TEXT);
    }

    public boolean isOrderModificationChargeable() {
        return firebaseRemoteConfig.getBoolean(Parameters.FEATURE_ORDER_MODIFICATION_CHARGEABLE);
    }

    public long getAppIndexingExpiration() {
        return firebaseRemoteConfig.getLong(Parameters.APP_INDEXING_EXPIRATION_SEC);
    }

    public boolean shouldUseMapsForUserAddress() {
        return firebaseRemoteConfig.getBoolean(Parameters.USE_MAPS_FOR_USER_ADDRESS);
    }

    public String getRescheduleConfirmationMessage() {
        return firebaseRemoteConfig.getString(Parameters.RESCHEDULE_CONFIRMATION_MESSAGE);
    }

    public String getPayLaterErrorText() {
        return firebaseRemoteConfig.getString(Parameters.PAY_LATER_ERROR_TEXT);
    }

    public String getSbcLayoutDeeplink() {
        return firebaseRemoteConfig.getString(Parameters.SBC_LAYOUT_DEEPLINK);
    }

    public long getSbcMinMembershipCost() {
        return firebaseRemoteConfig.getLong(Parameters.SBC_MIN_MEMBERSHIP_COST);
    }

    public long getRatingDeniedSnoozeDuration() {
        return firebaseRemoteConfig.getLong(Parameters.RATING_DENIED_SNOOZE_DURATION_DAYS);
    }

    public String getEmailPermissionheading() {
        return firebaseRemoteConfig.getString(Parameters.USER_EMAIL_PERMISSION_HEADING);
    }

    public String getEmailPermissionSubheading() {
        return firebaseRemoteConfig.getString(Parameters.USER_EMAIL_PERMISSION_SUBHEADING);
    }

    public boolean shouldAutoUpdateLocation() {
        return firebaseRemoteConfig.getBoolean(Parameters.SHOULD_AUTO_UPDATE_LOCATION);
    }

    public String getSbcComparatorSbcMemberText() {
        return firebaseRemoteConfig.getString(Parameters.SBC_COMPARATOR_SBC_MEMBER_TEXT);
    }

    public String getSbcComparatorNonSbcMemberText() {
        return firebaseRemoteConfig.getString(Parameters.SBC_COMPARATOR_NON_SBC_MEMBER_TEXT);
    }

    public String getSocietyGroupPage() {
        return firebaseRemoteConfig.getString(Parameters.SOCIETY_GROUP_PAGE);
    }

    public String getSocietyGroupTitle() {
        return firebaseRemoteConfig.getString(Parameters.SOCIETY_GROUP_TITLE);
    }

    public boolean isKarmaSdkEnabled() {
        return firebaseRemoteConfig.getBoolean(Parameters.IS_KARMA_SDK_ENABLED);
    }

    public String getMFTPrefix() {
        return firebaseRemoteConfig.getString(Parameters.MFT_PREFIX);
    }

    public String getMFTSuffix() {
        return firebaseRemoteConfig.getString(Parameters.MFT_SUFFIX);
    }

    public List<String> getHttpErrorTrackingKeys() {
        if (httpErrorTrackingKeys == null) {
            String json = firebaseRemoteConfig.getString(Parameters.HTTP_ERROR_TRACKING_KEYS);
            try {
                httpErrorTrackingKeys = new Gson().fromJson(json, new TypeToken<List<String>>() {
                }.getType());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return httpErrorTrackingKeys;
    }

    public String getFasterDeliveryModalHeading() {
        return firebaseRemoteConfig.getString(Parameters.FASTER_DELIVERY_MODAL_HEADING);
    }

    public String getFasterDeliveryModalSubheading() {
        return firebaseRemoteConfig.getString(Parameters.FASTER_DELIVERY_MODAL_SUBHEADING);
    }

    public List<Integer> getHttpErrorCodesToTrack() {
        if (httpErrorCodesToTrack == null) {
            String json = firebaseRemoteConfig.getString(Parameters.HTTP_ERROR_CODES_TO_TRACK);
            try {
                httpErrorCodesToTrack = new Gson().fromJson(json, new TypeToken<List<Integer>>() {
                }.getType());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return httpErrorCodesToTrack;
    }

    public String getReferralCodeAmount() {
        return firebaseRemoteConfig.getString(Parameters.REFERRAL_CODE_AMOUNT);
    }

    public String getReferralCodeInputHint() {
        return firebaseRemoteConfig.getString(Parameters.REFERRAL_CODE_INPUT_HINT);
    }

    public String getFreeStoreDeeplink() {
        return firebaseRemoteConfig.getString(Parameters.FREE_STORE_DEEPLINK);
    }

    public String getDealStoreImageUrl() {
        return firebaseRemoteConfig.getString(Parameters.DEAL_STORE_IMAGE_URL);
    }

    public double getDealStoreImageRatio() {
        return firebaseRemoteConfig.getDouble(Parameters.DEAL_STORE_IMAGE_RATIO);
    }

    public String getWebInternalDomains() {
        return firebaseRemoteConfig.getString(Parameters.WEB_INTERNAL_DOMAINS);
    }

    public String getWebWhitelistedDomains() {
        return firebaseRemoteConfig.getString(Parameters.WEB_WHITELISTED_DOMAINS);
    }

    public boolean giveExtraWebInAppPerm() {
        return firebaseRemoteConfig.getBoolean(Parameters.GIVE_EXTRA_WEB_INAPP_PERM);
    }

    public String getPrivacyPolicyUrl() {
        return firebaseRemoteConfig.getString(Parameters.LINK_PRIVACY_POLICY);
    }

    public String getTermsAndConditionsUrl() {
        return firebaseRemoteConfig.getString(Parameters.LINK_TERMS_AND_CONDITIONS);
    }

    public List<String> getEnabledFeatures() {
        return serverConfig != null && ListUtilsKt.isValidList(serverConfig.getEnabledFeatures()) ? serverConfig.getEnabledFeatures() : new ArrayList<>();
    }

    @Nullable
    public List<String> getNonCancellableUrls() {
        return JsonUtilsKt.convertJsonArrayStringToList(firebaseRemoteConfig.getString(Parameters.NON_CANCELLABLE_URLS));
    }

    public boolean isImprovedAddressAdditionEnabled() {
        return getEnabledFeatures().contains(FEATURES.IMPROVED_ADDRESS_ADDITION.getIdentifierKey());
    }

    public String getSearchBarPlaceholderText() {
        for (String featureString : getEnabledFeatures()) {
            if (featureString.contains(FEATURES.SEARCH_BAR_PLACEHOLDER.getIdentifierKey())) {
                return featureString.split(":")[1];
            }
        }
        return null;
    }

    public MapTypes getMapType() {
        return MapTypes.GOOGLE_MAPS;
//        if (getEnabledFeatures().contains(MapTypes.GOOGLE_MAPS.name().toLowerCase()))
//            return MapTypes.GOOGLE_MAPS;
//        else
//            return MapTypes.MAP_MY_INDIA;
    }

    public boolean isVoiceSearchOnHomeEnabled() {
        return getEnabledFeatures().contains(FEATURES.VOICE_SEARCH_ON_HOME.getIdentifierKey());
    }

    public boolean isNewSearchDesignEnabled() {
        return getEnabledFeatures().contains(FEATURES.NEW_SEARCH_DESIGN.getIdentifierKey());
    }

    public String getArWorkflowUrl() {
        return firebaseRemoteConfig.getString(Parameters.AR_INFOGRAPHIC_URL);
    }

    public double getArWorkflowRatio() {
        return firebaseRemoteConfig.getDouble(Parameters.AR_INFOGRAPHIC_RATIO);
    }

    public String getArDealShareMessage() {
        return firebaseRemoteConfig.getString(Parameters.AR_DEAL_SHARE_MESSAGE);
    }

    public double getArDealMinOrderAmount() {
        return firebaseRemoteConfig.getDouble(Parameters.AR_DEAL_MIN_ORDER_AMOUNT);
    }

    public String getOrderDetailItemMissingText() {
        return firebaseRemoteConfig.getString(Parameters.ORDER_DETAILS_ITEM_MISSING_TEXT);
    }

    public String getOrderDetailItemReturnedText() {
        return firebaseRemoteConfig.getString(Parameters.ORDER_DETAILS_ITEM_RETURNED_TEXT);
    }

    public long getScrollViewSettlingDuration() {
        return firebaseRemoteConfig.getLong(Parameters.SCROLL_VIEW_SETTLING_DURATION);
    }

    public long getBillbusterTypeId() {
        return firebaseRemoteConfig.getLong(Parameters.BILLBUSTER_TYPE_ID);
    }

    public Long getAnalyticsConfigCacheExpiryMillis() {
        return firebaseRemoteConfig != null ? firebaseRemoteConfig.getLong(Parameters.ANALYTICS_CONFIG_CACHE_EXPIRY_TIME_MILLIS) : null;
    }

    public long getFreeStoreTypeId() {
        return firebaseRemoteConfig.getLong(Parameters.FREE_STORE_TYPE_ID);
    }

    public long getRewardProductTypeId() {
        return firebaseRemoteConfig.getLong(Parameters.REWARD_PRODUCT_TYPE_ID);
    }

    public boolean isNDKCrashesMonitoringEnabled() {
        return firebaseRemoteConfig.getBoolean(Parameters.ENABLE_NDK_CRASHES_MONITORING);
    }

    public String getPremiumSlotMemberMessage() {
        return firebaseRemoteConfig.getString(Parameters.PREMIUM_SLOT_MEMBER_MESSAGE);
    }

    public String getEmptySpaceLayout() {
        return secondaryData != null ? secondaryData.getEmptySpaceLayout() : null;
    }

    public String getEmptySLPLayout() {
        return secondaryData != null ? secondaryData.getEmptySLPLayout() : null;
    }

    public String getSavedAddressesText() {
        return firebaseRemoteConfig.getString(Parameters.SAVED_ADDRESSES_TEXT);
    }

    public String getRecentSearchesText() {
        return firebaseRemoteConfig.getString(Parameters.RECENT_SEARCHES_TEXT);
    }

    public String getAddressHeaderText() {
        return firebaseRemoteConfig.getString(Parameters.ADDRESS_HEADER_TEXT);
    }

    public String getMapMarkerText() {
        return firebaseRemoteConfig.getString(Parameters.MAP_MARKER_TEXT);
    }

    public boolean accurateLocationEnabled() {
        return firebaseRemoteConfig.getBoolean(Parameters.ACCURATE_LOCATION_ENABLED);
    }

    public String getMaxAccurateTimeout() {
        return firebaseRemoteConfig.getString(Parameters.MAX_ACCURATE_TIMEOUT);
    }

    public String getMaxAccurateDistance() {
        return firebaseRemoteConfig.getString(Parameters.MAX_ACCURATE_DISTANCE);
    }

    public DialogBoxData getNoNotificationData() {
        String value = firebaseRemoteConfig.getString(Parameters.NO_NOTIFICATION_DATA);
        DialogBoxData dialogBoxData;
        try {
            dialogBoxData = new Gson().fromJson(value, DialogBoxData.class);
        } catch (Exception e) {
            e.printStackTrace();
            dialogBoxData = new DialogBoxData();
        }
        return dialogBoxData;
    }

    public boolean isJinyEnabled() {
        return serverConfig != null && ListUtilsKt.isValidList(serverConfig.getEnabledFeatures()) && serverConfig.getEnabledFeatures().contains(FEATURES.JINY_IO.getIdentifierKey());
    }

    public boolean isMapExperimentV1Enabled() {
        return getEnabledFeatures().contains(FEATURES.MAP_EXPERIMENT_V1.getIdentifierKey());
    }

    public boolean isSegmentScreenEventsEnabled() {
        return firebaseRemoteConfig.getBoolean(Parameters.ENABLE_SEGMENT_SCREEN_EVENTS);
    }

    public NotificationChannels getNotificationChannelData() {
        String value = firebaseRemoteConfig.getString(Parameters.NOTIFICATION_CHANNELS);
        NotificationChannels notificationChannels;
        try {
            notificationChannels = new Gson().fromJson(value, NotificationChannels.class);
        } catch (Exception e) {
            e.printStackTrace();
            notificationChannels = new NotificationChannels();
        }
        return notificationChannels;
    }

    public String getString(String key) {
        return firebaseRemoteConfig.getString(key);
    }

    public Long getLong(String key) {
        return firebaseRemoteConfig.getLong(key);
    }

    public boolean getBoolean(String key) {
        return firebaseRemoteConfig.getBoolean(key);
    }

    public Map<String, FirebaseRemoteConfigValue> getAll() {
        return firebaseRemoteConfig.getAll();
    }

    public Double getDouble(String key) {
        return firebaseRemoteConfig.getDouble(key);
    }


    public String fetchEnableDeviceLocationRequestMessage() {
        return firebaseRemoteConfig.getString(Parameters.ENABLE_DEVICE_LOCATION_REQUEST_MESSAGE);
    }

    public String fetchDeviceLocationFailedMessage() {
        return firebaseRemoteConfig.getString(Parameters.DEVICE_LOCATION_FAILED_MESSAGE);
    }


    public enum MapTypes {
        GOOGLE_MAPS,
        MAP_MY_INDIA;
    }

    public enum FEATURES {
        GIFT_CARD(""),
        USER_APP_FEEDBACK(""),
        GROFERS_GO(""),
        BUGLIFE(""),
        JINY_IO("jiny-io"),
        MAP_EXPERIMENT_V1("map-experiment-v1"),
        VOICE_SEARCH_ON_HOME("voice-search-on-home"),
        SEARCH_BAR_PLACEHOLDER("search-bar-placeholder"),
        NEW_SEARCH_DESIGN("new-search-design"),
        IMPROVED_ADDRESS_ADDITION("improved_address_addition");

        private String identifierKey;

        FEATURES(String identifierKey) {
            this.identifierKey = TextUtils.isEmpty(identifierKey) ? this.name().toLowerCase() : identifierKey;
        }

        public String getIdentifierKey() {
            return identifierKey;
        }
    }

    public class Parameters {
        public static final String CACHE_EXPIRATION = "cache_expiration_seconds";
        public static final String APP_INDEXING_EXPIRATION_SEC = "app_index_expiration_sec";
        public static final String USE_MAPS_FOR_USER_ADDRESS = "use_maps";
        public static final String OD_CANCELLTION_CHARGES_WARNING = "od_cancel_charge_cell_text";
        public static final String OD_RESCHEDULE_CHARGES_WARNING = "od_reschedule_cell_text";
        public static final String OD_CANCEL_DIALOG_TEXT = "od_cancel_dialog_text";
        public static final String OD_CANCEL_INFO_MESSAGE = "od_cancel_info_message";
        public static final String OD_RESCHEDULE_DIALOG_TEXT = "od_reschedule_dialog_text";
        public static final String FEATURE_ORDER_MODIFICATION_CHARGEABLE = "feature_order_modification_chargeable";
        public static final String RESCHEDULE_CONFIRMATION_MESSAGE = "reschedule_confirmation_message";
        public static final String PAY_LATER_ERROR_TEXT = "pay_later_error_text";
        public static final String SBC_LAYOUT_DEEPLINK = "sbc_layout_deeplink";
        public static final String SBC_MIN_MEMBERSHIP_COST = "sbc_min_membership_cost";
        public static final String RATING_DENIED_SNOOZE_DURATION_DAYS = "rating_denied_snooze_duration_days";
        public static final String USER_EMAIL_PERMISSION_HEADING = "email_permission_heading";
        public static final String USER_EMAIL_PERMISSION_SUBHEADING = "email_permission_subheading";
        public static final String SBC_COMPARATOR_SBC_MEMBER_TEXT = "sbc_comparator_sbc_member_text";
        public static final String SBC_COMPARATOR_NON_SBC_MEMBER_TEXT = "sbc_comparator_non_sbc_member";
        public static final String HTTP_ERROR_TRACKING_KEYS = "http_error_tracking_keys";
        public static final String HTTP_ERROR_CODES_TO_TRACK = "http_error_codes_to_track";
        public static final String REFERRAL_CODE_AMOUNT = "referral_code_amount";
        public static final String REFERRAL_CODE_INPUT_HINT = "referral_code_input_hint";
        public static final String FREE_STORE_DEEPLINK = "free_store_deeplink";
        public static final String DEAL_STORE_IMAGE_URL = "deal_store_image_url";
        public static final String DEAL_STORE_IMAGE_RATIO = "deal_store_image_ratio";
        public static final String SOCIETY_GROUP_PAGE = "society_group_page";
        public static final String SOCIETY_GROUP_TITLE = "society_group_title";
        public static final String WEB_INTERNAL_DOMAINS = "web_internal_domains";
        public static final String AR_INFOGRAPHIC_URL = "ar_infographic_url";
        public static final String AR_INFOGRAPHIC_RATIO = "ar_infographic_ratio";
        public static final String AR_DEAL_SHARE_MESSAGE = "ar_deal_share_message";
        public static final String AR_DEAL_MIN_ORDER_AMOUNT = "ar_deal_min_order_amount";
        public static final String GIVE_EXTRA_WEB_INAPP_PERM = "give_extra_web_inapp_perm";
        public static final String WEB_WHITELISTED_DOMAINS = "web_whitelisted_domains";
        public static final String LINK_PRIVACY_POLICY = "link_privacy_policy";
        public static final String LINK_TERMS_AND_CONDITIONS = "link_terms_and_conditions";
        public static final String ORDER_DETAILS_ITEM_MISSING_TEXT = "order_detail_item_missing_text";
        public static final String ORDER_DETAILS_ITEM_RETURNED_TEXT = "order_detail_item_returned_text";
        public static final String SCROLL_VIEW_SETTLING_DURATION = "scroll_view_settling_duration";
        public static final String IS_MILESTONE_REACT_ENABLED = "is_milestone_react_enabled";
        public static final String BILLBUSTER_TYPE_ID = "billbuster_type_id";
        public static final String ANALYTICS_CONFIG_CACHE_EXPIRY_TIME_MILLIS = "analytics_config_cache_expiry_millis";
        public static final String FREE_STORE_TYPE_ID = "free_store_type_id";
        public static final String REWARD_PRODUCT_TYPE_ID = "reward_product_type_id";
        public static final String PREMIUM_SLOT_MEMBER_MESSAGE = "premium_slot_member_message";
        public static final String MFT_PREFIX = "mft_prefix";
        public static final String MFT_SUFFIX = "mft_suffix";
        public static final String ENABLE_SEGMENT_SCREEN_EVENTS = "enable_segment_screen_events";
        public static final String FASTER_DELIVERY_MODAL_HEADING = "faster_delivery_modal_heading";
        public static final String FASTER_DELIVERY_MODAL_SUBHEADING = "faster_delivery_modal_subheading";
        public static final String SAVED_ADDRESSES_TEXT = "saved_addresses_text";
        public static final String RECENT_SEARCHES_TEXT = "recent_searches_text";
        public static final String ADDRESS_HEADER_TEXT = "address_header_text";
        public static final String MAP_MARKER_TEXT = "map_marker_text";
        public static final String NO_NOTIFICATION_DATA = "no_notification_data";
        public static final String NON_CANCELLABLE_URLS = "non_cancellable_urls";
        public static final String ENABLE_NDK_CRASHES_MONITORING = "enable_ndk_crashes_monitoring";
        public static final String SHOULD_AUTO_UPDATE_LOCATION = "auto_update_location";
        public static final String NOTIFICATION_CHANNELS = "notification_channels";
        public static final String MISSING_PERMISSION_PROMPT_DATA = "missing_permission_prompt_data";
        public static final String MAX_ACCURATE_DISTANCE = "max_accurate_distance";
        public static final String ACCURATE_LOCATION_ENABLED = "accurate_location_enabled";
        public static final String MAX_ACCURATE_TIMEOUT = "max_accurate_timeout";
        private static final String ENABLE_DEVICE_LOCATION_REQUEST_MESSAGE = "enable_device_location_request_message";
        private static final String DEVICE_LOCATION_FAILED_MESSAGE = "device_location_failed_message";
        private static final String IS_KARMA_SDK_ENABLED = "is_karma_sdk_enabled";
    }
}
