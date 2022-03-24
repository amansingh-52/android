package com.grofers.customerapp.ui.screens.login;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.telephony.TelephonyManager;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.widget.Toolbar;

import com.google.android.gms.auth.api.phone.SmsRetriever;
import com.google.android.gms.auth.api.phone.SmsRetrieverClient;
import com.google.android.gms.common.api.CommonStatusCodes;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.tasks.Task;
import com.grofers.customerapp.R;
import com.grofers.customerapp.base.BaseActivity;
import com.grofers.customerapp.base.BaseFragment;
import com.grofers.customerapp.common.CommonLib;
import com.grofers.customerapp.customclickhandlers.debouncedclicklistener.ClickEventType;
import com.grofers.customerapp.customclickhandlers.debouncedclicklistener.GrofersClickListener;
import com.grofers.customerapp.models.NumberVerification;
import com.grofers.customerapp.networking.livedata.ApiErrorWrapper;
import com.grofers.customerapp.networking.livedata.CustomApiObserver;
import com.grofers.customerapp.ui.screens.login.interfaces.VerifyPhoneCallback;
import com.grofers.customerapp.ui.screens.login.models.Verification;
import com.grofers.customerapp.utils.DeviceInfo;
import com.grofers.customerapp.utils.RemoteConfigUtils;
import com.grofers.customerapp.utils.StringUtils;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.inject.Inject;

import butterknife.BindView;
import butterknife.ButterKnife;

public class FragmentCompleteRegistration extends BaseFragment {

    private final String LOG_TAG = FragmentCompleteRegistration.class.getSimpleName();

    private final String GROFERS_LOGIN_REGEX = "[0-9]{4}";
    private final String ONE_TAP_LOGIN_REGEX = "[0-9]{6}";
    private final String ARG_PHONE_NUMBER = "phone_number";
    private final String ARG_SMS_SENT = "sms_sent";
    private final String ARG_RESEND_OTP = "sms_sent";
    private final int HIGHEST_PRIORITY = 999;
    private final int RESEND_OTP_TIME_SECONDS = 30;
    private final int OTP_LENGTH_6 = 6;
    private final int OTP_LENGTH_4 = 4;
    private final int ONE_TAP_OTP_LENGTH = 6;

    private final int GET_DATA_REQUEST = 1;
    private final int POST_DATA_REQEST = 2;

    private final int VERIFICATION_CODE_LENGTH = 4;

    @Inject
    protected DeviceInfo deviceInfo;

    @Inject
    protected RemoteConfigUtils remoteConfigUtils;

    @BindView(R.id.et_enter_code)
    protected EditText mVerificationCodeEt;

    @BindView(R.id.tv_otp_error)
    protected TextView otpError;

    @BindView(R.id.tv_message)
    protected TextView message;

    @BindView(R.id.tv_resend_code_1)
    protected TextView tvResendCode1;

    @BindView(R.id.tv_resend_code_2)
    protected TextView tvResendCode2;

    @BindView(R.id.tv_forward)
    protected TextView tvForward;

    @BindView(R.id.resend_code_container)
    protected View resendCodeBtn;

    @BindView(R.id.complete_reg_parent_view)
    protected View parentView;

    protected Toolbar toolbar;

    private BaseActivity parentActivity;
    private BroadcastReceiver receiver;
    private CountDownTimer timer;
    private String mPhoneNumber;
    private String requestCode;
    private String referralCode;
    private int maxOtpLength = 4;
    private int payableAmount;
    private boolean smsSent;
    private boolean isResend;
    private boolean oneTapOtpRequest;
    private boolean isOTPAutoDetect;
    private VerifyPhoneCallback verifyPhoneCallback;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        View view = inflater.inflate(R.layout.fragment_completereg, container, false);
        ButterKnife.bind(this, view);

