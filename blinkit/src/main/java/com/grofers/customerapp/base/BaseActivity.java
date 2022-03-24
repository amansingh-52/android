package com.grofers.customerapp.base;

import static com.grofers.customerapp.utils.PermissionUtils.REQUEST_CAMERA;
import static com.grofers.customerapp.utils.PermissionUtils.REQUEST_CAM_STORAGE;
import static com.grofers.customerapp.utils.PermissionUtils.REQUEST_CONTACT;
import static com.grofers.customerapp.utils.PermissionUtils.REQUEST_EMAIL;
import static com.grofers.customerapp.utils.PermissionUtils.REQUEST_LOCATION;
import static com.grofers.customerapp.utils.PermissionUtils.REQUEST_STORAGE;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ParseException;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NavUtils;
import androidx.core.app.TaskStackBuilder;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.grofers.customerapp.base.interfaces.ChangeFragment;
import com.grofers.customerapp.base.interfaces.IAddToCartProductImageAnimation;
import com.grofers.customerapp.base.interfaces.PermissionListener;
import com.grofers.customerapp.common.CommonLib;
import com.grofers.customerapp.customdialogs.CustomDialogBox;
import com.grofers.customerapp.ui.screens.login.interfaces.NoResourceButtonClickCallback;
import com.grofers.customerapp.utils.PermissionUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by Amandeep Anguralla on 3/12/15.
 */
public abstract class BaseActivity extends AppCompatActivity implements ChangeFragment, NoResourceButtonClickCallback, PermissionListener,
        GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener {

    public static final String FROM_DEEPLINK = "fromDeepLink";
    public static final int ID_DEEPLINK_NOT_VALID = 199;
    public static final int LOCATION_SETTINGS = 111;

    private int DEFAULT_REFRESH_TIME = 15 * 60;

//    @Inject
//    protected RemoteConfigUtils remoteConfig;
//
//    @Inject
//    DispatchingAndroidInjector<Fragment> fragmentInjector;
//
//    @Inject
//    protected AnalyticsManager analyticsManager;
//
//    @Inject
//    protected UniversalAttributes universalAttributes;
//
//    @Inject
//    protected GrofersDatabaseManager grofersDatabaseManager;
//
//    @Inject
//    protected UserCartInstanceData userCartInstanceData;
//
//    @Inject
//    protected ApiManager apiManager;
//
//    @Inject
//    protected GrofersToast grofersToast;
//
//    @Inject
//    protected MembershipInfo membershipInfo;
//
//    @Inject
//    protected DeeplinkAction deeplinkAction;
//
//    @Inject
//    protected DeviceInfo deviceInfo;
//
//    @Inject
//    protected ReactEventPublisher reactEventPublisher;
//
//    @Inject
//    protected ReactNativeHelper reactNativeHelper;

    private boolean activityStopped;
    private boolean activityDestroyed;
    private boolean instanceStateRestored;
    private String screenEntrySource;
    protected boolean fromNotification;
    protected boolean isBackToBeHandledByParent = true;
    protected boolean isExitAnimation = true;
    protected boolean userClickedToDismiss = false;
    protected int fragmentContainerID;
    protected GoogleApiClient mGoogleApiClient;
    protected Uri.Builder uriBuilder;
    protected String mTitle;
    protected String mDescription;
    private long lastRefreshTimestamp;
    protected Map<String, Object> interfaceMap;

    private String uniqueId;
    private ImageView cartProductAnimationView;
    private View cartIconToolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Injection of Activity using Dagger
        // It is crucial to call AndroidInjection.inject() before super.onCreate() in an Activity,
        // since the call to super attaches Fragments from the previous activity instance during configuration
        // change, which in turn injects the Fragments.
        // In order for the Fragment injection to succeed, the Activity must already be injected.
//        AndroidInjection.inject(this);

        // https://developer.android.com/reference/android/os/StrictMode.html
        // StrictMode is most commonly used to catch accidental disk or network access on the
        // application's main thread, where UI operations are received and animations take place.
        // Keeping disk and network operations off the main thread makes for much smoother,
        // more responsive applications. By keeping your application's main thread responsive,
        // you also prevent ANR dialogs from being shown to users.
        addCursorStrictMode();

        setupCallbacks();

        super.onCreate(savedInstanceState);

//        setScreenAttributes();
//        universalAttributes.updateScreenAttribute(true, this, screenAttributesHandler.getScreenAttributes());
//
//        firebaseAnalytics = FirebaseAnalytics.getInstance(this);

        CommonLib.updateApis();

        notificationActions();
        initializeIndexingParams();
        if (savedInstanceState == null)
            savedInstanceState = getIntent().getExtras();
        else {
            lastRefreshTimestamp = savedInstanceState.getLong(CommonLib.BundleConstants.LAST_REFRESH_TIMESTAMP, 0);
        }
        populateAttrsFromBundle(savedInstanceState);
        instanceStateRestored = true;
        copyCouponCode();
//        updateStatusBarColorForDebug();
//        if (ScreenVisitTrackMode.AUTO == getScreenVisitMode()) {
//            trackScreenVisit();
//        }
    }

