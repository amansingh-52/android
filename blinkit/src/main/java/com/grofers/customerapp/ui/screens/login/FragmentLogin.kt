package com.grofers.customerapp.ui.screens.login

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import com.google.android.gms.auth.api.credentials.Credential
import com.grofers.customerapp.R
import com.grofers.customerapp.base.ViewBindingFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.databinding.BFragmentLoginBinding
import com.grofers.customerapp.ui.screens.locationPicker.LocationSearchFragment
import com.grofers.customerapp.ui.screens.login.interfaces.TrueClientCallback
import com.grofers.customerapp.utils.LoginSignUpUtils.RC_HINT
import com.grofers.customerapp.utils.LoginSignUpUtils.fetchLoginHints
import com.grofers.customerapp.utils.LoginSignUpUtils.getIndianMobileNumber
import com.grofers.customerapp.utils.LoginSignUpUtils.isSimCardPresent
import com.grofers.customerapp.utils.LoginSignUpUtils.isValidIndiaMobileNumber
import com.grofers.customerapp.utils.LoginSignUpUtils.isValidMobile
import com.truecaller.android.sdk.TrueClient

class FragmentLogin : ViewBindingFragment<BFragmentLoginBinding>(), View.OnClickListener{
    private var mTrueClient: TrueClient? = null
    private var trueClientCallback: TrueClientCallback? = null
    private var isPhoneInputFocused = false
    private var mPhone = CommonLib.EMPTY_STRING

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        unpackBundle(arguments)
        (activity as? ActivityLogin)?.window?.statusBarColor = resources.getColor(R.color.purple_200)
    }

    private fun unpackBundle(bundle: Bundle?) {
        mPhone = bundle?.getString(CommonLib.BundleConstants.PHONE, CommonLib.EMPTY_STRING) ?: CommonLib.EMPTY_STRING
    }

    private fun setupImageView() {
        val screenWidth = CommonLib.getScreenWidth(context)
        binding.imageViewLogin.layoutParams.width = screenWidth
        binding.imageViewLogin.layoutParams.height = screenWidth
    }

    private fun setupEditTextView() {
        binding.inputPhone.setText(mPhone)
    }

    override fun onClick(v: View?) {
        v?.let {
            when (it.id) {
                R.id.continue_button -> {
                    onContinueClicked()
                }
                R.id.truecaller_button -> {
                    onTrueCallerClicked()
                }
                R.id.skip_login -> {
//                    activity?.setResult(Activity.RESULT_OK)
//                    activity?.finish()

                    fragmentManager?.let { manager ->
                        LocationSearchFragment().show(manager, "location")
                    }
                }
                R.id.terms_of_service -> {
                    val bundle = Bundle()
//                    bundle.putString(CommonLib.BundleConstants.URL, (activity as? ActivityLogin)?.remoteConfigUtils?.termsAndConditionsUrl)
                    bundle.putString(CommonLib.BundleConstants.TITLE, getString(R.string.str_terms_conditions))
                    (activity as? ActivityLogin)?.loadFragment(bundle,
                        Companion.ID_ABOUT_US_DETAIL, "terms&conditions")
                }
                R.id.privacy_policy -> {
                    val bundle = Bundle()
//                    bundle.putString(CommonLib.BundleConstants.URL, (activity as? ActivityLogin)?.remoteConfigUtils?.privacyPolicyUrl)
                    bundle.putString(CommonLib.BundleConstants.TITLE, getString(R.string.str_privacy_policty))
                    (activity as? ActivityLogin)?.loadFragment(bundle,
                        Companion.ID_ABOUT_US_DETAIL, "privacy_policy")
                }
                R.id.input_phone -> {
                    if (activity != null && TextUtils.isEmpty(binding.inputPhone.text) && isSimCardPresent(mContext)) {
                        fetchLoginHints(this)
                    } else {
                    }
                }
                else -> {}
            }
        }
    }


    private fun initListeners() {
        binding.continueButton.setOnClickListener(this)
        binding.truecallerButton.setOnClickListener(this)
        binding.skipLogin.setOnClickListener(this)
        binding.termsOfService.setOnClickListener(this)
        binding.privacyPolicy.setOnClickListener(this)
        binding.inputPhone.setOnClickListener(this)
        binding.inputPhone.setOnFocusChangeListener { _, hasFocus ->
            if (!isPhoneInputFocused) {
                if (activity != null && hasFocus && !isPhoneInputFocused && isSimCardPresent(mContext)) {
                    fetchLoginHints(this)
                    isPhoneInputFocused = true
                }
            }
        }
        binding.inputPhone.setOnEditorActionListener(TextView.OnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                binding.inputPhone.clearFocus()
                onGetOtpAction(null)
                return@OnEditorActionListener true
            }
            false
        })
    }

    private fun setupTrueCaller() {
        if (isTrueCallerPresent()){
            binding.truecallerSection.visibility = View.VISIBLE
            mTrueClient = trueClientCallback!!.trueClient
        }
    }

    private fun isTrueCallerPresent(): Boolean {
        return if (mContext != null) {
            CommonLib.isPackageInstalled(getString(R.string.package_name_truecaller), mContext)
        } else false
    }

    private fun onContinueClicked() {
//        onGetOtpAction(EventConstants.Key.Login.ACTION_TYPE_BUTTON)
        onGetOtpAction(null)
    }

    private fun onGetOtpAction(actionType: String?) {
//        val analyticsData = HashMap<String, Any?>()
//        analyticsData[EventConstants.Key.PHONE_NUMBER] = input_phone.text.toString()
//        analyticsData[EventConstants.Key.Login.ACTION_TYPE] = actionType
//        sendOtpTapped(analyticsData)
        startVerificationProcess()
    }

    private fun startVerificationProcess() {
        val bundle = Bundle()
        val mPhoneNumber: String = binding.inputPhone.text.toString().trim { it <= ' ' }
        val imm = requireContext().getSystemService(
                Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.inputPhone.windowToken, 0)
        if (isValidIndiaMobileNumber(mPhoneNumber)) {
            bundle.putString(CommonLib.BundleConstants.PHONE, mPhoneNumber)
            fragmentLoader.loadFragment(bundle, ActivityLogin.ID_COMPLETE_REGISTRATION, "COMPLETE REGISTRATION")
        } else {
            grofersToast.showToastMessage("Please enter a valid phone number of 10 digits")
        }
    }

    private fun onTrueCallerClicked() {
        activity?.let { mTrueClient?.getTruecallerUserProfile(it) }
    }

    override fun onAttach(activity: Activity) {
        super.onAttach(activity)
        trueClientCallback = activity as ActivityLogin
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when(requestCode) {
            RC_HINT -> {
                if (resultCode == Activity.RESULT_OK) {
                    val credential: Credential? = data?.getParcelableExtra(Credential.EXTRA_KEY)
                    if (isValidMobile(credential?.id!!.trim { it <= ' ' })) {
                        binding.inputPhone.setText(getIndianMobileNumber(credential.id.trim { it <= ' ' }))
                        binding.inputPhone.setSelection(binding.inputPhone.text?.length ?: 0)
                        onGetOtpAction(null)
                    } else {
                        showAToast("Please try again with a different mobile number")
                        binding.inputPhone.setSelection(binding.inputPhone.text?.length ?: 0)
                        showKeyboard(binding.inputPhone)
                    }
                } else {
                    binding.inputPhone.setSelection(binding.inputPhone.text?.length ?: 0)
                    showKeyboard(binding.inputPhone)
                }
            }
            else -> {
                super.onActivityResult(requestCode, resultCode, data)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        // adding delay for smooth transition of status bar colour
//        val handler = Handler()
//        handler.postDelayed({
//            if (activity != null) {
//                (activity as? ActivityLogin)?.window?.statusBarColor =
//                    UIUtils.getColor(context, R.color.purple_200)
//            }
//        }, 200)
    }

//    override fun getScreenType(): ScreenType {
//        return ScreenType.Login
//    }

//    override fun getScreenVisitMode(): ScreenVisitTrackMode {
//        return ScreenVisitTrackMode.AUTO
//    }

    companion object {
        const val ID_ABOUT_US_DETAIL = 101
    }

    override fun setup() {
        setupImageView()
        initListeners()
        setupTrueCaller()
        setupEditTextView()
    }

    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> BFragmentLoginBinding
        get() = BFragmentLoginBinding::inflate
}

