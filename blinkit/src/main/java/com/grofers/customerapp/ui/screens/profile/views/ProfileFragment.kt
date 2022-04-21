package com.grofers.customerapp.ui.screens.profile.views

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import com.grofers.customerapp.R
import com.grofers.customerapp.common.preferences.Constants
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.databinding.FragmentProfileBinding
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlayType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.ProgressBarSizeType
import com.grofers.customerapp.ui.nitroerroroverlay.models.NitroOverlayData
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.grofers.customerapp.ui.screens.aboutUs.AboutUsActivity
import com.grofers.customerapp.ui.screens.address.userAddresses.views.UserAddressesActivity
import com.grofers.customerapp.ui.screens.home.HomeActivity
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.ui.screens.profile.ProfileRepository
import com.grofers.customerapp.ui.screens.profile.ProfileSpacingHelper
import com.grofers.customerapp.ui.screens.profile.ProfileViewModel
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionBarItemData
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionItemsBarVH
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionItemsBarVR
import com.grofers.customerapp.ui.screens.profile.snippets.profileFooter.ProfileFooterVR
import com.grofers.customerapp.ui.screens.support.views.CustomerSupportActivity
import com.grofers.customerapp.ui.screens.wallet.views.WalletActivity
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.ShareUtils
import com.grofers.quickdelivery.base.BaseRecyclerViewInitializerImpl
import com.grofers.quickdelivery.base.BaseRvViewInitializer
import com.grofers.quickdelivery.base.SpacingHelper
import com.grofers.quickdelivery.base.action.blinkitaction.deserializer.BlinkitGenericActionData
import com.grofers.quickdelivery.base.action.popup.BlinkitDialogFragment
import com.grofers.quickdelivery.base.action.popup.BlinkitPopupData
import com.grofers.quickdelivery.base.action.popup.BottomShowcaseData
import com.grofers.quickdelivery.base.interaction.InteractionClickHandler
import com.grofers.quickdelivery.base.interaction.NextActionListener
import com.grofers.quickdelivery.base.views.loadingerroroverlay.LoadingErrorState
import com.grofers.quickdelivery.quickDeliveryCrystalPage.base.Provider
import com.grofers.quickdelivery.quickDeliveryCrystalPage.view.viewrenderer.SnippetSeparatorVR
import com.grofers.quickdelivery.ui.base.payments.PaymentRepository
import com.grofers.quickdelivery.ui.base.payments.PaymentViewModel
import com.grofers.quickdelivery.ui.base.payments.views.PaymentFragment
import com.grofers.quickdelivery.ui.screens.cart.models.CartImageTextData
import com.grofers.quickdelivery.ui.screens.orderhistory.BlinkitOrderHistoryActivity
import com.mindorks.framework.mvvm.ViewModelProviderFactory
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter
import com.zomato.ui.atomiclib.utils.rv.viewrenderer.ZTextVR
import com.zomato.ui.lib.data.listing.TextListingData
import com.zomato.ui.lib.utils.rv.viewrenderer.TextIconItemViewRenderer
import com.zomato.ui.lib.utils.rv.viewrenderer.TextTagItemViewRenderer
import dagger.hilt.android.AndroidEntryPoint
import payments.zomato.commons.model.DefaultPaymentInformation
import payments.zomato.commons.paymentkitutils.PaymentInstrument