//    public void updateStatusBarColorForDebug() {
//        // Debug mode : Changing color of status bar when url is not live url
//        if (!Api.GrofersApi.isLive()) {
//            UIUtils.darkenStatusBar(this, R.color.orange_circle_color);
//        } else {
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
//            }
//            if (this instanceof ActivityHomeScreen) {
//                UIUtils.setStatusBarColor(this, R.color.GRO3);
//            } else {
//                UIUtils.setStatusBarColor(this, R.color.statusbar);
//            }
//        }
//    }

//    @Override
//    public AndroidInjector<Fragment> supportFragmentInjector() {
//        return fragmentInjector;
//    }

    protected void setupCallbacks() {
        // Overriden in Children
        initializeInterfaceMapIfRequired();
    }

    private void initializeInterfaceMapIfRequired() {
        if (interfaceMap == null) {
            interfaceMap = new HashMap<>();
        }
    }

    protected void addInterfaceToMap(String callbackKey, Object interfaceObject) {
        initializeInterfaceMapIfRequired();
        if (interfaceObject != null) {
            interfaceMap.put(callbackKey, interfaceObject);
        }
    }

    public Map<String, Object> getInterfaceMap() {
        return this.interfaceMap;
    }

    private void copyCouponCode() {
        String coupon = getIntent().getStringExtra(CommonLib.BundleConstants.COUPON_CODE);
        if (!TextUtils.isEmpty(coupon)) {
            CommonLib.copyCouponCodeToClipboard(this, coupon, null);
            getIntent().removeExtra(CommonLib.BundleConstants.COUPON_CODE);
        }
    }

    private void populateAttrsFromBundle(Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            // source
            if (savedInstanceState.containsKey(CommonLib.BundleConstants.DEEPLINK)) {
                String deeplink = savedInstanceState.getString(CommonLib.BundleConstants.DEEPLINK);
                if (deeplink != null) {
                    Uri parsedDeeplink = Uri.parse(deeplink);
                    screenEntrySource = parsedDeeplink.getQueryParameter(CommonLib.BundleConstants.ENTRY_SOURCE);
                }
            } else if (savedInstanceState.containsKey(CommonLib.BundleConstants.ENTRY_SOURCE)) {
                screenEntrySource = savedInstanceState.getString(CommonLib.BundleConstants.ENTRY_SOURCE);
            }
            // unique id
            if (savedInstanceState.containsKey(CommonLib.BundleConstants.SCREEN_UUID)) {
                uniqueId = savedInstanceState.getString(CommonLib.BundleConstants.SCREEN_UUID);
            }
        }
    }

    private void addCursorStrictMode() {
//        if (BuildConfig.DEBUG) {
//            StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder()
//                    .detectDiskReads()
//                    .detectDiskWrites()
//                    .detectNetwork()   // or .detectAll() for all detectable problems
//                    .penaltyLog()
//                    .build());
//            StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder()
//                    .detectLeakedSqlLiteObjects()
//                    .detectLeakedClosableObjects()
//                    .penaltyLog()
//                    .build());
//        }
    }

    private void notificationActions() {
//        Bundle bundle = null;
//        fromNotification = getIntent().getBooleanExtra(CommonLib.BundleConstants.FROM_NOTIFICATION, false);
//        if (fromNotification) {
//            universalAttributes.getAppEntryAttributes().setNotificationEntryData();
//            bundle = getIntent().getBundleExtra(CommonLib.BundleConstants.NOTIFICATION_BUNDLE);
//
//            if (!getIntent().getBooleanExtra(CommonLib.BundleConstants.NOTIFICATION_ACTION_MAIN, false)) {
//                new NotificationUtil(this, deeplinkAction).clearNotification(getIntent().getIntExtra(CommonLib.BundleConstants.NOTIFICATION_TYPE_ID, 0));
//            }
//        }
//
//        if (bundle != null) {
//            Map<String, String> notificationParams = CommonLib.getMapFromBundle(bundle);
//            notificationParams.put(GrofersAnalytics.TAG_NOTIFICATION_SOURCE, "Internal");
//            notificationParams.put(CommonLib.SharedPrefsKeys.REGISTRATION_ID, deviceInfo.getRegistrationId());
//        }
    }

    /**
     * Is activity destroyed.
     *
     * @return the boolean
     */
    public boolean isActivityDestroyed() {
        return isDestroyed();
    }

    /**
     * Sets activity destroyed.
     *
     * @param activityDestroyed the activity destroyed
     */
    protected void setActivityDestroyed(boolean activityDestroyed) {
        this.activityDestroyed = activityDestroyed;
    }

    @Override
    protected void onRestart() {
        super.onRestart();
//        setScreenAttributes();
//        universalAttributes.updateScreenAttribute(false, this, screenAttributesHandler.getScreenAttributes());
    }

    @Override
    protected void onStart() {
        super.onStart();
        instanceStateRestored = true;
        activityDestroyed = false;
        activityStopped = false;
    }

    @Override
    protected void onResume() {
        super.onResume();
//        PageAttributesHandler.INSTANCE.updatePage(getScreenAttributesModel());
//        universalAttributes.getCartAttributes().initializeLoader(this);
        userClickedToDismiss = false;

        if (toRefresh()) {
            if (lastRefreshTimestamp == 0) lastRefreshTimestamp = System.currentTimeMillis();
            else if (lastRefreshTimestamp + getRefreshTime() < System.currentTimeMillis()) {
                lastRefreshTimestamp = System.currentTimeMillis();
                refreshPage();
            }
        }
        sendScreenVisitEvent();
    }

    @Override
    protected void onPause() {
        super.onPause();
//        UIUtils.hideKeyboard(this);
//        CustomRetrofitBuilder.getInstance().cancelAllExceptNonCancellableUrlList(remoteConfig.getNonCancellableUrls());
    }

    private void sendScreenVisitEvent() {
//        analyticsManager.sendScreenVisitEvent(this);
    }

    /**
     * Override this method if custom refresh time is required. Default is DEFAULT_REFRESH_TIME seconds ( {@link #DEFAULT_REFRESH_TIME } )
     *
     * @return the refresh time in milliseconds
     */
    protected long getRefreshTime() {
        return DEFAULT_REFRESH_TIME * 1000;
    }

    /**
     * This method is called if page is resumed after expiration of refresh time
     * Override this to have custom implementation of page refresh
     */
    protected void refreshPage() {
        finish();
        overridePendingTransition(0, 0);
        startActivity(getIntent());
        overridePendingTransition(0, 0);
    }

    public void setRefreshTime(int time) {
        DEFAULT_REFRESH_TIME = time;
    }

    /**
     * Override this method to return true if you want to refresh the page
     *
     * @return whether to refresh this page or not on expiration of refresh time
     */
    protected boolean toRefresh() {
        return false;
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();
        instanceStateRestored = true;
    }

    @Override
    protected void onStop() {
        activityStopped = true;
        instanceStateRestored = false;
        super.onStop();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(CommonLib.BundleConstants.LAST_REFRESH_TIMESTAMP, lastRefreshTimestamp);
        outState.putString(CommonLib.BundleConstants.SCREEN_UUID, uniqueId);
        outState.putString(CommonLib.BundleConstants.ENTRY_SOURCE, screenEntrySource);
        instanceStateRestored = false;
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        instanceStateRestored = true;
    }


    public boolean isInstanceStateRestored() {
        return instanceStateRestored;
    }

    /**
     * Sets activity stopped.
     *
     * @param isActivityStopped the is activity stopped
     */
    protected void setActivityStopped(boolean isActivityStopped) {
        this.activityStopped = isActivityStopped;
    }

    /**
     * Function to check that if Activity has already called on stop or not
     *
     * @return true if activity is stopped
     */
    public boolean isActivityStopped() {
        return activityStopped;
    }

    @Override
    public void loadFragment(Bundle bundle, int fragmentId, String tag) {
        if (!isInstanceStateRestored())
            return;
        switch (fragmentId) {
            case ID_DEEPLINK_NOT_VALID:
//                String largeText = "", smallText = "", toolbarTitle;
//                if (bundle != null) {
//                    largeText = bundle.getString("title");
//                    smallText = bundle.getString("sub-title");
//                }
//                if (findViewById(R.id.toolbar) != null)
//                    toolbarTitle = null;
//                else
//                    toolbarTitle = "";
//                getSupportFragmentManager().beginTransaction().replace(fragmentContainerID, CommonLib.getNoResourceFragment(toolbarTitle, R.drawable.emp_server_error, largeText, smallText, "Start Shopping", ID_DEEPLINK_NOT_VALID)).commitAllowingStateLoss();
                break;
            default:
                break;
        }
    }

