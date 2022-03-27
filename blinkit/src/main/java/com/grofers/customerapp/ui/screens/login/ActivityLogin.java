package com.grofers.customerapp.ui.screens.login;

import android.app.Activity;
import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.util.Supplier;
import androidx.lifecycle.ViewModelProvider;

import com.grofers.customerapp.R;
import com.grofers.customerapp.base.BaseLocationActivity;
import com.grofers.customerapp.common.CommonLib;
import com.grofers.customerapp.common.DeviceLocation;
import com.grofers.customerapp.common.GrofersDatabaseManager;
import com.grofers.customerapp.models.address.Address;
import com.grofers.customerapp.ui.screens.login.interfaces.ButtonClickListener;
import com.grofers.customerapp.ui.screens.login.interfaces.NoResourceButtonClickCallback;
import com.grofers.customerapp.ui.screens.login.interfaces.TrueClientCallback;
import com.grofers.customerapp.ui.screens.login.interfaces.VerifyPhoneCallback;
import com.grofers.customerapp.ui.screens.login.models.Verification;
import com.grofers.customerapp.utils.FragmentTransitionUtil;
import com.grofers.customerapp.utils.RemoteConfigUtils;
import com.grofers.customerapp.utils.UIUtils;
import com.mindorks.framework.mvvm.ViewModelProviderFactory;
import com.truecaller.android.sdk.ITrueCallback;
import com.truecaller.android.sdk.TrueClient;
import com.truecaller.android.sdk.TrueError;
import com.truecaller.android.sdk.TrueProfile;

import javax.inject.Inject;

/**
 * Created by Abhi1 on 09/01/15.
 */