@AndroidEntryPoint
class ProfileFragment : PaymentFragment<FragmentProfileBinding, ProfileRepository>(),
    InteractionClickHandler,
    Provider {

    private val baseRvView: BaseRvViewInitializer by lazy {
        BaseRecyclerViewInitializerImpl(
            recyclerView = binding.rv,
            owner = this,
            viewModel = viewModel,
            verticalRenders = getVerticalRenderers(),
            activity = requireActivity(),
            spacingConfigurationProvider = ::getSpacingConfigProvider,
        )
    }

    private val viewModel: ProfileViewModel by lazy {
        val supplier: Supplier<ProfileViewModel> =
            Supplier<ProfileViewModel> {
                ProfileViewModel(
                    apiFetcher = ProfileRepository(),
                    paymentRepo = PaymentRepository()
                )
            }
        ViewModelProvider(
            this,
            ViewModelProviderFactory(ProfileViewModel::class.java, supplier)
        ).get(
            ProfileViewModel::class.java
        )
    }

    override fun onResume() {
        super.onResume()
        initViews()
    }

    private fun getVerticalRenderers(): MutableList<Any> {
        return arrayListOf(
            SnippetSeparatorVR(),
            ActionItemsBarVR(object : ActionItemsBarVH.ActionItemBarInteraction {
                override fun onActionItemClicked(actionBarItemData: ActionBarItemData) {
                    when (actionBarItemData.clickAction?.actionType) {
                        Constants.ProfileActionKeys.OPEN_MANAGE_PAYMENTS -> {
                            if (LoginSignUpUtils.isUserLoggedIn()) {
                                openManagePayments()
                            } else {
                                openLoginActivity()
                            }
                        }
                        "open_support" -> {
                            if (LoginSignUpUtils.isUserLoggedIn()) {
                                startActivity(Intent(activity, CustomerSupportActivity::class.java))
                            } else {
                                openLoginActivity()
                            }
                        }
                        //TODO: Replace this once deeplink flow is implemented
                        "deeplink" -> {
                            if (LoginSignUpUtils.isUserLoggedIn()) {
                                startActivity(Intent(activity, WalletActivity::class.java))
                            } else {
                                openLoginActivity()
                            }
                        }
                    }
                }
            }),
            ZTextVR(),
            ProfileFooterVR(),
            TextIconItemViewRenderer(object : TextIconItemViewRenderer.TextIconItemInteraction {
                override fun onItemClicked(data: TextListingData) {
                    when (data.title?.text) {
                        "Address Book" -> {
                            if (LoginSignUpUtils.isUserLoggedIn()) {
                                UserAddressesActivity.startActivity(activity)
                            } else {
                                openLoginActivity()
                            }
                        }
                        "Order History" -> {
                            if (LoginSignUpUtils.isUserLoggedIn()) {
                                startActivity(
                                    Intent(
                                        activity,
                                        BlinkitOrderHistoryActivity::class.java
                                    )
                                )
                            } else {
                                openLoginActivity()
                            }
                        }
                        "Share The App" -> {
                            activity?.let { ShareUtils.shareApp(it) }
                        }
                        "Log Out" -> {
                            this@ProfileFragment.childFragmentManager.let {
                                it.fragments.find { it1 -> it1 is BlinkitDialogFragment }
                                    ?.let { return }

                                BlinkitDialogFragment.showFragment(
                                    BottomShowcaseData.getFromNetworkData(
                                        BlinkitPopupData(
                                            null, null, BlinkitPopupData.ExtraData(
                                                null,
                                                heading = BlinkitPopupData.PopupTextObject(
                                                    text = "LOG OUT"
                                                ),
                                                body = BlinkitPopupData.PopupTextObject(
                                                    text = "Are your sure do you want to logout?",
                                                    textAlign = "left"
                                                ),
                                                buttons = BlinkitPopupData.PopupButtonListHolder(
                                                    null,
                                                    "horizontal",
                                                    mutableListOf<BlinkitPopupData.PopupButton>(
                                                        BlinkitPopupData.PopupButton(
                                                            action = BlinkitGenericActionData(
                                                                "Logout",
                                                                "Logout"
                                                            ),
                                                            "Logout"
                                                        ),
                                                        BlinkitPopupData.PopupButton(
                                                            action = null,
                                                            text = "Cancel"
                                                        ),
                                                        BlinkitPopupData.PopupButton(
                                                            action = null,
                                                            text = null
                                                        )
                                                    )
                                                ),
                                                true,
                                                false,
                                            )
                                        )
                                    ),
                                    it
                                )
                            }
                        }
                        "About" -> {
                            startActivity(Intent(activity, AboutUsActivity::class.java))
                        }
                        "Rate us on the Play Store" ->
                            try {
                                startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("market://details?id=${context?.packageName}")
                                    )
                                )
                            } catch (e: ActivityNotFoundException) {
                                startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://play.google.com/store/apps/details?id=${context?.packageName}")
                                    )
                                )
                            }
                    }
                }
            }),
            TextTagItemViewRenderer(null),
        )
    }

    companion object {
        fun newInstance(bundle: Bundle?) =
            ProfileFragment().apply {
                arguments = bundle
            }
    }

    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FragmentProfileBinding
        get() = FragmentProfileBinding::inflate

    override fun setup() {
        super.setup()
        baseRvView.init()
        initViews()
        viewModel.universalListUpdateEvent.observe(viewLifecycleOwner) {
            it.updateAdapter(baseRvView.getAdapter())
        }

        viewModel.isUserLogoutSuccess.observe(viewLifecycleOwner) {
            when(it) {
                true -> {
                    (activity as? HomeActivity)?.refreshFeed()
                    initFetchData()
                }
            }
        }

        viewModel.loadingErrorOverlayDataType.observe(viewLifecycleOwner) {
            when (it.state) {
                LoadingErrorState.LOADING -> {
                    binding.mainContent.visibility = View.GONE
                    binding.nitroOverlay.apply {
                        visibility = View.VISIBLE
                        setItem(NitroOverlayData().apply {
                            overlayType = OverlayType.PROGRESS_VIEW
                            overlaySizeType = OverlaySizeType.FULL_SCREEN
                            progressBarSizeType = ProgressBarSizeType.DEFAULT
                        })
                    }
                }

                LoadingErrorState.ERROR -> {
                    binding.mainContent.visibility = View.GONE
                    binding.nitroOverlay.apply {
                        visibility = View.VISIBLE
                        setItem(NitroOverlayData().apply {
                            overlayType = OverlayType.NO_CONTENT_VIEW
                            overlaySizeType = OverlaySizeType.FULL_SCREEN
                            ncvType =
                                if (NetworkUtils.isNetworkAvailable(requireContext())) NoContentViewType.TYPE_SOMETHING_WRONG
                                else NoContentViewType.TYPE_NO_INTERNET
                            ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                viewModel.fetchMockData(getEmptyProfileJsonFromAssets())
                            }
                        })
                    }
                }

                LoadingErrorState.EMPTY -> {
                    binding.mainContent.visibility = View.GONE
                    binding.nitroOverlay.apply {
                        visibility = View.VISIBLE
                        setItem(NitroOverlayData().apply {
                            overlayType = OverlayType.NO_CONTENT_VIEW
                            overlaySizeType = OverlaySizeType.FULL_SCREEN
                            ncvType = NoContentViewType.TYPE_EMPTY_CONTENT
                            ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                viewModel.fetchMockData(getEmptyProfileJsonFromAssets())
                            }
                        })
                    }
                }

                LoadingErrorState.NONE -> {
                    binding.mainContent.visibility = View.VISIBLE
                    binding.nitroOverlay.apply {
                        visibility = View.GONE
                        setItem(NitroOverlayData().apply {
                            overlayType = OverlayType.NONE
                            overlaySizeType = OverlaySizeType.FULL_SCREEN
                        })
                    }
                }
            }
        }
    }

    private fun initViews() {
        initProfileHeader()
    }

    private fun initFetchData() {
        viewModel.fetchMockData(getEmptyProfileJsonFromAssets())
    }

    private fun initProfileHeader() {
        if (LoginSignUpUtils.isUserLoggedIn()) {
            PreferencesManager.get(
                Constants.SharedPrefsKeys.USER_NAME,
                null
            ).let {
                if (it.isNotBlank())
                    binding.header.title.text = it
            }
            PreferencesManager.get(Constants.SharedPrefsKeys.USER_PHONE, null).let {
                if (it.isNotBlank())
                    binding.header.subtitle.text = it
                else
                    binding.header.subtitle.text =
                        ResourceUtils.getString(R.string.profile_header_subtitle)
            }
            binding.header.logIn.visibility = View.GONE
        } else {
            binding.header.title.text = ResourceUtils.getString(R.string.profile_header_title)
            binding.header.subtitle.text = ResourceUtils.getString(R.string.profile_header_subtitle)
            binding.header.logIn.visibility = View.VISIBLE
            binding.header.logIn.setOnClickListener {
                openLoginActivity()
            }
        }
    }

    private fun getEmptyProfileJsonFromAssets(): String {
        if (LoginSignUpUtils.isUserLoggedIn()) return context?.let { ctx ->
            ctx.assets.open("mocks/profile/profile-blinkit.json").bufferedReader()
                .use { it.readText() }
        } ?: ""
        return context?.let { ctx ->
            ctx.assets.open("mocks/profile/profile-logout.json").bufferedReader()
                .use { it.readText() }
        } ?: ""
    }

    override fun getSpacingHelper(adapter: UniversalAdapter): SpacingHelper {
        return ProfileSpacingHelper(adapter)
    }

    private fun openLoginActivity() {
        (activity as HomeActivity).startActivityLogin(LoginEntrySource.OTHERS)
    }

    override fun handleClickActionEvent(
        actionData: ActionItemData?,
        nextActionListener: NextActionListener?
    ) {
        if (actionData?.actionType.equals("Logout")) {
            viewModel.fetchLogoutResponse()
        }
    }

    override fun <T> get(clazz: Class<T>): T? {
        if (clazz.isAssignableFrom(InteractionClickHandler::class.java))
            return this as? T?
        return null
    }

    override fun onPaymentInstrumentChange(instrument: PaymentInstrument) {}
    override fun getDefaultPaymentInformation(): DefaultPaymentInformation? = null
    override fun onTxnStart() {}
    override fun onTxnSuccess() {}
    override fun onTxnFailure() {}
    override fun handleTxnMessage(message: String?) {}
    override fun getBaseVM(): PaymentViewModel<ProfileRepository> =
        viewModel as PaymentViewModel<ProfileRepository>
    override fun getBottomSheetDataList(): List<CartImageTextData> = listOf()
}