//    private void addCrashlyticsScreenBreadcrumbLogs() {
//        CrashlyticsManager.INSTANCE.leaveBreadcrumbs(
//                CrashlyticsConstants.previousScreen,
//                StringUtils.defaultIfEmpty(PageAttributesHandler.INSTANCE.getLastPageModel().getPageMeta().getPageName(), ""));
//        CrashlyticsManager.INSTANCE.leaveBreadcrumbs(
//                CrashlyticsConstants.currentScreen,
//                StringUtils.defaultIfEmpty(PageAttributesHandler.INSTANCE.getCurrentPageModel().getPageMeta().getPageName(), ""));
//        CrashlyticsManager.INSTANCE.setCustomFilterData(
//                CrashlyticsConstants.screenName,
//                PageAttributesHandler.INSTANCE.getCurrentPageModel().getPageMeta().getPageName());
//    }

    public void hideKeyboard(final View view) {
        new Handler().post(new Runnable() {
            @Override
            public void run() {
                InputMethodManager imm = ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE));
                if (imm != null && view != null)
                    imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        });
    }

    public void showKeyboard(final View view) {
        view.postDelayed(new Runnable() {
            @Override
            public void run() {
                view.requestFocus();
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null)
                    imm.showSoftInput(view, InputMethodManager.RESULT_UNCHANGED_SHOWN);
            }
        }, 50);
    }

    public void showAToast(final String toastMessage) {
//        grofersToast.showToastMessage(toastMessage);
    }

    public void showAToast(final String toastMessage, final int gravity, final int xoffset, final int yoffset) {
//        grofersToast.showToastMessage(toastMessage, gravity, xoffset, yoffset);
    }

    protected void putString(@NonNull Map<String, String> values, @NonNull String... keys) {
        putDefault(values, CommonLib.DEFAULT, keys);
    }

    protected void putInt(@NonNull Map<String, String> values, @NonNull String... keys) {
        putDefault(values, CommonLib.DEFAULT_INT, keys);
    }

    protected void putBool(@NonNull Map<String, String> values, @NonNull String... keys) {
//        putDefault(values, GrofersAnalytics.TAG_NO, keys);
    }

    protected void putDefault(@NonNull Map<String, String> values, String defaultKey, @NonNull String... keys) {
        CommonLib.putDefault(values, defaultKey, keys);
    }

    public void showDialog(DialogFragment dialogFragment, String tag) {
        if (!isActivityDestroyed() && !isFinishing() && isInstanceStateRestored() && !dialogFragment.isAdded())
            dialogFragment.show(getSupportFragmentManager(), tag);
    }

    @Override
    public void onBackPressed() {
        if (!isInstanceStateRestored())
            return;
        isBackToBeHandledByParent = true;
        if (CommonLib.shouldUpRecreateTask(this) && NavUtils.getParentActivityIntent(this) != null) {
            // .....................................................handling backpress from notifications
            Intent upIntent = NavUtils.getParentActivityIntent(this);
            upIntent.putExtra(CommonLib.BundleConstants.FROM_NOTIFICATION, true);
            TaskStackBuilder.create(this)
                    .addNextIntentWithParentStack(upIntent)
                    .startActivities();
            finish();
        } else if (getSupportFragmentManager() != null && getSupportFragmentManager().getBackStackEntryCount() > 0) {
            String fragmentTag = getSupportFragmentManager().getBackStackEntryAt(getSupportFragmentManager().getBackStackEntryCount() - 1).getName();
            Fragment currentFragment = getCurrentFragment();
//            if (currentFragment instanceof BaseFragment)
//                isBackToBeHandledByParent = ((BaseFragment) currentFragment).onBackPressed();
//            if (isBackToBeHandledByParent) {
//                super.onBackPressed();
//                if (isExitAnimation)
//                    showExitAnimation();
//            }
        } else if (getSupportFragmentManager() != null && getSupportFragmentManager().getFragments() != null && getSupportFragmentManager().getFragments().size() > 0) {
            for (Fragment currentFragment : getSupportFragmentManager().getFragments()) {
//                if (currentFragment instanceof BaseFragment)
//                    isBackToBeHandledByParent = ((BaseFragment) currentFragment).onBackPressed();
            }
            if (isBackToBeHandledByParent) {
                super.onBackPressed();
                if (isExitAnimation)
                    showExitAnimation();
            }
        } else {
            super.onBackPressed();
            if (isExitAnimation)
                showExitAnimation();
        }
    }

    public Fragment getCurrentFragment() {
        int backStackCount = getSupportFragmentManager().getBackStackEntryCount();
        if (backStackCount > 0) {
            String fragmentTag = getSupportFragmentManager().getBackStackEntryAt(backStackCount - 1).getName();
            return getSupportFragmentManager().findFragmentByTag(fragmentTag);
        }
        return null;
    }

    public void loadServerErrorFragment() {
        loadServerErrorFragment(null);
    }

    protected void loadServerErrorFragment(@Nullable Bundle bundle) {
        loadCommonFragment(CommonLib.getServerErrorFragment(this), CommonLib.TAG_SERVER_ERROR, bundle);
    }

    protected void loadNoInternetFragment() {
        loadNoInternetFragment(null);
    }

    protected void loadNoInternetFragment(@Nullable Bundle bundle) {
        loadCommonFragment(CommonLib.getNoInternetFragment(this), CommonLib.TAG_NO_INTERNET, bundle);
    }

    private void loadCommonFragment(Fragment fragment, String tag, @Nullable Bundle bundle) {
//        if (bundle != null) {
//            fragment.getArguments().putAll(bundle);
//        }
//        if (isInstanceStateRestored()) {
//            if (fragmentContainerID == 0)
//                getSupportFragmentManager().beginTransaction().replace(R.id.activity_blank_container, fragment, tag).commitAllowingStateLoss();
//            else
//                getSupportFragmentManager().beginTransaction().replace(fragmentContainerID, fragment, tag).commitAllowingStateLoss();
//        }
    }

    public void load404Deeplink(Bundle bundle) {
//        if (findViewById(R.id.toolbar) != null)
//            bundle.putString(CommonLib.NoResourceConstants.TOOLBAR_TITLE, null);
        loadFragment(bundle, ID_DEEPLINK_NOT_VALID, null);
    }

    protected void showExitAnimation() {
//        this.overridePendingTransition(R.anim.slide_in_from_left, R.anim.slide_out_to_right);
    }

    @Override
    public abstract void noResourceButtonClicked(Bundle bundle);

    @Override
    public void noResourceBackPressed() {
        onBackPressed();
    }

    public void setFragmentContainerID(int fragmentContainerID) {
        this.fragmentContainerID = fragmentContainerID;
    }

    protected void initializeIndexingParams() {
//        mGoogleApiClient = new GoogleApiClient.
//                Builder(this.getApplicationContext())
//                .addApi(AppIndex.API)
//                .addApi(LocationServices.API)
//                .build();
//        uriBuilder = new Uri.Builder().scheme(Api.GrofersApi.SCHEME_APP).authority(getPackageName()).appendPath("grofers.com");
        mTitle = "Online Grocery";
        mDescription = "Hyperlocal e-commerce";
    }