public class ActivityLogin extends BaseLocationActivity implements NoResourceButtonClickCallback, ButtonClickListener, ITrueCallback,
 TrueClientCallback, VerifyPhoneCallback {

    private final String LOG_TAG = ActivityLogin.class.getSimpleName();

    public static final int ID_COMPLETE_REGISTRATION = 2;
    public static final int ID_ABOUT_US_DETAIL = 101;
    private final int ID_TAKE_PHONE_NUMBER = 1;
    private final int ID_NU_LOGIN = 3;
    private final String ARG_IS_CALL_MADE = "call_made";
    private final String ARG_PHONE_NUMBER = "phone_number";
    private final String ARG_APICALL_COUNT = "api_call_count";
    private final long DEFAULT_SLEEP_TIME = 2000L;
    private final String TAG_COMPLETE_REGISTRATION = "complete_registration";
    private final int CALL_COUNT_LIMIT = 7;

    private final String ADDRESS_ACTIVITY = "address_activity";
    private final String ACTIVITY_TO_OPEN = "activity_to_open";
    private final String ARG_CURRENT_FRAGMENT_ID = "current_fragment_id";

    public static final String VERIFICATION_CODE = "CODE";
    private final String TAG_TAKE_PHONE_NUMBER = "take_phone_number";
    private final int TRUECALLER_VERIFY_REQUEST = 1;

    @Inject
    public RemoteConfigUtils remoteConfigUtils;

    @Inject
    public GrofersDatabaseManager grofersDatabaseManager;


    public boolean smsSent;
    private int currentId;
    private boolean call;
    private String phone;
    private int callCount;
    private Handler handler;
    private Runnable runnable;

    private boolean oneTapOtpRequest;
    private int payableAmount;

    private Bundle verificationBundle = null;
    private Bundle bundle;

    private TrueClient mTrueClient;
    private TrueProfile mTrueProfile;

    private String referralCode;
    private String redirectUrl;

    private Verification verification;
    private boolean isOpenedFromBackPress = false;
    private LoginVM loginVM;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        setupStatusBar();
        setupViewModel();
        if (savedInstanceState == null) {
            currentId = -1;
            smsSent = false;
            call = false;
            callCount = 0;
            if (getIntent() != null) {
                bundle = new Bundle();

                oneTapOtpRequest = getIntent().getBooleanExtra(CommonLib.BundleConstants.ONE_TAP_OTP_REQUEST, false);
                payableAmount = getIntent().getIntExtra(CommonLib.BundleConstants.AMOUNT, 0);
                referralCode = getIntent().getStringExtra(CommonLib.BundleConstants.REFERRAL_CODE);
                redirectUrl = getIntent().getStringExtra(CommonLib.BundleConstants.REDIRECT_DEEPLINK);

                bundle.putString(CommonLib.BundleConstants.REFERRAL_CODE, referralCode);
                bundle.putInt(CommonLib.BundleConstants.AMOUNT, payableAmount);
                bundle.putBoolean(CommonLib.BundleConstants.ONE_TAP_OTP_REQUEST, oneTapOtpRequest);
                boolean isReferralFlowEnabled = getIntent().getBooleanExtra(CommonLib.BundleConstants.IS_REFERRAL_FLOW_ENABLED, remoteConfigUtils.isShowReferralLogin());
                isReferralFlowEnabled = isReferralFlowEnabled || !TextUtils.isEmpty(referralCode);
                bundle.putBoolean(CommonLib.BundleConstants.IS_REFERRAL_FLOW_ENABLED, isReferralFlowEnabled);
            }
            openLoginFragment(bundle);
        } else {
            oneTapOtpRequest = savedInstanceState.getBoolean(CommonLib.BundleConstants.ONE_TAP_OTP_REQUEST, false);
            payableAmount = savedInstanceState.getInt(CommonLib.BundleConstants.AMOUNT, 0);
            currentId = savedInstanceState.getInt(ARG_CURRENT_FRAGMENT_ID);
            call = savedInstanceState.getBoolean(ARG_IS_CALL_MADE);
            phone = savedInstanceState.getString(ARG_PHONE_NUMBER);
            callCount = savedInstanceState.getInt(ARG_APICALL_COUNT);
            if (call)
                makeApiCall();
        }

        if (!oneTapOtpRequest) {
            mTrueClient = new TrueClient(this, this);
        }

        handler = new Handler();
        runnable = new Runnable() {
            @Override
            public void run() {
                makeApiCall();
            }
        };
    }

    private void setupViewModel() {
        Supplier supplier = (Supplier) () -> new LoginVM(new LoginRepo());
        loginVM = new ViewModelProvider(this, new ViewModelProviderFactory(LoginVM.class, supplier)).get(LoginVM.class);
    }

    private void openLoginFragment(Bundle bundle) {
        fetchDeviceLocation();
        FragmentLogin fragmentLogin = new FragmentLogin();
        fragmentLogin.setArguments(bundle);
        getSupportFragmentManager().beginTransaction().add(R.id.login_container, fragmentLogin, "Take Phone Number").commit();
    }

    private void setupStatusBar() {
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.purple_500));
    }

    private void fetchDeviceLocation() {
        detectLocation(
            new DeviceLocation.DeviceLocationResultCallback() {
                @Override
                public void gotLocation(Location location) {
                    CommonLib.onLocationChanged(
                        grofersDatabaseManager,
                        String.valueOf(location.getLatitude()),
                        String.valueOf(location.getLongitude()),
                        null,
                        Address.SOURCE_GPS
                    );
                }

                @Override
                public void showLoader() {

                }

                @Override
                public void hideLoader() {

                }

                @Override
                public void failed() {

                }
            }
            , DeviceLocation.LocationUpdateType.ONE_SHOT);
    }

    @Override
    public void onResume() {
        super.onResume();
        setFragmentContainerID(R.id.login_container);
        if (call) {
            callCount = 0;
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    makeApiCall();
                }
            }, DEFAULT_SLEEP_TIME);
        }
    }

    @Override
    public void onPostResume() {
        super.onPostResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        handler.removeCallbacks(runnable);
    }

    private void verifyUser() {
        call = false;
        callCount++;

        if(loginVM == null) return;
        loginVM.verifyUser(phone);
        loginVM.getVerifyUserLd().observe(this, verification -> {
            if (verification.isVerified()) {
                saveUserDataInSharedPreferences(verification);
                CommonLib.copyProductPopupsOnLogin();
                finishActivityWithSuccess(verification);
            } else {
                handler.postDelayed(runnable, DEFAULT_SLEEP_TIME);
            }
        });
    }

    private void saveUserDataInSharedPreferences(Verification verification) {
        String email = verification.getUser().getEmail();
        String name = verification.getUser().getName();
        String phone = verification.getUser().getPhone();
        String imageUrl = verification.getUser().getImage();
        long userId = verification.getUser().getId();

//        DBWrapper.getInstance().save(CommonLib.SharedPrefsKeys.ACCESS_TOKEN, verification.getAccessToken());
//        DBWrapper.getInstance().save(CommonLib.SharedPrefsKeys.USER_ID, userId);
//        if (!TextUtils.isEmpty(email)) {
//            DBWrapper.getInstance().save(CommonLib.SharedPrefsKeys.USER_EMAIL, email);
//        }
//        if (!TextUtils.isEmpty(name)) {
//            DBWrapper.getInstance().save(CommonLib.SharedPrefsKeys.USER_NAME, name);
//        }
//        if (!TextUtils.isEmpty(imageUrl)) {
//            DBWrapper.getInstance().save(CommonLib.SharedPrefsKeys.USER_IMAGE, imageUrl);
//        }
//
//        DBWrapper.getInstance().save(CommonLib.SharedPrefsKeys.USER_PHONE, phone);
//        DBWrapper.getInstance().save(CommonLib.SharedPrefsKeys.IS_BABA, verification.getUser().isBaba());

        showAToast(getString(R.string.logged_in_text));
//        DBWrapper.getInstance().close();
    }

    private void finishActivityWithSuccess(Verification verification) {
        if (!TextUtils.isEmpty(redirectUrl)){
//            deeplinkAction.performAction(this, redirectUrl, null);
        }
        else {
            Bundle bundle = new Bundle();
            bundle.putParcelable(CommonLib.BundleConstants.USER, verification.getUser());

            Intent intent = new Intent();
            intent.putExtras(bundle);
            intent.putExtra(CommonLib.BundleConstants.LOGIN_TYPE_KEY, getIntent().getIntExtra(CommonLib.BundleConstants.LOGIN_TYPE_KEY, -1));

            setResult(Activity.RESULT_OK, intent);
        }
        finish();
    }

    private void makeApiCall() {
        if (checkCallCountLimit(callCount)) {
            if (!oneTapOtpRequest)
                verifyUser();
        } else {
            showAToast("could not verify the number");
        }
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean checkCallCountLimit(int callCount) {
        return (callCount < CALL_COUNT_LIMIT);
    }

    @Override
    public void onBackPressed() {
        if (currentId == ID_COMPLETE_REGISTRATION) {
            isOpenedFromBackPress = true;
            loadFragment(verificationBundle, ID_NU_LOGIN, TAG_TAKE_PHONE_NUMBER);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public void loadFragment(Bundle bundle, int fragmentId, String tag) {
        super.loadFragment(bundle, fragmentId, tag);
        currentId = fragmentId;
        switch (fragmentId) {
            case ID_NU_LOGIN: {
                if (!isActivityDestroyed()) {
                    FragmentLogin fragment = new FragmentLogin();
                    bundle.putString(CommonLib.BundleConstants.PHONE, phone);
                    fragment.setArguments(bundle);
                    getSupportFragmentManager().beginTransaction()
                        .replace(R.id.login_container, fragment, tag).commit();
                }
            }
            break;
            case ID_COMPLETE_REGISTRATION: {
                if (!isActivityDestroyed()) {
                    verificationBundle = bundle;
                    FragmentCompleteRegistration fragment = new FragmentCompleteRegistration();
                    bundle.putInt(CommonLib.BundleConstants.AMOUNT, payableAmount);
                    bundle.putBoolean(CommonLib.BundleConstants.ONE_TAP_OTP_REQUEST, oneTapOtpRequest);
                    fragment.setArguments(bundle);
                    FragmentTransitionUtil.getForwardAnimatedFragmentTransaction(getSupportFragmentManager())
                            .replace(R.id.login_container, fragment, tag).commit();
                }
            }
            break;
            case ID_ABOUT_US_DETAIL: {
                if (!isActivityDestroyed()) {
                    UIUtils.hideKeyboard(this);
                    FragmentAboutUsDetail fragment = new FragmentAboutUsDetail();
                    fragment.setArguments(bundle);
                    FragmentTransitionUtil.getForwardAnimatedFragmentTransaction(getSupportFragmentManager())
                        .replace(R.id.login_container, fragment, tag).addToBackStack(tag)
                        .commit();
                } else {

                }
            }
            break;
            case CommonLib.ID_SERVER_ERROR:
            loadServerErrorFragment(bundle);
            break;
            case CommonLib.ID_NO_INTERNET:
            loadNoInternetFragment(bundle);
            break;
            default:
            throw new UnsupportedOperationException("Fragment with id " + fragmentId + " not found");
        }
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(ARG_CURRENT_FRAGMENT_ID, currentId);
        outState.putBoolean(ARG_IS_CALL_MADE, call);
        outState.putString(ARG_PHONE_NUMBER, phone);
        outState.putInt(ARG_APICALL_COUNT, callCount);
        outState.putBoolean(CommonLib.BundleConstants.ONE_TAP_OTP_REQUEST, oneTapOtpRequest);
        outState.putInt(CommonLib.BundleConstants.AMOUNT, payableAmount);
    }

    @Override
    public void noResourceButtonClicked(Bundle bundle) {
        int tag = bundle.getInt(CommonLib.NoResourceConstants.TAG);
        switch (tag) {
            case CommonLib.ID_SERVER_ERROR:
            case CommonLib.ID_NO_INTERNET:
            bundle.putString(ACTIVITY_TO_OPEN, getIntent().getStringExtra(ADDRESS_ACTIVITY));
            bundle.putString(VERIFICATION_CODE, null);

            if (bundle.getString(CommonLib.BundleConstants.PHONE) == null) {
                loadFragment(bundle, ID_TAKE_PHONE_NUMBER, TAG_TAKE_PHONE_NUMBER);
                if (bundle.getInt(CommonLib.BundleConstants.API_CALL_ID) == TRUECALLER_VERIFY_REQUEST)
                    mTrueClient.getTruecallerUserProfile(this);
            } else
                loadFragment(bundle, ID_COMPLETE_REGISTRATION, TAG_COMPLETE_REGISTRATION);
            break;
        }
    }

    @Override
    public void onButtonClicked(View view) {
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onSuccesProfileShared(@NonNull TrueProfile trueProfile) {
        mTrueProfile = trueProfile;
        verifyTruecaller(trueProfile);
    }

    @Override
    public void onFailureProfileShared(@NonNull final TrueError trueError) {

        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (trueError.getErrorType() == TrueError.ERROR_TYPE_NETWORK) {
                    Bundle bundle = new Bundle();
                    bundle.putInt(CommonLib.BundleConstants.API_CALL_ID, TRUECALLER_VERIFY_REQUEST);
                    loadFragment(bundle, CommonLib.ID_NO_INTERNET, CommonLib.TAG_NO_INTERNET);
                } else if (trueError.getErrorType() == TrueError.ERROR_TYPE_TRUESDK_TOO_OLD)
                    showAToast(getString(R.string.truecaller_not_updated));
                else if (trueError.getErrorType() != TrueError.ERROR_TYPE_USER_DENIED && trueError.getErrorType() != TrueError.ERROR_TYPE_UNAUTHORIZED_USER)
                    showAToast(getString(R.string.truecaller_login_error_message));
            }
        }, 0);
    }

    @Override
    protected void onActivityResult(final int requestCode, final int resultCode, final Intent data) {
        if (mTrueClient != null && mTrueClient.onActivityResult(requestCode, resultCode, data)) {
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void verifyTruecaller(TrueProfile trueProfile) {
        if (loginVM == null) return;
        loginVM.verifyTruecaller(trueProfile.payload, trueProfile.signature);
        loginVM.getVerifyTruecallerLd().observe(this, this::onSuccessResponse);
    }

    public void onSuccessResponse(Verification verification) {
        this.verification = verification;
        if (CommonLib.isUserVerifiedByServer(verification)) {
//            deviceInfo.setUserAttributes(verification.getUserAttributes());
            long userId = verification.getUser().getId();
//            DBWrapper.getInstance()
//                .save(CommonLib.SharedPrefsKeys.ACCESS_TOKEN, verification.getAccessToken())
//                .save(CommonLib.SharedPrefsKeys.WALLET_ID, verification.getUser().getWalletId())
//                .save(CommonLib.SharedPrefsKeys.USER_ID, userId);
//            String email = verification.getUser().getEmail();
//            String name = verification.getUser().getName();
//            String phone = verification.getUser().getPhone();
//            String imageUrl = verification.getUser().getImage();
//
//            if (!TextUtils.isEmpty(email)) {
//                DBWrapper.getInstance().save(CommonLib.SharedPrefsKeys.USER_EMAIL, email);
//            }
//            if (!TextUtils.isEmpty(name)) {
//                DBWrapper.getInstance().save(CommonLib.SharedPrefsKeys.USER_NAME, name);
//            }
//            if (!TextUtils.isEmpty(imageUrl)) {
//                DBWrapper.getInstance().save(CommonLib.SharedPrefsKeys.USER_IMAGE, imageUrl);
//            }
//
//            DBWrapper.getInstance().save(CommonLib.SharedPrefsKeys.USER_PHONE, phone);
//            DBWrapper.getInstance().save(CommonLib.SharedPrefsKeys.IS_BABA, verification.getUser().isBaba());
//            DBWrapper.getInstance().close();

            CommonLib.copyProductPopupsOnLogin();

            if (!TextUtils.isEmpty(verification.getMessage())) {
                showAToast(verification.getMessage());
            }
         setResult(Activity.RESULT_OK);
         finish();
        }
    }

    @Override
    public void setReferralCode(String referralCode) {
        this.referralCode = referralCode;
    }

    @Override
    public TrueClient getTrueClient() {
        return mTrueClient;
    }

    public boolean isTrueCallerPresent() {
        return CommonLib.isPackageInstalled(getString(R.string.package_name_truecaller), this);
    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {
        super.onPointerCaptureChanged(hasCapture);
    }

    @Override
    public void noResourceBackPressed() {

    }
}