        unpackBundle(savedInstanceState);
        setupView();
        setClickListeners();
        return view;
    }

    private void unpackBundle(Bundle savedInstanceState) {
        Bundle bundle = savedInstanceState != null ? savedInstanceState : getArguments();
        if (bundle != null) {
            mPhoneNumber = bundle.getString(ARG_PHONE_NUMBER);
            smsSent = bundle.getBoolean(ARG_SMS_SENT, false);
            isResend = bundle.getBoolean(ARG_RESEND_OTP, false);
            payableAmount = bundle.getInt(CommonLib.BundleConstants.AMOUNT, 0);
            oneTapOtpRequest = bundle.getBoolean(CommonLib.BundleConstants.ONE_TAP_OTP_REQUEST, false);
            referralCode = bundle.getString(CommonLib.BundleConstants.REFERRAL_CODE);
        }
    }


//    private void initializeActionBar(com.grofers.customerapp.customviews.Toolbar toolbar) {
//        if (toolbar == null) return;
//        final ActionBar actionBar;
//        if (getContext() != null){
//            ((ActivityLogin)getContext()).setSupportActionBar(toolbar);
//            actionBar = ((ActivityLogin)getContext()).getSupportActionBar();
//            if (actionBar != null) {
//                actionBar.setDisplayShowHomeEnabled(true);
//                actionBar.setDisplayShowCustomEnabled(true);
//                actionBar.setDisplayHomeAsUpEnabled(true);
//                actionBar.setElevation(0f);
//            }
//        }
//    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            if (getContext() != null) {
                ((ActivityLogin) getContext()).setPhone(mPhoneNumber);
                ((ActivityLogin) getContext()).onBackPressed();
            }
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupView() {
        parentActivity.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        setHasOptionsMenu(true);

        message.setText(StringUtils.getString(getContext(), R.string.otp_sent, mPhoneNumber));
        showKeyboard(mVerificationCodeEt);
        mVerificationCodeEt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                otpError.setVisibility(View.GONE);
                if (charSequence.length() == maxOtpLength) {
                    verifyOtp(mVerificationCodeEt.getText().toString());
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });
    }

    private void updateOtpTextLength() {
        InputFilter[] FilterArray = new InputFilter[1];
        FilterArray[0] = new InputFilter.LengthFilter(maxOtpLength);
        mVerificationCodeEt.setFilters(FilterArray);
    }

    private void setClickListeners() {
        resendCodeBtn.setOnClickListener(new GrofersClickListener(ClickEventType.PRE_CLICK, null) {
            @Override
            public void onDebouncedClick(View view) {
                super.onDebouncedClick(view);
                initOtpRequest();
            }
        });
    }

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        if (activity instanceof ActivityLogin) {
            parentActivity = (ActivityLogin) activity;
            verifyPhoneCallback = (VerifyPhoneCallback) activity;
        } else
            throw new ClassCastException(activity.getClass().getSimpleName() + " is not parent activity of FragmentCompleteRegistration");
    }


    @Override
    public void onResume() {
        super.onResume();
        String text = mVerificationCodeEt.getText().toString();
        if (text.length() > 0 && text.length() < VERIFICATION_CODE_LENGTH) {
            showKeyboard(mVerificationCodeEt);
        }

        TelephonyManager telMgr = (TelephonyManager) parentActivity.getSystemService(Context.TELEPHONY_SERVICE);
        boolean mIsSimPresent = telMgr.getSimState() == TelephonyManager.SIM_STATE_READY;
        String code = getArguments().getString(ActivityLogin.VERIFICATION_CODE);

        if (!TextUtils.isEmpty(code)) {
            verifyOtp(code);
        } else {
            if (mIsSimPresent) {
                registerFilter(new IntentFilter("com.google.android.gms.auth.api.phone.SMS_RETRIEVED"));
            }
        }

        if (!smsSent || isResend) {
            initOtpRequest();
        }
    }

    private void registerFilter(IntentFilter intentFilter) {
        intentFilter.setPriority(HIGHEST_PRIORITY);
        receiver = new SmsListener();
        parentActivity.registerReceiver(receiver, intentFilter);
    }

    @Override
    public void onPause() {
        hideKeyboard(mVerificationCodeEt);
        super.onPause();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (receiver != null) {
            parentActivity.unregisterReceiver(receiver);
        }

        if (timer != null) timer.cancel();
    }

    @Override
    public void onSaveInstanceState(Bundle outstate) {
        super.onSaveInstanceState(outstate);
        outstate.putBoolean(ARG_SMS_SENT, smsSent);
        outstate.putBoolean(ARG_RESEND_OTP, isResend);
        outstate.putString(ARG_PHONE_NUMBER, mPhoneNumber);
        outstate.putBoolean(CommonLib.BundleConstants.ONE_TAP_OTP_REQUEST, oneTapOtpRequest);
        outstate.putInt(CommonLib.BundleConstants.AMOUNT, payableAmount);
        outstate.putString(CommonLib.BundleConstants.REFERRAL_CODE, referralCode);
    }

    public void requestOtp() {
        startSmsRetriever();
        isResend = false;
    }

    private void startSmsRetriever() {
        SmsRetrieverClient client = SmsRetriever.getClient(getContext());
        Task<Void> task = client.startSmsRetriever();
        task.addOnSuccessListener(aVoid -> initiateOtpRequest());
        task.addOnFailureListener(e -> {
            grofersToast.showToastMessage(StringUtils.getString(getContext(), R.string.something_went_wrong_try_again));
        });
    }

    private void initiateOtpRequest() {
        requestNormalOtp();
    }

    private void requestNormalOtp() {
        apiManager.requestNormalOtp(mPhoneNumber).observe(this, new CustomApiObserver<NumberVerification>() {
            @Override
            public void onApiSuccess(NumberVerification responseBody, String apiUrl) {
                if (responseBody.isSuccess()) {
                    showAToast(responseBody.getMessage());
                    smsSent = true;
                    maxOtpLength = responseBody.isNewOtpFormat() ? OTP_LENGTH_6 :
                            (oneTapOtpRequest ? ONE_TAP_OTP_LENGTH : OTP_LENGTH_4);
                    updateOtpTextLength();
                }
                if (!responseBody.isSuccess() || !responseBody.isSmsSent()) {
                    otpError.setVisibility(View.VISIBLE);
                    otpError.setText("unable to request verification code, please retry.");
                } else {
                    otpError.setVisibility(View.GONE);
                }
            }

            @Override
            public void onErrorResponse(ApiErrorWrapper error) {
                if (error.getThrowable() instanceof IOException) {
                    getFragmentLoader().loadFragment(getArguments(), CommonLib.ID_NO_INTERNET, CommonLib.TAG_NO_INTERNET);
                } else {
                    serverError();
                }
            }

            @Override
            public void onErrorResponse(int responseCode, String apiRequestUrl) {
                switch (responseCode) {
                    case CommonLib.HttpStatus.AUTH_KEY_EXPIRED:
                        requestAuthKey(POST_DATA_REQEST);
                        break;
                    default:
                        serverError();
                        break;
                }
            }
        });
    }

    private void verifyOtp() {
        verifyNormalOtp();
    }

    private void verifyNormalOtp() {
        apiManager.verifyNormalOtp(deviceInfo, requestCode, mPhoneNumber, referralCode).observe(this, new CustomApiObserver<Verification>() {
            @Override
            public void onApiSuccess(Verification responseBody, String apiUrl) {
                verifyPhoneCallback.setReferralCode(referralCode);
                verifyPhoneCallback.onSuccessResponse(responseBody, apiUrl);
                if (!CommonLib.isUserVerifiedByServer(responseBody)) {
                    otpError.setVisibility(View.VISIBLE);
                    otpError.setText(responseBody.getMessage());
                }
            }

            @Override
            public void onErrorResponse(ApiErrorWrapper error) {
                );
                if (error.getThrowable() instanceof IOException) {
                    getFragmentLoader().loadFragment(getArguments(), CommonLib.ID_NO_INTERNET, CommonLib.TAG_NO_INTERNET);
                } else {
                    serverError();
                }
            }

            @Override
            public void onErrorResponse(int responseCode, String apiRequestUrl) {
                if (responseCode == CommonLib.HttpStatus.AUTH_KEY_EXPIRED) {
                    requestAuthKey(GET_DATA_REQUEST);
                } else {
                    serverError();
                }
            }
        });
    }

    private void serverError() {
        getFragmentLoader().loadFragment(getArguments(), CommonLib.ID_SERVER_ERROR, CommonLib.TAG_SERVER_ERROR);
    }

    private void verifyOtp(String otp) {
        if (!TextUtils.isEmpty(otp)) {
            requestCode = otp;
            verifyOtp();
        } else if (verifyVerificationCodeLength(mVerificationCodeEt.getText().toString())) {
            requestCode = mVerificationCodeEt.getText().toString().trim();
            verifyOtp();
        } else {
            otpError.setVisibility(View.VISIBLE);
            otpError.setText("please enter a valid verification code of " + maxOtpLength + " digits");
        }
    }

    public boolean verifyVerificationCodeLength(String verificationCode) {
        return (verificationCode.trim().length() == VERIFICATION_CODE_LENGTH);
    }

    public boolean checkSenderNumberValid(String senderNum) {
        if (senderNum == null)
            return false;
        return (senderNum.contains("GROFRS") || senderNum.contains("LOCODL") || senderNum.contains("GROFER") || senderNum.contains("MOBIKW") || senderNum.contains("IPAYTM") || senderNum.contains("Paytm"));
    }

    private void initOtpRequest() {
        restartTimerForOTP();
        requestOtp();
    }

    private void restartTimerForOTP() {
        tvResendCode1.setText(getResources().getString(R.string.resend_otp_in));
        tvResendCode2.setTextColor(getResources().getColor(R.color.black));
        resendCodeBtn.setEnabled(false);
        tvForward.setVisibility(View.GONE);
        timer = new CountDownTimer(RESEND_OTP_TIME_SECONDS * CommonLib.MS_IN_SECOND, CommonLib.MS_IN_SECOND) {
            @Override
            public void onTick(long millisLeft) {
                if (millisLeft < CommonLib.MS_IN_SECOND)
                    onFinish();
                else {
                    tvResendCode2.setText(String.format("%d sec", millisLeft / CommonLib.MS_IN_SECOND));
                }
            }

            @Override
            public void onFinish() {
                tvResendCode1.setText(getResources().getString(R.string.didnt_receive_code));
                tvResendCode2.setTextColor(getResources().getColor(R.color.grofers_green));
                tvResendCode2.setText(getResources().getString(R.string.resend_otp));
                resendCodeBtn.setEnabled(true);
                tvForward.setVisibility(View.VISIBLE);
            }
        }.start();
    }

    public class SmsListener extends BroadcastReceiver {
        public void onReceive(Context context, Intent intent) {
            final Bundle bundle = intent.getExtras();
            if (bundle != null) {
                if (SmsRetriever.SMS_RETRIEVED_ACTION.equals(intent.getAction()))
                    readSmsThroughRetriever(bundle);
            }
        }

        private void readSmsThroughRetriever(Bundle bundle) {
            Status status = (Status) bundle.get(SmsRetriever.EXTRA_STATUS);
            switch (status.getStatusCode()) {
                case CommonStatusCodes.SUCCESS:
                    String message = (String) bundle.get(SmsRetriever.EXTRA_SMS_MESSAGE);
                    if (!TextUtils.isEmpty(message)) {
                        Matcher matcher = Pattern.compile(oneTapOtpRequest ? ONE_TAP_LOGIN_REGEX : GROFERS_LOGIN_REGEX).matcher(message);
                        if (matcher.find()) {
                            requestCode = matcher.group().trim();
                            mVerificationCodeEt.setText(requestCode);
                            isOTPAutoDetect = true;
                        } else {
                            otpError.setVisibility(View.VISIBLE);
                            otpError.setText(StringUtils.getString(getContext(), R.string.cant_read_otp));
                        }
                    }

                    break;
                case CommonStatusCodes.TIMEOUT:
                    // Waiting for SMS timed out (5 minutes)
                    otpError.setVisibility(View.VISIBLE);
                    otpError.setText(StringUtils.getString(getContext(), R.string.request_timed_out));
                    break;
            }
        }
    }
}