//    public Action getAction() {
//        Thing object = new Thing.Builder()
//                .setName(mTitle)
//                .setDescription(mDescription)
//                .setUrl(uriBuilder.build())
//                .build();
//
//        return new Action.Builder(Action.TYPE_VIEW)
//                .setObject(object)
//                .setActionStatus(Action.STATUS_TYPE_COMPLETED)
//                .build();
//    }

    @Nullable
    @Override
    public Uri getReferrer() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            return super.getReferrer();
        }

        Intent intent = this.getIntent();
        Uri referrer = (Uri) intent.getExtras().get("android.intent.extra.REFERRER");
        if (referrer != null) {
            return referrer;
        }

        String referrer_name = intent.getStringExtra("android.intent.extra.REFERRER_NAME");

        if (referrer_name != null) {
            try {
                return Uri.parse(referrer_name);
            } catch (ParseException e) {
            }
        }

        return null;
    }

    //Dangerous Permissions
    /* calendar, camera, contacts, location, microphone, phone, sensors, sms, storage
     */

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        Map<Integer, Boolean> hasAskedBefore;
        hasAskedBefore = PermissionUtils.getHasAskedBeforeMap();

        switch (requestCode) {
            case REQUEST_CAMERA:
            case REQUEST_STORAGE:
            case REQUEST_LOCATION:
            case REQUEST_EMAIL:
            case REQUEST_CONTACT:
                hasAskedBefore.put(requestCode, true);
//                DBWrapper.getInstance().save(CommonLib.SharedPrefsKeys.HAS_ASKED_BEFORE, hasAskedBefore).close();

                if (verifyPermissions(grantResults)) {
                    permissionGranted(requestCode);

                } else {
                    if (PermissionUtils.hasAskedBefore(requestCode) && !PermissionUtils.shouldShowRPR(permissions, BaseActivity.this)) {
                        permissionDeniedNeverAskAgain(requestCode);
                    } else {
                        permissionDenied(requestCode);
                    }
                }
                break;

            case REQUEST_CAM_STORAGE:
                int[] permsCodes = new int[2];
                permsCodes[0] = PermissionUtils.REQUEST_STORAGE;
                permsCodes[1] = PermissionUtils.REQUEST_CAMERA;

                for (int code : permsCodes)
                    hasAskedBefore.put(code, true);
//                DBWrapper.getInstance().save(CommonLib.SharedPrefsKeys.HAS_ASKED_BEFORE, hasAskedBefore).close();

                if (verifyPermissions(grantResults)) {
                    permissionGranted(requestCode);
                } else {
                    for (int code : permsCodes) {
                        if (PermissionUtils.hasAskedBefore(code) && !PermissionUtils.shouldShowRPR(permissions, BaseActivity.this)) {
                            permissionDeniedNeverAskAgain(requestCode);
                            break;
                        }
                    }
                    permissionDenied(requestCode);
                }
                break;

            default:
                break;
        }
    }

    public static boolean verifyPermissions(int[] grantResults) {
        // At least one result must be checked.
        if (grantResults.length < 1) {
            return false;
        }

        // Verify that each required permission has been granted, otherwise return false.
        for (int result : grantResults) {
            if (result != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    @Override
    @CallSuper
    public void permissionGranted(int requestCode) {

    }

    @Override
    public void permissionDenied(int requestCode) {

    }

    @Override
    public void permissionDeniedNeverAskAgain(int requestCode) {

    }

    @Override
    public void onConnected(@Nullable Bundle bundle) {
    }

    @Override
    public void onConnectionSuspended(int i) {
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {
    }

    public static void launchSystemSettings(String toastMsg, Context context) {
        BaseActivity parentActivity = ((BaseActivity) context);
        CustomDialogBox dialogBox = (CustomDialogBox) parentActivity.getSupportFragmentManager().findFragmentByTag(CommonLib.DialogConstants.LAUNCH_PERM_SETTINGS);
        if (dialogBox != null)
            dialogBox.dismiss();
        Intent intent = new Intent();
        intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
        Uri uri = Uri.fromParts("package", ((BaseActivity) context).getPackageName(), null);
        intent.setData(uri);
        parentActivity.startActivityForResult(intent, LOCATION_SETTINGS);
    }

    public void logoutUser(boolean deleteCart) {
//        universalAttributes.getCartAttributes().invalidateCart();
//        CommonLib.logoutUser(grofersDatabaseManager, deleteCart, membershipInfo, reactEventPublisher);
    }

//    @Override
//    public void setScreenAttributes() {
//
//    }
//
//    @Override
//    public final void addScreenAttribute(@NonNull String key, @Nullable String value) {
//        screenAttributesHandler.addScreenAttribute(key, value);
//    }
//
//    protected void trackScreenVisit() {
//        if (getPageVisitHandler() != null && getScreenVisitMode() != ScreenVisitTrackMode.NONE) {
//            getPageVisitHandler().trackScreenVisit(getScreenAttributesModel());
//        }
////        addCrashlyticsScreenBreadcrumbLogs();
//    }
//
//    @Override
//    public ITrackScreen getPageVisitHandler() {
//        if (trackScreenManager == null) {
//            trackScreenManager = new TrackScreenManager();
//        }
//        return trackScreenManager;
//    }
//
//    @NotNull
//    @Override
//    public ScreenVisitTrackMode getScreenVisitMode() {
//        return ScreenVisitTrackMode.NONE;
//    }
//
//    // todo: to be made abstract
//    @NotNull
//    @Override
//    public ScreenType getScreenType() {
//        return ScreenType.None;
//    }
//
//    public PageMeta getScreenMetaFromResponse() {
//        return null;
//    }
//
//    @NotNull
//    @Override
//    public PageAttributesModel getScreenAttributesModel() {
//        return new PageAttributesModel(getScreenUUID(), PageMetaUtils.constructPageMeta(getScreenMetaFromResponse(), getScreenType(), getCustomScreenProperties()));
//    }
//
//    public HashMap<String, Object> getCustomScreenProperties() {
//        return null;
//    }
//
//    @NotNull
//    @Override
//    public String getScreenUUID() {
//        if (uniqueId == null) {
//            uniqueId = UUID.randomUUID().toString();
//        }
//        return uniqueId;
//    }
//
//    @Nullable
//    @Override
//    public String getScreenEntrySource() {
//        return screenEntrySource;
//    }
}
