package com.grofers.customerapp.utils;

//import android.text.TextUtils;
//
//import androidx.lifecycle.MutableLiveData;
//
//import com.facebook.react.bridge.WritableMap;
//import com.facebook.react.bridge.WritableNativeMap;
//import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
//import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
//import com.google.firebase.remoteconfig.FirebaseRemoteConfigValue;
//import com.google.gson.Gson;
//import com.google.gson.reflect.TypeToken;
//import com.grofers.customerapp.BuildConfig;
//import com.grofers.customerapp.R;
//import com.grofers.customerapp.analyticsv2.OrderingFlowAnalytics;
//import com.grofers.customerapp.analyticsv2.identification.CommonAnalyticsAttributesImpl;
//import com.grofers.customerapp.application.GrofersApplication;
//import com.grofers.customerapp.crashlytics.CrashlyticsManager;
//import com.grofers.customerapp.data.DBWrapper;
//import com.grofers.customerapp.data.StoreContract;
//import com.grofers.customerapp.databaseManager.GrofersDatabaseManager;
//import com.grofers.customerapp.interfaces.CustomListener;
//import com.grofers.customerapp.interfaces.GlobalConfigListener;
//import com.grofers.customerapp.interfaces.RetroErrorListener;
//import com.grofers.customerapp.interfaces.SecondaryConfigFetchListener;
//import com.grofers.customerapp.log.Log;
//import com.grofers.customerapp.models.Application.BottomSheetData;
//import com.grofers.customerapp.models.Application.Configuration;
//import com.grofers.customerapp.models.Application.DeeplinkMapping;
//import com.grofers.customerapp.models.Application.DynamicNavDrawerItem;
//import com.grofers.customerapp.models.Application.FooterStripInfo;
//import com.grofers.customerapp.models.Application.Membership;
//import com.grofers.customerapp.models.Application.SecondaryData;
//import com.grofers.customerapp.models.Application.SkuAutoAdd;
//import com.grofers.customerapp.models.Application.SkuPromoData;
//import com.grofers.customerapp.models.Application.SkuPromotionData;
//import com.grofers.customerapp.models.Application.TrendingSearch;
//import com.grofers.customerapp.models.FooterInfo;
//import com.grofers.customerapp.models.FooterText;
//import com.grofers.customerapp.models.address.ADTWarningTexts;
//import com.grofers.customerapp.models.address.LatLon;
//import com.grofers.customerapp.models.cart.CartSbcDetails;
//import com.grofers.customerapp.models.cart.DialogBoxData;
//import com.grofers.customerapp.models.notification.channels.NotificationChannels;
//import com.grofers.customerapp.models.product.Product;
//import com.grofers.customerapp.networking.ApiManager;
//import com.grofers.customerapp.networking.livedata.ResponseLiveData;
//import com.grofers.customerapp.performanceMonitoring.PerformanceMonitoringManager;
//import com.grofers.customerapp.performanceMonitoring.PerformanceTracesConstants;
//import com.grofers.customerapp.productlisting.ProductUtils;
//import com.grofers.customerapp.react.models.supportedDeeplinks.PlatformSpecificRNSupportedPage;
//import com.grofers.customerapp.rewards.models.GrofersRewardsConfig;
//import com.grofers.customerapp.singletons.ReferralSingleton;
//import com.grofers.customerapp.utils.analytics.AnalyticsManager;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//import javax.annotation.Nullable;
//
///**
// * Created by Rachit Watts on 17/05/17.
// */
//
//public class RemoteConfigUtils {
//
//    private final String LOG_TAG = RemoteConfigUtils.class.getSimpleName();
//
//    public static final class SBCFooterTypes {
//        public static final int NONE = 0;
//        public static final int TICKER = 1;
//        public static final int BANNER = 2;
//        public static final int STRIP = 3;
//    }
//
//    public static final int SBC_CARD_TYPE_DEFAULT = 0;
//
//    private Configuration serverConfig;
//    private SecondaryData secondaryData;
//    private FirebaseRemoteConfig firebaseRemoteConfig;
//
//    private boolean isServerConfigFetched;
//    private boolean isFirebaseConfigFetched;
//
//    private GrofersDatabaseManager grofersDatabaseManager;
//    private ApiManager apiManager;
//    private ReferralSingleton referralSingleton;
//
//    private List<String> httpErrorTrackingKeys;
//    private List<Integer> httpErrorCodesToTrack;
//    private HashMap<String, PlatformSpecificRNSupportedPage> supportedDeeplinksInReactV2;
//
//    private List<GlobalConfigListener> registeredListeners = new ArrayList<>();
//    private MutableLiveData<Boolean> isConfigSavedLiveData = new MutableLiveData<>();
//
//    public class Parameters {
//        public static final String CACHE_EXPIRATION = "cache_expiration_seconds";
//        public static final String TEXT_CART_SAVINGS = "text_cart_savings";
//        public static final String APP_INDEXING_EXPIRATION_SEC = "app_index_expiration_sec";
//        public static final String CHAT_TAGS = "chat_tags";
//        public static final String CHAT_TAGS_DELIMITER = "chat_tags_delimiter";
//        public static final String IS_NAME_PREFIX_MANDATORY = "is_name_prefix_mandatory";
//        public static final String USE_MAPS_FOR_USER_ADDRESS = "use_maps";
//        public static final String DISTANT_LOCATION_WARNING_TITLE = "distant_location_warning_title";
//        public static final String DISTANT_LOCATION_WARNING_SUBTITLE = "distant_location_warning_subtitle";
//        public static final String MAP_DISTANCE_THRESHOLD = "map_distance_threshold";
//        public static final String SHOW_MAP_DIALOG_ADT = "show_map_dialog_adt";
//        public static final String OD_CANCELLTION_CHARGES_WARNING = "od_cancel_charge_cell_text";
//        public static final String OD_RESCHEDULE_CHARGES_WARNING = "od_reschedule_cell_text";
//        public static final String OD_CANCEL_DIALOG_TEXT = "od_cancel_dialog_text";
//        public static final String OD_CANCEL_INFO_MESSAGE = "od_cancel_info_message";
//        public static final String SHOW_APP_INBOX = "show_app_inbox";
//        public static final String OD_RESCHEDULE_DIALOG_TEXT = "od_reschedule_dialog_text";
//        public static final String FEATURE_ORDER_MODIFICATION_CHARGEABLE = "feature_order_modification_chargeable";
//        public static final String RESCHEDULE_CONFIRMATION_MESSAGE = "reschedule_confirmation_message";
//        public static final String PAY_LATER_ERROR_TEXT = "pay_later_error_text";
//        public static final String FEED_DEEPLINK = "feed_deeplink";
//        public static final String SBC_LAYOUT_DEEPLINK = "sbc_layout_deeplink";
//        public static final String SBC_MIN_MEMBERSHIP_COST = "sbc_min_membership_cost";
//        public static final String SBC_BANNER_TEXT = "sbc_banner_text";
//        public static final String SBC_BANNER_SUBTEXT = "sbc_banner_subtext";
//        public static final String REQUEST_RATING_FROM_APP_LAUNCH_THRESHOLD = "request_rating_from_app_launch_threshold";
//        public static final String RATING_DENIED_SNOOZE_DURATION_DAYS = "rating_denied_snooze_duration_days";
//        public static final String USER_EMAIL_PERMISSION_HEADING = "email_permission_heading";
//        public static final String USER_EMAIL_PERMISSION_SUBHEADING = "email_permission_subheading";
//        public static final String SBC_COMPARATOR_SBC_MEMBER_TEXT = "sbc_comparator_sbc_member_text";
//        public static final String SBC_COMPARATOR_NON_SBC_MEMBER_TEXT = "sbc_comparator_non_sbc_member";
//        public static final String HTTP_ERROR_TRACKING_KEYS = "http_error_tracking_keys";
//        public static final String HTTP_ERROR_CODES_TO_TRACK = "http_error_codes_to_track";
//        public static final String REFERRAL_CODE_AMOUNT = "referral_code_amount";
//        public static final String REFERRAL_CODE_INPUT_HINT = "referral_code_input_hint";
//        public static final String FREE_STORE_DEEPLINK = "free_store_deeplink";
//        public static final String FREE_STORE_TEXT = "free_store_text";
//        public static final String DEAL_STORE_IMAGE_URL = "deal_store_image_url";
//        public static final String DEAL_STORE_IMAGE_RATIO = "deal_store_image_ratio";
//        public static final String PLP_PL_RECOMMENDATION_ERROR_IMAGE = "plp_pl_recommendation_error_image";
//        public static final String SOCIETY_GROUP_PAGE = "society_group_page";
//        public static final String SOCIETY_GROUP_TITLE = "society_group_title";
//        public static final String WEB_INTERNAL_DOMAINS = "web_internal_domains";
//        public static final String RECOMMENDED_FOR_YOU = "recommended_for_you";
//        public static final String RECOMMENDED_FOR_YOU_NEW = "recommended_for_you_new";
//        public static final String RECOMMENDED_FOR_YOU_LINE_1 = "recommended_for_you_line_1";
//        public static final String RECOMMENDED_FOR_YOU_LINE_2 = "recommended_for_you_line_2";
//        public static final String AR_INFOGRAPHIC_URL = "ar_infographic_url";
//        public static final String AR_INFOGRAPHIC_RATIO = "ar_infographic_ratio";
//        public static final String AR_DEAL_SHARE_MESSAGE = "ar_deal_share_message";
//        public static final String AR_DEAL_MIN_ORDER_AMOUNT = "ar_deal_min_order_amount";
//        public static final String GIVE_EXTRA_WEB_INAPP_PERM = "give_extra_web_inapp_perm";
//        public static final String WEB_WHITELISTED_DOMAINS = "web_whitelisted_domains";
//        public static final String ABOUT_THIS_RELEASE_URL = "about_this_release_url";
//        public static final String LINK_PRIVACY_POLICY = "link_privacy_policy";
//        public static final String LINK_TERMS_AND_CONDITIONS = "link_terms_and_conditions";
//        public static final String ORDER_DETAILS_ITEM_MISSING_TEXT = "order_detail_item_missing_text";
//        public static final String ORDER_DETAILS_ITEM_RETURNED_TEXT = "order_detail_item_returned_text";
//        public static final String IMPRESSIONS_DELAY_TIME = "impressions_delay_time";
//        public static final String SCROLL_VIEW_SETTLING_DURATION = "scroll_view_settling_duration";
//        public static final String IS_MILESTONE_REACT_ENABLED = "is_milestone_react_enabled";
//        public static final String BILLBUSTER_TYPE_ID = "billbuster_type_id";
//        public static final String GIFT_CARD_DEEPLINK = "gift_card_deeplink";
//        public static final String ANALYTICS_CONFIG_CACHE_EXPIRY_TIME_MILLIS = "analytics_config_cache_expiry_millis";
//        public static final String FREE_STORE_TYPE_ID = "free_store_type_id";
//        public static final String REWARD_PRODUCT_TYPE_ID = "reward_product_type_id";
//        public static final String PREMIUM_SLOT_MEMBER_MESSAGE = "premium_slot_member_message";
//        public static final String REPORT_A_BUG_DEEPLINK = "report_a_bug_deeplink";
//        public static final String MFT_PREFIX = "mft_prefix";
//        public static final String MFT_SUFFIX = "mft_suffix";
//        public static final String SUPPORTED_DEEPLINKS_IN_NATIVE = "supported_deeplinks_in_native";
//        public static final String ENABLE_SEGMENT_SCREEN_EVENTS = "enable_segment_screen_events";
//        public static final String FASTER_DELIVERY_MODAL_HEADING = "faster_delivery_modal_heading";
//        public static final String FASTER_DELIVERY_MODAL_SUBHEADING = "faster_delivery_modal_subheading";
//        public static final String SAVED_ADDRESSES_TEXT = "saved_addresses_text";
//        public static final String RECENT_SEARCHES_TEXT = "recent_searches_text";
//        public static final String ADDRESS_HEADER_TEXT = "address_header_text";
//        public static final String MAP_MARKER_TEXT = "map_marker_text";
//        public static final String NO_NOTIFICATION_DATA = "no_notification_data";
//        public static final String ADT_WARNING_TEXTS = "adt_warning_texts";
//        public static final String PDP_CONSTANTS = "pdp_constants";
//        public static final String THANK_YOU_CONSTANTS = "thank_you_constants";
//        public static final String GOBD_REWARD_SELECTION_CONSTANTS = "gobd_reward_selection_constants";
//        public static final String INVENTORY_INSUFFICIENT_TEXT = "inventory_insufficient_text";
//        public static final String PLP_TAB_PAGE_SIZE = "plp_tab_page_size";
//        public static final String PREPOPULATE_CATEGORY_POS = "prepopulate_category_pos";
//        public static final String SHOW_PRODUCT_NUM_TAG = "show_product_num_tag";
//        public static final String NON_CANCELLABLE_URLS = "non_cancellable_urls";
//        public static final String ENABLE_NDK_CRASHES_MONITORING = "enable_ndk_crashes_monitoring";
//        public static final String SHOULD_AUTO_UPDATE_LOCATION = "auto_update_location";
//        public static final String NOTIFICATION_CHANNELS = "notification_channels";
//    }
//
//    private static class DefaultValues {
//        public static List<String> getDefaultChatTags() {
//            List<String> list = new ArrayList<>();
//            list.add("1");
//            list.add("2");
//            list.add("3");
//
//            return list;
//        }
//    }
//
//    public enum MapTypes {
//        GOOGLE_MAPS,
//        MAP_MY_INDIA;
//    }
//
//    public enum FEATURES {
//        GIFT_CARD(""),
//        USER_APP_FEEDBACK(""),
//        GROFERS_GO(""),
//        BUGLIFE(""),
//        JINY_IO("jiny-io"),
//        MAP_EXPERIMENT_V1("map-experiment-v1"),
//        VOICE_SEARCH_ON_HOME("voice-search-on-home"),
//        SEARCH_BAR_PLACEHOLDER("search-bar-placeholder"),
//        NEW_SEARCH_DESIGN("new-search-design"),
//        IMPROVED_ADDRESS_ADDITION("improved_address_addition");
//
//        private String identifierKey;
//
//        FEATURES(String identifierKey) {
//            this.identifierKey = TextUtils.isEmpty(identifierKey) ? this.name().toLowerCase() : identifierKey;
//        }
//
//        public String getIdentifierKey() {
//            return identifierKey;
//        }
//    }
//
//    public RemoteConfigUtils(GrofersDatabaseManager grofersDatabaseManager, ApiManager apiManager, ReferralSingleton referralSingleton) {
//        initFirebaseRemoteConfig();
//        this.grofersDatabaseManager = grofersDatabaseManager;
//        this.apiManager = apiManager;
//        this.referralSingleton = referralSingleton;
//    }
//
//
//    public void addGlobalConfigListener(GlobalConfigListener globalConfigListener) {
//        if (globalConfigListener != null)
//            registeredListeners.add(globalConfigListener);
//    }
//
//    public void removeGlobalConfigListener(GlobalConfigListener globalConfigListener) {
//        if (globalConfigListener != null)
//            registeredListeners.remove(globalConfigListener);
//    }
//
//    public Configuration getServerConfig() {
//        return serverConfig;
//    }
//
//    public SecondaryData getSecondaryData() {
//        return secondaryData;
//    }
//
//    private void initFirebaseRemoteConfig() {
//        firebaseRemoteConfig = FirebaseRemoteConfig.getInstance();
//
//        FirebaseRemoteConfigSettings configSettings = new FirebaseRemoteConfigSettings.Builder()
//                .build();
//        firebaseRemoteConfig.setConfigSettingsAsync(configSettings);
//
//        //setting default values for config
//        firebaseRemoteConfig.setDefaultsAsync(R.xml.remote_config_defaults);
//
//        //activating last fetched config
//        firebaseRemoteConfig.activate();
//    }
//
//    public void refreshAnalyticsConfiguration() {
//        com.grofers.customerapp.analyticsv2.AnalyticsManager.INSTANCE.refreshConfig();
//    }
//
//    public ResponseLiveData<Configuration> getConfigFromServer(boolean checkForServiceArea, MembershipInfo membershipInfo, boolean shouldFetchNearestAddress, LatLon previousLocation) {
//        ResponseLiveData<Configuration> primaryConfigLiveData = new ResponseLiveData<>();
//        isServerConfigFetched = false;
//        isConfigSavedLiveData = new MutableLiveData<>();
//        LatLon currentLocation = new LatLon(
//                DBWrapper.get(CommonLib.SharedPrefsKeys.LATITUDE, null),
//                DBWrapper.get(CommonLib.SharedPrefsKeys.LONGITUDE, null)
//        );
//
//        primaryConfigLiveData = apiManager.getConfigBasedOnAppVersionForLatLon(
//                currentLocation,
//                shouldFetchNearestAddress,
//                previousLocation
//        );
//
//        fetchFirebaseRemoteConfig(checkForServiceArea, membershipInfo);
//
//        return primaryConfigLiveData;
//    }
//
//    public void onPrimaryConfigFetched() {
//        PerformanceMonitoringManager.INSTANCE.stopTrace(PerformanceTracesConstants.APP_LAUNCH_TO_CONFIG_RESPONSE);
//    }
//
//    private void fetchFirebaseRemoteConfig(boolean checkForServiceArea, MembershipInfo membershipInfo) {
//        //Fetch config from Firebase
//        //setting cache_expiration to 0 in DEBUG mode and getting it from config in production.
//        // @see <a href="https://firebase.google.com/docs/remote-config/android#caching">Official Doc</a>
//        isFirebaseConfigFetched = false;
//        long firebaseCacheExpiration = BuildConfig.DEBUG ? 0L : firebaseRemoteConfig.getLong(Parameters.CACHE_EXPIRATION);
//        firebaseRemoteConfig
//                .fetch(firebaseCacheExpiration)
//                .addOnSuccessListener(onSuccess -> {
//                    isFirebaseConfigFetched = true;
//                    firebaseRemoteConfig.activate();
//                    sendConfigSuccess(checkForServiceArea, membershipInfo);
//                })
//                .addOnFailureListener(e -> Log.e(LOG_TAG, e, CommonLib.Priority.VERY_HIGH));
//    }
//
//    public MutableLiveData<Boolean> savePrimaryConfig(Configuration configuration, final boolean checkForServiceArea, final MembershipInfo membershipInfo) {
//        for (GlobalConfigListener globalConfigListener : registeredListeners) {
//            globalConfigListener.onPrimaryConfigUpdated(configuration);
//        }
//        serverConfig = configuration;
//        isServerConfigFetched = true;
//        sendConfigSuccess(checkForServiceArea, membershipInfo);
//
//        return isConfigSavedLiveData;
//    }
//
//    private void sendConfigSuccess(boolean checkForServiceArea, MembershipInfo membershipInfo) {
//        if (isLatestConfigFetched()) {
//            boolean isServerConfigSaved = CommonLib.updateConfig(grofersDatabaseManager, serverConfig, checkForServiceArea);
//            Membership membership = getMembership();
//            Membership.MembershipStatus membershipStatus = getMembershipStatus();
//
//            membershipInfo.setMemberFromConfig(membership != null && membershipStatus == Membership.MembershipStatus.Active);
//            membershipInfo.setMemberFromCart(false);
//            membershipInfo.checkAndUpdateMembershipSkuStatus();
//
//            referralSingleton.setReferralPointsFromServer(getReferralPointsFromServer());
//            referralSingleton.checkAndUpdateReferralPointsInCart();
//
//            isConfigSavedLiveData.postValue(isServerConfigSaved);
//        }
//    }
//
//    public void onPrimaryConfigFailed() {
//        PerformanceMonitoringManager.INSTANCE.stopTrace(PerformanceTracesConstants.APP_LAUNCH_TO_CONFIG_RESPONSE);
//        serverConfig = null;
//    }
//
//    public void makeSecondaryApiCall(final MembershipInfo membershipInfo, final AnalyticsManager analyticsManager, final SecondaryConfigFetchListener secondaryConfigFetchListener) {
//        apiManager.getSecondaryData(new CustomListener<SecondaryData>() {
//
//            @Override
//            public void onResponse(SecondaryData secondaryData, Map<String, String> headers, String apiUrl) {
//                RemoteConfigUtils.this.secondaryData = secondaryData;
//                autoAddSbcSku(membershipInfo, analyticsManager, secondaryConfigFetchListener);
//                for (GlobalConfigListener globalConfigListener : registeredListeners) {
//                    globalConfigListener.onSecondaryConfigUpdated(secondaryData);
//                }
//
//                DBWrapper.getInstance()
//                        .save(CommonLib.SharedPrefsKeys.CITY_ID, secondaryData.getCityId())
//                        .save(CommonLib.SharedPrefsKeys.SHOW_PRODUCT_RECOMMENDATION, secondaryData.isShowProductRecommendation())
//                        .save(CommonLib.SharedPrefsKeys.SHOW_PRODUCT_GROUP_SHARING, secondaryData.isShowProductGroupSharing());
//
//                if (secondaryData.getBackendAnalyticsProperties() != null) {
//                    CommonAnalyticsAttributesImpl.INSTANCE.getBackendAttributes().update(secondaryData.getBackendAnalyticsProperties());
//                }
//
//                DBWrapper.getInstance().save(CommonLib.SharedPrefsKeys.TRENDING_SEARCHES, new Gson().toJson(secondaryData.getTrendingSearchList())).close();
//
//                if (secondaryConfigFetchListener != null) {
//                    secondaryConfigFetchListener.onConfigSuccess(secondaryData);
//                }
//
//                CrashlyticsManager.INSTANCE.setUserLogProperties(secondaryData.getUserLogProperties());
//            }
//        }, new RetroErrorListener() {
//            @Override
//            public void onErrorResponse(Throwable t) {
//
//            }
//
//            @Override
//            public void onErrorResponse(Object response, int statusCode, Map headers, String apiUrl) {
//
//            }
//        });
//    }
//
//    private void autoAddSbcSku(final MembershipInfo membershipInfo, AnalyticsManager analyticsManager, SecondaryConfigFetchListener secondaryConfigFetchListener) {
//        final SkuAutoAdd skuAutoAdd = secondaryData.getSkuAutoAdd();
//
//        if (skuAutoAdd != null
//                && skuAutoAdd.getMemberHeaderBodyData() != null
//                && skuAutoAdd.getNonMemberHeaderBodyData() != null) {
//            addApiProduct(skuAutoAdd, membershipInfo, analyticsManager, secondaryConfigFetchListener);
//        }
//    }
//
//    private void addApiProduct(SkuAutoAdd skuAutoAdd, MembershipInfo membershipInfo, AnalyticsManager analyticsManager, SecondaryConfigFetchListener secondaryConfigFetchListener) {
//        Product autoAddProduct = skuAutoAdd.getProduct();
//        boolean isAutoAddSkuMembershipType = ProductUtils.isMembershipSKU(autoAddProduct, this);
//
//        autoAddProduct.setAutoAddedHeader(membershipInfo.isUserAMember()
//                ? skuAutoAdd.getMemberHeaderBodyData().getHeader()
//                : skuAutoAdd.getNonMemberHeaderBodyData().getHeader());
//        autoAddProduct.setAutoAddedBody(membershipInfo.isUserAMember()
//                ? skuAutoAdd.getMemberHeaderBodyData().getBody()
//                : skuAutoAdd.getNonMemberHeaderBodyData().getBody());
//
//        if (isAutoAdditionValid(membershipInfo, skuAutoAdd)) {
//            grofersDatabaseManager.insertCartProductToDB(autoAddProduct, skuAutoAdd.getMerchant(), 0);
//            GrofersApplication.getContext().getContentResolver().notifyChange(StoreContract.CartEntry.CONTENT_URI, null);
//
//            membershipInfo.addUserMembershipSku(autoAddProduct);
//
//            DBWrapper.getInstance().save(getAutoAddSkuKey(autoAddProduct), skuAutoAdd.getSkuHash()).close();
//
//            if (secondaryConfigFetchListener != null) {
//                secondaryConfigFetchListener.onAutoAddSuccess(skuAutoAdd);
//            }
//
//            // auto added functionality id for analytics only not to be stored in db..rest everywhere product is added by user interaction only
//            autoAddProduct.setAutoAdded(true);
//            if (isAutoAddSkuMembershipType) {
//                analyticsManager.sendMembershipAddToCartEvent(analyticsManager.getUpdateMembershipToCartEventData(autoAddProduct));
//            } else {
//                analyticsManager.sendAddToCartEvent(
//                        autoAddProduct,
//                        0,
//                        0,
//                        "",
//                        "",
//                        "",
//                        null);
//            }
//            OrderingFlowAnalytics.INSTANCE.productAdded(autoAddProduct, 0, null);
//        }
//    }
//
//    private boolean isAutoAdditionValid(MembershipInfo membershipInfo, SkuAutoAdd skuAutoAdd) {
//        Product autoAddProduct = skuAutoAdd.getProduct();
//        String lastAutoAddedSkuHash = DBWrapper.get(getAutoAddSkuKey(autoAddProduct), null);
//
//        boolean isNextAdditionValid = skuAutoAdd.getSkuHash() != null && !skuAutoAdd.getSkuHash().equals(lastAutoAddedSkuHash);
//
//        if (isNextAdditionValid) {
//            boolean isAutoAddSkuMembershipType = ProductUtils.isMembershipSKU(autoAddProduct, this);
//            boolean isMembershipSkuInCart = membershipInfo.isMembershipSkuAdded();
//            return !isAutoAddSkuMembershipType || !isMembershipSkuInCart;
//        }
//
//        return false;
//    }
//
//    private String getAutoAddSkuKey(Product autoAddProduct) {
//        return CommonLib.SharedPrefsKeys.LAST_AUTO_ADDITION_PRODUCT_HASH + autoAddProduct.getProductID();
//    }
//
//    public void invalidate() {
//        isServerConfigFetched = false;
//        isFirebaseConfigFetched = false;
//    }
//
//    public boolean isLatestConfigFetched() {
//        return (isServerConfigFetched && isFirebaseConfigFetched);
//    }
//
//    public Membership getMembership() {
//        return serverConfig != null ? serverConfig.getMembership() : null;
//    }
//
//    public Long getMerchantId() {
//        return serverConfig != null ? serverConfig.getMerchantId() : null;
//    }
//
//    public boolean isUpdateRequired() {
//        return serverConfig != null && serverConfig.isUpdateRequired();
//    }
//
//    public String getTitle() {
//        return serverConfig != null && !TextUtils.isEmpty(serverConfig.getTitle()) ? serverConfig.getTitle() : null;
//    }
//
//    public String getMessage() {
//        return serverConfig != null && !TextUtils.isEmpty(serverConfig.getMessage()) ? serverConfig.getMessage() : null;
//    }
//
//    public boolean isForceUpdate() {
//        return serverConfig != null && serverConfig.isForceUpdate();
//    }
//
//    public String getAppAboutUsText() {
//        return serverConfig != null && !TextUtils.isEmpty(serverConfig.getAppAboutUsText()) ? serverConfig.getAppAboutUsText() : null;
//    }
//
//    public FooterInfo getFooterInfo() {
//        return serverConfig != null ? serverConfig.getFooterInfo() : null;
//    }
//
//    public int getFooterType() {
//        return (serverConfig != null && serverConfig.getFooterInfo() != null) ? serverConfig.getFooterInfo().getType() : 0;
//    }
//
//    public String getFooterInfoVariationId() {
//        return (serverConfig != null && serverConfig.getFooterInfo() != null) ? serverConfig.getFooterInfo().getVariationId() : CommonLib.DEFAULT;
//    }
//
//    public String getFooterInfoDeeplink() {
//        return (serverConfig != null && serverConfig.getFooterInfo() != null) ? serverConfig.getFooterInfo().getDeeplink() : "";
//    }
//
//    public String getFooterInfoBannerImage() {
//        return (serverConfig != null && serverConfig.getFooterInfo() != null) ? serverConfig.getFooterInfo().getBannerImageUrl() : "";
//    }
//
//    public String getFooterInfoBase64BannerImage() {
//        return (serverConfig != null && serverConfig.getFooterInfo() != null) ? serverConfig.getFooterInfo().getBase64BannerImage() : "";
//    }
//
//    public int getFooterInfoCartThreshold() {
//        return (serverConfig != null && serverConfig.getFooterInfo() != null) ? serverConfig.getFooterInfo().getCartThreshold() : 0;
//    }
//
//    public FooterText getFooterInfoFooterText() {
//        return (serverConfig != null && serverConfig.getFooterInfo() != null) ? serverConfig.getFooterInfo().getFooterText() : null;
//    }
//
//    public int getReferralPointsFromServer() {
//        return serverConfig == null ? 0 : serverConfig.getReferralPoints();
//    }
//
//    public Membership.MembershipStatus getMembershipStatus() {
//        return serverConfig != null && serverConfig.getMembership() != null ? serverConfig.getMembership().getStatus() : null;
//    }
//
//    public GrofersRewardsConfig getGroferRewardsConfig() {
//        return serverConfig != null && serverConfig.getGroferRewardsConfig() != null ? serverConfig.getGroferRewardsConfig() : null;
//    }
//
//    public boolean isShowFreeStore() {
//        return serverConfig != null && serverConfig.isShowFreeStore();
//    }
//
//    public boolean showDealStore() {
//        return serverConfig != null && serverConfig.isShowDealStore();
//    }
//
//    public boolean showAppInbox() {
//        return firebaseRemoteConfig.getBoolean(Parameters.SHOW_APP_INBOX);
//    }
//
//    public List<DeeplinkMapping> getDeeplinkMapping() {
//        return serverConfig == null ? null : serverConfig.getDeeplinkMappingList();
//    }
//
//    public Map<String, Integer> getProductSkuLimit() {
//        return secondaryData == null ? null : secondaryData.getProductSkuLimit();
//    }
//
//    public String getMembershipStatusString() {
//        return getMembershipStatus() != null ? getMembershipStatus().name().toUpperCase() : null;
//    }
//
//    public String getMembershipType() {
//        return getMembership() != null ? getMembership().getMembershipType() : null;
//    }
//
//    public String getMembershipLayoutDeeplink() {
//        return serverConfig != null && serverConfig.getMembership() != null ? serverConfig.getMembership().getMembershipLayoutDeeplink() : null;
//    }
//
//    public SkuPromotionData getSbcPromotionData() {
//        return secondaryData != null ? secondaryData.getSkuPromotionData() : null;
//    }
//
//    public boolean shouldShowEmailPermission() {
//        return serverConfig != null ? serverConfig.shouldShowEmailPermission() : false;
//    }
//
//    public SkuPromoData getSbcGratificationData() {
//        return secondaryData != null ? secondaryData.getGratificationData() : null;
//    }
//
//    public boolean isShowReferralLogin() {
//        return serverConfig != null && serverConfig.isShowReferralLogin();
//    }
//
//    public boolean isPromiseTimeVisible() {
//        return serverConfig != null && serverConfig.isPromiseTimeVisible();
//    }
//
//    public String getFreeStoreText() {
//        return firebaseRemoteConfig.getString(Parameters.FREE_STORE_TEXT);
//    }
//
//    public String getTextCartSavings() {
//        return firebaseRemoteConfig.getString(Parameters.TEXT_CART_SAVINGS);
//    }
//
//    public String getOrderCancellationChargesWarning() {
//        return firebaseRemoteConfig.getString(Parameters.OD_CANCELLTION_CHARGES_WARNING);
//    }
//
//    public String getOrderRescheduleChargesWarning() {
//        return firebaseRemoteConfig.getString(Parameters.OD_RESCHEDULE_CHARGES_WARNING);
//    }
//
//    public String getOrderCancelDialogText() {
//        return firebaseRemoteConfig.getString(Parameters.OD_CANCEL_DIALOG_TEXT);
//    }
//
//    public String getOrderCancelInfoMessage() {
//        return firebaseRemoteConfig.getString(Parameters.OD_CANCEL_INFO_MESSAGE);
//    }
//
//    public boolean isMilestoneReactScreenEnabled() {
//        return firebaseRemoteConfig.getBoolean(Parameters.IS_MILESTONE_REACT_ENABLED);
//    }
//
//    public String getOrderRescheduleDialogText() {
//        return firebaseRemoteConfig.getString(Parameters.OD_RESCHEDULE_DIALOG_TEXT);
//    }
//
//    public boolean isOrderModificationChargeable() {
//        return firebaseRemoteConfig.getBoolean(Parameters.FEATURE_ORDER_MODIFICATION_CHARGEABLE);
//    }
//
//    public long getAppIndexingExpiration() {
//        return firebaseRemoteConfig.getLong(Parameters.APP_INDEXING_EXPIRATION_SEC);
//    }
//
//    public List<String> getChatTags() {
//        return StringUtils.getListFromString(firebaseRemoteConfig.getString(Parameters.CHAT_TAGS), getChatTagDelimiter());
//    }
//
//    public String getChatTagDelimiter() {
//        return firebaseRemoteConfig.getString(Parameters.CHAT_TAGS_DELIMITER);
//    }
//
//    public boolean isTitleMandatoryInADT() {
//        return firebaseRemoteConfig.getBoolean(Parameters.IS_NAME_PREFIX_MANDATORY);
//    }
//
//    public boolean shouldUseMapsForUserAddress() {
//        return firebaseRemoteConfig.getBoolean(Parameters.USE_MAPS_FOR_USER_ADDRESS);
//    }
//
//    public String getDistantLocationWarningTitle() {
//        return firebaseRemoteConfig.getString(Parameters.DISTANT_LOCATION_WARNING_TITLE);
//    }
//
//    public String getDistantLocationWarningSubitle() {
//        return firebaseRemoteConfig.getString(Parameters.DISTANT_LOCATION_WARNING_SUBTITLE);
//    }
//
//    public long getMapDistanceThreshold() {
//        return firebaseRemoteConfig.getLong(Parameters.MAP_DISTANCE_THRESHOLD);
//    }
//
//    public boolean showMapDialogOnAdt() {
//        return firebaseRemoteConfig.getBoolean(Parameters.SHOW_MAP_DIALOG_ADT);
//    }
//
//    public String getRescheduleConfirmationMessage() {
//        return firebaseRemoteConfig.getString(Parameters.RESCHEDULE_CONFIRMATION_MESSAGE);
//    }
//
//    public String getPayLaterErrorText() {
//        return firebaseRemoteConfig.getString(Parameters.PAY_LATER_ERROR_TEXT);
//    }
//
//    public List<String> getDefaultChatTags() {
//        return DefaultValues.getDefaultChatTags();
//    }
//
//    public String getSbcLayoutDeeplink() {
//        return firebaseRemoteConfig.getString(Parameters.SBC_LAYOUT_DEEPLINK);
//    }
//
//    public String getFeedDeeplink() {
//        return firebaseRemoteConfig.getString(Parameters.FEED_DEEPLINK);
//    }
//
//    public long getSbcMinMembershipCost() {
//        return firebaseRemoteConfig.getLong(Parameters.SBC_MIN_MEMBERSHIP_COST);
//    }
//
//    public String getSbcBannerText() {
//        return firebaseRemoteConfig.getString(Parameters.SBC_BANNER_TEXT);
//    }
//
//    public String getSbcBannerSubtext() {
//        return firebaseRemoteConfig.getString(Parameters.SBC_BANNER_SUBTEXT);
//    }
//
//    public long getRequestRatingFromAppLaunchThreshold() {
//        return firebaseRemoteConfig.getLong(Parameters.REQUEST_RATING_FROM_APP_LAUNCH_THRESHOLD);
//    }
//
//    public long getRatingDeniedSnoozeDuration() {
//        return firebaseRemoteConfig.getLong(Parameters.RATING_DENIED_SNOOZE_DURATION_DAYS);
//    }
//
//    public String getEmailPermissionheading() {
//        return firebaseRemoteConfig.getString(Parameters.USER_EMAIL_PERMISSION_HEADING);
//    }
//
//    public String getEmailPermissionSubheading() {
//        return firebaseRemoteConfig.getString(Parameters.USER_EMAIL_PERMISSION_SUBHEADING);
//    }
//
//    public boolean shouldAutoUpdateLocation() {
//        return firebaseRemoteConfig.getBoolean(Parameters.SHOULD_AUTO_UPDATE_LOCATION);
//    }
//
//    public String getSbcComparatorSbcMemberText() {
//        return firebaseRemoteConfig.getString(Parameters.SBC_COMPARATOR_SBC_MEMBER_TEXT);
//    }
//
//    public String getSbcComparatorNonSbcMemberText() {
//        return firebaseRemoteConfig.getString(Parameters.SBC_COMPARATOR_NON_SBC_MEMBER_TEXT);
//    }
//
//    public String getPlpRecommendationErrorImageUrl() {
//        return firebaseRemoteConfig.getString(Parameters.PLP_PL_RECOMMENDATION_ERROR_IMAGE);
//    }
//
//    public String getSocietyGroupPage() {
//        return firebaseRemoteConfig.getString(Parameters.SOCIETY_GROUP_PAGE);
//    }
//
//    public String getSocietyGroupTitle() {
//        return firebaseRemoteConfig.getString(Parameters.SOCIETY_GROUP_TITLE);
//    }
//
//    public String getMFTPrefix() {
//        return firebaseRemoteConfig.getString(Parameters.MFT_PREFIX);
//    }
//
//    public String getMFTSuffix() {
//        return firebaseRemoteConfig.getString(Parameters.MFT_SUFFIX);
//    }
//
//
//    public List<String> getHttpErrorTrackingKeys() {
//        if (httpErrorTrackingKeys == null) {
//            String json = firebaseRemoteConfig.getString(Parameters.HTTP_ERROR_TRACKING_KEYS);
//            try {
//                httpErrorTrackingKeys = new Gson().fromJson(json, new TypeToken<List<String>>() {
//                }.getType());
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//        return httpErrorTrackingKeys;
//    }
//
//    public HashMap<String, PlatformSpecificRNSupportedPage> getSupportedDeeplinksInNative() {
//        String json = firebaseRemoteConfig.getString(Parameters.SUPPORTED_DEEPLINKS_IN_NATIVE);
//        if (supportedDeeplinksInReactV2 == null) {
//            try {
//                supportedDeeplinksInReactV2 = new Gson().fromJson(json, new TypeToken<HashMap<String, PlatformSpecificRNSupportedPage>>() {
//                }.getType());
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//        return this.supportedDeeplinksInReactV2;
//    }
//
//    public String getFasterDeliveryModalHeading() {
//        return firebaseRemoteConfig.getString(Parameters.FASTER_DELIVERY_MODAL_HEADING);
//    }
//
//    public String getFasterDeliveryModalSubheading() {
//        return firebaseRemoteConfig.getString(Parameters.FASTER_DELIVERY_MODAL_SUBHEADING);
//    }
//
//    public List<Integer> getHttpErrorCodesToTrack() {
//        if (httpErrorCodesToTrack == null) {
//            String json = firebaseRemoteConfig.getString(Parameters.HTTP_ERROR_CODES_TO_TRACK);
//            try {
//                httpErrorCodesToTrack = new Gson().fromJson(json, new TypeToken<List<Integer>>() {
//                }.getType());
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//        return httpErrorCodesToTrack;
//    }
//
//    public String getReferralCodeAmount() {
//        return firebaseRemoteConfig.getString(Parameters.REFERRAL_CODE_AMOUNT);
//    }
//
//    public String getReferralCodeInputHint() {
//        return firebaseRemoteConfig.getString(Parameters.REFERRAL_CODE_INPUT_HINT);
//    }
//
//    public String getFreeStoreDeeplink() {
//        return firebaseRemoteConfig.getString(Parameters.FREE_STORE_DEEPLINK);
//    }
//
//    public String getDealStoreImageUrl() {
//        return firebaseRemoteConfig.getString(Parameters.DEAL_STORE_IMAGE_URL);
//    }
//
//    public double getDealStoreImageRatio() {
//        return firebaseRemoteConfig.getDouble(Parameters.DEAL_STORE_IMAGE_RATIO);
//    }
//
//    public int getSbcCardType() {
//        return secondaryData != null ? secondaryData.getSbcCardType() : SBC_CARD_TYPE_DEFAULT;
//    }
//
//    public String getSbcCartVariationId() {
//        return secondaryData != null ? secondaryData.getSbcCartVariationId() : null;
//    }
//
//    public boolean isShowRatings() {
//        return serverConfig != null && serverConfig.isShowRatings();
//    }
//
//    public String getWebInternalDomains() {
//        return firebaseRemoteConfig.getString(Parameters.WEB_INTERNAL_DOMAINS);
//    }
//
//    public String getWebWhitelistedDomains() {
//        return firebaseRemoteConfig.getString(Parameters.WEB_WHITELISTED_DOMAINS);
//    }
//
//    public boolean giveExtraWebInAppPerm() {
//        return firebaseRemoteConfig.getBoolean(Parameters.GIVE_EXTRA_WEB_INAPP_PERM);
//    }
//
//    public String getRecommendedForYouHint() {
//        return firebaseRemoteConfig.getString(Parameters.RECOMMENDED_FOR_YOU);
//    }
//
//    public String getRecommendedForYouHintNew() {
//        return firebaseRemoteConfig.getString(Parameters.RECOMMENDED_FOR_YOU_NEW);
//    }
//
//    public String getRecommendedForYouLine1() {
//        return firebaseRemoteConfig.getString(Parameters.RECOMMENDED_FOR_YOU_LINE_1);
//    }
//
//    public String getRecommendedForYouLine2() {
//        return firebaseRemoteConfig.getString(Parameters.RECOMMENDED_FOR_YOU_LINE_2);
//    }
//
//    public boolean isShowProductRecommendations() {
//        return serverConfig != null && serverConfig.isShowProductRecommendations();
//    }
//
//    public String getAboutThisReleaseUrl() {
//        return firebaseRemoteConfig.getString(Parameters.ABOUT_THIS_RELEASE_URL);
//    }
//
//    public String getPrivacyPolicyUrl() {
//        return firebaseRemoteConfig.getString(Parameters.LINK_PRIVACY_POLICY);
//    }
//
//    public String getTermsAndConditionsUrl() {
//        return firebaseRemoteConfig.getString(Parameters.LINK_TERMS_AND_CONDITIONS);
//    }
//
//    public List<String> getEnabledFeatures() {
//        return serverConfig != null && ListUtils.isValidList(serverConfig.getEnabledFeatures()) ? serverConfig.getEnabledFeatures() : new ArrayList<>();
//    }
//
//    @Nullable
//    public List<String> getNonCancellableUrls() {
//        return JsonUtilsKt.convertJsonArrayStringToList(firebaseRemoteConfig.getString(Parameters.NON_CANCELLABLE_URLS));
//    }
//
//    public boolean isReportABugEnabled() {
//        return isScreenshotInvocationForBuglifeEnabled() || isShakeInvocationForBuglifeEnabled();
//    }
//
//    public boolean isScreenshotInvocationForBuglifeEnabled() {
//        return getEnabledFeatures().contains(FEATURES.BUGLIFE.getIdentifierKey() + ":screenshot");
//    }
//
//    public boolean isShakeInvocationForBuglifeEnabled() {
//        return getEnabledFeatures().contains(FEATURES.BUGLIFE.getIdentifierKey() + ":shake");
//    }
//
//    public boolean isGrofersGoNavItemEnabled() {
//        return getEnabledFeatures().contains(FEATURES.GROFERS_GO.getIdentifierKey());
//    }
//
//    public boolean isImprovedAddressAdditionEnabled() {
//        return getEnabledFeatures().contains(FEATURES.IMPROVED_ADDRESS_ADDITION.getIdentifierKey());
//    }
//
//    public String getSearchBarPlaceholderText() {
//        for (String featureString : getEnabledFeatures()) {
//            if (featureString.contains(FEATURES.SEARCH_BAR_PLACEHOLDER.getIdentifierKey())) {
//                return featureString.split(":")[1];
//            }
//        }
//        return null;
//    }
//
//    public MapTypes getMapType() {
//        if (getEnabledFeatures().contains(MapTypes.GOOGLE_MAPS.name().toLowerCase()))
//            return MapTypes.GOOGLE_MAPS;
//        else
//            return MapTypes.MAP_MY_INDIA;
//    }
//
//    public boolean isVoiceSearchOnHomeEnabled() {
//        return getEnabledFeatures().contains(FEATURES.VOICE_SEARCH_ON_HOME.getIdentifierKey());
//    }
//
//    public boolean isNewSearchDesignEnabled() {
//        return getEnabledFeatures().contains(FEATURES.NEW_SEARCH_DESIGN.getIdentifierKey());
//    }
//
//    public String getArWorkflowUrl() {
//        return firebaseRemoteConfig.getString(Parameters.AR_INFOGRAPHIC_URL);
//    }
//
//    public double getArWorkflowRatio() {
//        return firebaseRemoteConfig.getDouble(Parameters.AR_INFOGRAPHIC_RATIO);
//    }
//
//    public String getArDealShareMessage() {
//        return firebaseRemoteConfig.getString(Parameters.AR_DEAL_SHARE_MESSAGE);
//    }
//
//    public double getArDealMinOrderAmount() {
//        return firebaseRemoteConfig.getDouble(Parameters.AR_DEAL_MIN_ORDER_AMOUNT);
//    }
//
//    public String getOrderDetailItemMissingText() {
//        return firebaseRemoteConfig.getString(Parameters.ORDER_DETAILS_ITEM_MISSING_TEXT);
//    }
//
//    public String getOrderDetailItemReturnedText() {
//        return firebaseRemoteConfig.getString(Parameters.ORDER_DETAILS_ITEM_RETURNED_TEXT);
//    }
//
//    public long getImpressionsDelayTime() {
//        return firebaseRemoteConfig.getLong(Parameters.IMPRESSIONS_DELAY_TIME);
//    }
//
//    public String getReportABugDeeplink() {
//        return firebaseRemoteConfig.getString(Parameters.REPORT_A_BUG_DEEPLINK);
//    }
//
//    public long getScrollViewSettlingDuration() {
//        return firebaseRemoteConfig.getLong(Parameters.SCROLL_VIEW_SETTLING_DURATION);
//    }
//
//    public List<DynamicNavDrawerItem> getDynamicNavItems() {
//        return serverConfig != null && ListUtils.isValidList(serverConfig.getNavDrawerItems()) ? serverConfig.getNavDrawerItems() : new ArrayList<>();
//    }
//
//    public long getBillbusterTypeId() {
//        return firebaseRemoteConfig.getLong(Parameters.BILLBUSTER_TYPE_ID);
//    }
//
//    public boolean isGiftCardNavEnabled() {
//        return getEnabledFeatures().contains(FEATURES.GIFT_CARD.getIdentifierKey());
//    }
//
//    public String getGiftCardDeeplink() {
//        return firebaseRemoteConfig.getString(Parameters.GIFT_CARD_DEEPLINK);
//    }
//
//    public Long getAnalyticsConfigCacheExpiryMillis() {
//        return firebaseRemoteConfig != null ? firebaseRemoteConfig.getLong(Parameters.ANALYTICS_CONFIG_CACHE_EXPIRY_TIME_MILLIS) : null;
//    }
//
//    public FooterStripInfo getFooterStripInfo() {
//        return secondaryData != null ? secondaryData.getFooterStripInfo() : null;
//    }
//
//    @Nullable
//    public HashMap<String, FooterStripInfo> getDynamicFooterStripInfo() {
//        return secondaryData != null ? secondaryData.getDynamicFooterStripInfo() : null;
//    }
//
//    public long getFreeStoreTypeId() {
//        return firebaseRemoteConfig.getLong(Parameters.FREE_STORE_TYPE_ID);
//    }
//
//    public long getRewardProductTypeId() {
//        return firebaseRemoteConfig.getLong(Parameters.REWARD_PRODUCT_TYPE_ID);
//    }
//
//    public boolean isNDKCrashesMonitoringEnabled() {
//        return firebaseRemoteConfig.getBoolean(Parameters.ENABLE_NDK_CRASHES_MONITORING);
//    }
//
//    public List<TrendingSearch> getTrendingSearches() {
//        String trendingSearchString = DBWrapper.get(CommonLib.SharedPrefsKeys.TRENDING_SEARCHES, null);
//        if (!TextUtils.isEmpty(trendingSearchString)) {
//            List<TrendingSearch> trendingSearchList = new Gson().fromJson(trendingSearchString, new TypeToken<List<TrendingSearch>>() {
//            }.getType());
//            return trendingSearchList;
//        }
//        return null;
//    }
//
//    public String getPremiumSlotMemberMessage() {
//        return firebaseRemoteConfig.getString(Parameters.PREMIUM_SLOT_MEMBER_MESSAGE);
//    }
//
//    public boolean isOcAutoCheck() {
//        return secondaryData != null && secondaryData.ocAutoCheck();
//    }
//
//    public String getEmptySpaceLayout() {
//        return secondaryData != null ? secondaryData.getEmptySpaceLayout() : null;
//    }
//
//    public String getEmptySLPLayout() {
//        return secondaryData != null ? secondaryData.getEmptySLPLayout() : null;
//    }
//
//    public CartSbcDetails getCartSbcDetails() {
//        return secondaryData != null ? secondaryData.getCartSbcDetails() : null;
//    }
//
//    public String getSavedAddressesText() {
//        return firebaseRemoteConfig.getString(Parameters.SAVED_ADDRESSES_TEXT);
//    }
//
//    public String getRecentSearchesText() {
//        return firebaseRemoteConfig.getString(Parameters.RECENT_SEARCHES_TEXT);
//    }
//
//    public String getAddressHeaderText() {
//        return firebaseRemoteConfig.getString(Parameters.ADDRESS_HEADER_TEXT);
//    }
//
//    public String getMapMarkerText() {
//        return firebaseRemoteConfig.getString(Parameters.MAP_MARKER_TEXT);
//    }
//
//    public DialogBoxData getNoNotificationData() {
//        String value = firebaseRemoteConfig.getString(Parameters.NO_NOTIFICATION_DATA);
//        DialogBoxData dialogBoxData;
//        try {
//            dialogBoxData = new Gson().fromJson(value, DialogBoxData.class);
//        } catch (Exception e) {
//            e.printStackTrace();
//            dialogBoxData = new DialogBoxData();
//        }
//        return dialogBoxData;
//    }
//
//    public ADTWarningTexts getADTWarningTexts() {
//        String value = firebaseRemoteConfig.getString(Parameters.ADT_WARNING_TEXTS);
//        ADTWarningTexts adtWarningTexts;
//        try {
//            adtWarningTexts = new Gson().fromJson(value, ADTWarningTexts.class);
//        } catch (Exception e) {
//            e.printStackTrace();
//            adtWarningTexts = new ADTWarningTexts();
//        }
//        return adtWarningTexts;
//    }
//
//    public boolean isJinyEnabled() {
//        return serverConfig != null && serverConfig.getEnabledFeatures().contains(FEATURES.JINY_IO.getIdentifierKey());
//    }
//
//    public boolean isMapExperimentV1Enabled() {
//        return getEnabledFeatures().contains(FEATURES.MAP_EXPERIMENT_V1.getIdentifierKey());
//    }
//
//    @Nullable
//    public BottomSheetData getSbcBottomSheetData() {
//        return secondaryData != null && secondaryData.getSbcMembershipBottomSheetData() != null ? secondaryData.getSbcMembershipBottomSheetData().getData() : null;
//    }
//
//    public boolean isSegmentScreenEventsEnabled() {
//        return firebaseRemoteConfig.getBoolean(Parameters.ENABLE_SEGMENT_SCREEN_EVENTS);
//    }
//
//    public NotificationChannels getNotificationChannelData() {
//        String value = firebaseRemoteConfig.getString(Parameters.NOTIFICATION_CHANNELS);
//        NotificationChannels notificationChannels;
//        try {
//            notificationChannels = new Gson().fromJson(value, NotificationChannels.class);
//        } catch (Exception e) {
//            e.printStackTrace();
//            notificationChannels = new NotificationChannels();
//        }
//        return notificationChannels;
//    }
//
//    public String getString(String key) {
//        return firebaseRemoteConfig.getString(key);
//    }
//
//    public Long getLong(String key) {
//        return firebaseRemoteConfig.getLong(key);
//    }
//
//    public boolean getBoolean(String key) {
//        return firebaseRemoteConfig.getBoolean(key);
//    }
//
//    public Map<String, FirebaseRemoteConfigValue> getAll() {
//        return firebaseRemoteConfig.getAll();
//    }
//
//    public Double getDouble(String key) {
//        return firebaseRemoteConfig.getDouble(key);
//    }
//
//    public WritableMap getFirebaseConstants() {
//        String[] constantKeys = {
//                Parameters.PDP_CONSTANTS,
//                Parameters.THANK_YOU_CONSTANTS,
//                Parameters.GOBD_REWARD_SELECTION_CONSTANTS,
//                Parameters.INVENTORY_INSUFFICIENT_TEXT,
//                Parameters.PLP_TAB_PAGE_SIZE,
//                Parameters.PREPOPULATE_CATEGORY_POS,
//                Parameters.SHOW_PRODUCT_NUM_TAG
//        };
//
//        WritableMap constants = new WritableNativeMap();
//        for (String key : constantKeys) {
//            constants.putString(key, firebaseRemoteConfig.getString(key));
//        }
//        return constants;
//    }
//
//}
//
