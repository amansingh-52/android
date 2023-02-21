package com.grofers.customerapp.ui.screens.login


import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.StringDef
import androidx.lifecycle.ViewModelProvider
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsEvent
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.tracking.Constants
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.LoadingErrorState
import com.blinkit.blinkitCommonsKit.ui.snippets.type1.getRadiusForImageType
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.blinkit.blinkitCommonsKit.utils.extensions.setImageDataWithPlaceholder
import com.grofers.blinkitanalytics.AnalyticsManager
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.events.core.TrackPayload
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.events.models.EventConstants.Name.BOTTOM_SHEET_DISMISSED
import com.grofers.blinkitanalytics.events.models.EventConstants.Name.CROSS_BUTTON_CLICKED
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseBottomSheetFragment
import com.grofers.customerapp.base.roundedRectBgDrawableWithStrokeAndFeedback
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.EventConstants.Value.LOGIN_WITH_ZOMATO
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.databinding.FragmentZUserDetailsLoginBottomSheetBinding
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlayType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.ProgressBarSizeType
import com.grofers.customerapp.ui.nitroerroroverlay.models.NitroOverlayData
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.grofers.customerapp.ui.screens.login.interfaces.VerifyPhoneCallback
import com.grofers.customerapp.ui.screens.login.models.UserDetails
import com.grofers.customerapp.ui.screens.support.utils.Constants.CLIENT_ID
import com.grofers.customerapp.ui.screens.support.utils.Constants.LOGIN_WITH_OTHER_METHODS
import com.grofers.customerapp.ui.screens.support.utils.Constants.ZTOKEN
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.base.ViewModelProviderFactory
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.image.ImageType
import com.zomato.ui.atomiclib.data.image.ZImageData
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener
import com.zomato.ui.atomiclib.utils.clipView
import com.zomato.ui.atomiclib.utils.getDimensionPixelOffset
import payments.zomato.paymentkit.nativeotp.view.DottedUnderlineSpan

class ZUserDetailsLoginBottomSheetFragment :
    BaseBottomSheetFragment<FragmentZUserDetailsLoginBottomSheetBinding>() {

    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FragmentZUserDetailsLoginBottomSheetBinding
        get() = FragmentZUserDetailsLoginBottomSheetBinding::inflate

    private var loginBottomSheetVM: ZUserDetailsLoginBottomSheetVM? = null

    private var loginSharedVM: LoginVM? = null

    private val queryParams by lazy {
        arguments?.getSerializable(CommonLib.BundleConstants.QUERY_PARAMS) as? HashMap<*, *>
    }

    override fun getTheme(): Int {
        return R.style.QDCustomBottomSheetDialogTheme
    }

    override fun afterViewCreated() {
        super.afterViewCreated()
        initView()
        setupCrossIcon()
        setupViewModel()
        setupObservers()
        fetchData()
    }

    private fun initView() {
        isCancelable = false
        clipView(
            binding.container,
            resources.getDimension(
                com.blinkit.blinkitCommonsKit.R.dimen.sushi_spacing_base
            ),
            requireContext().getDimensionPixelOffset(com.blinkit.blinkitCommonsKit.R.dimen.sushi_spacing_pico)
        )
        clipView(binding.loginButton, ResourceUtils.getDimension(R.dimen.sushi_spacing_base), 0)
        LoginSignUpUtils.setClickableTermsOnTextView(
            requireContext(),
            binding.textMainTermsContainer,
            ResourceUtils.getString(R.string.login_terms),
            (context as? ActivityLogin)?.remoteConfigUtils
        )

        val dottedUnderlineSpan1 =
            DottedUnderlineSpan(
                ResourceUtils.getColor(R.color.sushi_grey_400),
                ResourceUtils.getString(R.string.phone_number_choice_text),
                context
            )
        val finalSpanBuilderStr =
            SpannableStringBuilder(ResourceUtils.getString(R.string.phone_number_choice_text))
        finalSpanBuilderStr.setSpan(
            dottedUnderlineSpan1,
            0,
            ResourceUtils.getString(R.string.phone_number_choice_text).length,
            Spanned.SPAN_INCLUSIVE_EXCLUSIVE
        )

        binding.phonenumberLogin.setText(finalSpanBuilderStr, TextView.BufferType.SPANNABLE)
        binding.loginButton.visibility = View.VISIBLE
        binding.loginButton.roundedRectBgDrawableWithStrokeAndFeedback(
            backgroundColor = ResourceUtils.getColor(R.color.sushi_red_500),
            cornerRadius = ResourceUtils.getDimension(R.dimen.sushi_spacing_base),
            strokeColor = ResourceUtils.getColor(R.color.sushi_red_500),
            rippleColor = ResourceUtils.getColor(R.color.sushi_red_600)
        )
        binding.loginButtonImage.setImageDrawable(ResourceUtils.getDrawable(R.drawable.zomato))
        binding.loginButton.setOnClickListener {
            safeLet(
                queryParams?.get(ZTOKEN) as? String,
                queryParams?.get(CLIENT_ID) as? String
            ) { ztoken, clientId ->
                loginBottomSheetVM?.verifyZlogin(ztoken, clientId)
            }
            InteractionAnalytics.trackClick(
                hashMapOf(
                    Pair(
                        com.grofers.quickdelivery.base.tracking.Constants.EVENT_NAME,
                        EventConstants.Key.Login.ZOMATO_LOGIN_CLICKED
                    ),
                    Pair(
                        EventConstants.Key.CTA_TEXT,
                        LOGIN_WITH_ZOMATO
                    ),
                    Pair(
                        EventConstants.Key.ENTRY_SOURCE_ID,
                        queryParams?.get(CLIENT_ID)
                    )
                )
            )
        }
        binding.phonenumberLogin.setOnClickListener {
            InteractionAnalytics.trackClick(
                hashMapOf(
                    (Constants.EVENT_NAME to BOTTOM_SHEET_DISMISSED),
                    (Constants.CLICK_SOURCE to LOGIN_WITH_OTHER_METHODS)
                )
            )
            dismiss()
            loginSharedVM?.setZBottomSheetLoginIntent(ZBottomSheetLoginAction.LOGIN_WITH_PHONE_NUMBER)
        }
    }

    private fun setupCrossIcon() {
        binding.topButtonContainer.root.visibility = View.VISIBLE
        binding.topButtonContainer.root.setOnClickListener {
            InteractionAnalytics.trackClick(
                hashMapOf(
                    (Constants.EVENT_NAME to BOTTOM_SHEET_DISMISSED),
                    (Constants.CLICK_SOURCE to CROSS_BUTTON_CLICKED)
                )
            )
            if (isInResumedState()) {
                dismiss()
            }
        }
    }

    private fun fetchData() {
        safeLet(
            queryParams?.get(ZTOKEN) as? String,
            queryParams?.get(CLIENT_ID) as? String
        ) { ztoken, clientId ->
            loginBottomSheetVM?.fetchUserDetails(ztoken, clientId)
        }
    }

    private fun setupObservers() {
        loginBottomSheetVM?.fetchUserDetailsLd?.observe(this) {
            AnalyticsManager.track(TrackPayload(AnalyticsEvent.ZomatoUserDetailsFetched.event))
            if (it.data?.valid == true) {
                it.data.userDetails?.let { it1 -> setUserDetails(it1) }
            } else {
                var toastMessage = ResourceUtils.getString(R.string.try_again)
                if (it?.success == false && it.error?.errorMessage != null) {
                    toastMessage = it.error.errorMessage.message
                }
                activity.showGrofersToast(toastMessage)
                InteractionAnalytics.trackClick(hashMapOf((Constants.EVENT_NAME to BOTTOM_SHEET_DISMISSED)))
                dismiss()
            }
        }

        loginBottomSheetVM?.showLoader?.observe(this) {
            if (it) {
                binding.apply {
                    loginButtonImage.visibility = View.INVISIBLE
                    loginButtonText.visibility = View.INVISIBLE
                    pbLoginButton.visibility = View.VISIBLE
                }
            } else {
                binding.apply {
                    loginButtonImage.visibility = View.VISIBLE
                    loginButtonText.visibility = View.VISIBLE
                    pbLoginButton.visibility = View.GONE
                }
            }
        }

        loginBottomSheetVM?.verifyZloginLd?.observe(this) { verification ->
            if (verification?.isVerified == true) {
                (activity as? VerifyPhoneCallback)?.let {
                    dismiss()
                    it.onSuccessResponse(
                        verification
                    )
                    it.trackLoginSuccessful(EventConstants.Key.Login.ZOMATO)
                }
            } else {
                loginBottomSheetVM?.setButtonLoader(false)
                activity.showGrofersToast(verification?.message)
            }
        }

        loginBottomSheetVM?.loadingErrorOverlayDataType?.observe(viewLifecycleOwner) {
            when (it.state) {
                LoadingErrorState.LOADING -> {
                    binding.nitroOverlay.apply {
                        visibility = View.VISIBLE
                        setItem(NitroOverlayData().apply {
                            overlayType = OverlayType.PROGRESS_VIEW
                            overlaySizeType = OverlaySizeType.FULL_SCREEN
                            progressBarSizeType = ProgressBarSizeType.DEFAULT
                        })
                    }
                }
                LoadingErrorState.NONE -> {
                    binding.nitroOverlay.apply {
                        visibility = View.GONE
                        setItem(NitroOverlayData().apply {
                            overlayType = OverlayType.NONE
                            overlaySizeType = OverlaySizeType.FULL_SCREEN
                        })
                    }
                }
                LoadingErrorState.ERROR -> {
                    binding.nitroOverlay.apply {
                        visibility = View.VISIBLE
                        setItem(NitroOverlayData().apply {
                            overlayType = OverlayType.NO_CONTENT_VIEW
                            overlaySizeType = OverlaySizeType.RECYCLER_VIEW_ITEM
                            ncvType =
                                if (NetworkUtils.isNetworkAvailable(requireContext())) NoContentViewType.TYPE_SOMETHING_WRONG
                                else NoContentViewType.TYPE_NO_INTERNET
                            ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                fetchData()
                            }
                            ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                fetchData()
                            }
                        })
                    }
                }
                else -> {}
            }
        }
    }

    private fun setUserDetails(userDetails: UserDetails) {
        val radiusForTypeCircle =
            resources.getDimensionPixelSize(com.zomato.ui.lib.R.dimen.size_80).div(2f)
        val radius = getRadiusForImageType(binding.topImage, ImageType.CIRCLE, radiusForTypeCircle)
        binding.topImage.cornerRadius = radius
        binding.topImage.setImageDataWithPlaceholder(
            ZImageData.create(
                userDetails.image?.let { ImageData(url = it, type = ImageType.CIRCLE) }
            ), placeholderDrawable = ResourceUtils.getDrawable(R.drawable.z_user_image))
        binding.titleText.text = userDetails.name
        binding.subtitleText.text = userDetails.phoneNumber
        binding.titleText.visibility = View.VISIBLE
    }

    private fun setupViewModel() {
        if (activity != null) {
            loginBottomSheetVM = ViewModelProvider(
                requireActivity(),
                ViewModelProviderFactory(ZUserDetailsLoginBottomSheetVM::class.java) {
                    ZUserDetailsLoginBottomSheetVM(
                        LoginRepo()
                    )
                }
            )[ZUserDetailsLoginBottomSheetVM::class.java]
            loginSharedVM = ViewModelProvider(
                requireActivity(),
                ViewModelProviderFactory(LoginVM::class.java) {
                    LoginVM(
                        LoginRepo()
                    )
                }
            )[LoginVM::class.java]
        }
    }

    override fun getBaseViewModel(): BaseViewModel? {
        return null
    }

    override fun getScreenVisitMode(): ScreenVisitTrackMode {
        return ScreenVisitTrackMode.AUTO
    }

    override fun getScreenEventName(): String? {
        return ScreenEventName.ZomatoUserDetailsBottomSheetVisit.event
    }

    override fun getScreenType(): ScreenType {
        return ScreenType.ZomatoUserDetailsBottomSheet
    }

    override fun getCustomScreenProperties(): HashMap<String, Any?>? {
        return hashMapOf(
            Pair(
                EventConstants.Key.ENTRY_SOURCE_ID,
                queryParams?.get(CLIENT_ID)
            )
        )
    }

    companion object {
        const val Z_LOGIN_BOTTOM_SHEET_TAG = "z_login_bottom_sheet"

        @JvmStatic
        fun newInstance(extras: Bundle? = null) =
            ZUserDetailsLoginBottomSheetFragment().apply {
                arguments = (extras ?: Bundle())
            }
    }

}

@StringDef(
    ZBottomSheetLoginAction.LOGIN_WITH_PHONE_NUMBER
)
@kotlin.annotation.Retention(AnnotationRetention.SOURCE)
annotation class ZBottomSheetLoginAction {
    companion object {
        const val LOGIN_WITH_PHONE_NUMBER = "login_with_phone_number"
    }
}