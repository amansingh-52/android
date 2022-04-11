package com.grofers.customerapp.ui.screens.profile.views

import android.content.Intent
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
import com.grofers.customerapp.ui.screens.aboutUs.AboutUsActivity
import com.grofers.customerapp.ui.screens.address.map.MapActivity
import com.grofers.customerapp.ui.screens.address.userAddresses.views.UserAddressesActivity
import com.grofers.customerapp.ui.screens.home.HomeActivity
import com.grofers.customerapp.ui.screens.profile.ProfileRepository
import com.grofers.customerapp.ui.screens.profile.ProfileSpacingHelper
import com.grofers.customerapp.ui.screens.profile.ProfileViewModel
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionBarItemData
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionItemsBarVH
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionItemsBarVR
import com.grofers.customerapp.ui.screens.profile.snippets.profileFooter.ProfileFooterVR
import com.grofers.customerapp.ui.screens.support.views.CustomerSupportActivity
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.BaseRecyclerViewInitializerImpl
import com.grofers.quickdelivery.base.BaseRvViewInitializer
import com.grofers.quickdelivery.base.SpacingHelper
import com.grofers.quickdelivery.base.ViewBindingFragment
import com.grofers.quickdelivery.base.action.blinkitaction.deserializer.BlinkitGenericActionData
import com.grofers.quickdelivery.base.action.popup.BlinkitDialogFragment
import com.grofers.quickdelivery.base.action.popup.BlinkitPopupData
import com.grofers.quickdelivery.base.action.popup.BottomShowcaseData
import com.grofers.quickdelivery.base.interaction.InteractionClickHandler
import com.grofers.quickdelivery.base.interaction.NextActionListener
import com.grofers.quickdelivery.quickDeliveryCrystalPage.base.Provider
import com.grofers.quickdelivery.quickDeliveryCrystalPage.view.viewrenderer.SnippetSeparatorVR
import com.grofers.quickdelivery.ui.screens.orderhistory.BlinkitOrderHistoryActivity
import com.mindorks.framework.mvvm.ViewModelProviderFactory
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter
import com.zomato.ui.atomiclib.utils.rv.viewrenderer.ZTextVR
import com.zomato.ui.lib.data.listing.TextListingData
import com.zomato.ui.lib.utils.rv.viewrenderer.TextIconItemViewRenderer
import com.zomato.ui.lib.utils.rv.viewrenderer.TextTagItemViewRenderer
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProfileFragment : ViewBindingFragment<FragmentProfileBinding>(), InteractionClickHandler,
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
                    apiFetcher = ProfileRepository()
                )
            }
        ViewModelProvider(
            this,
            ViewModelProviderFactory(ProfileViewModel::class.java, supplier)
        ).get(
            ProfileViewModel::class.java
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        QuickDeliveryLib.initializePaymentsClient(requireActivity())
    }

    override fun onDestroy() {
        super.onDestroy()
        QuickDeliveryLib.resetPaymentsClient()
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
                        "open_payments_settings" -> {
                            QuickDeliveryLib.getManagePaymentsIntent(requireActivity())?.let { intent ->
                                    startActivity(intent)
                                }
                        }
                        "open_support" -> {
                            startActivity(Intent(activity, CustomerSupportActivity::class.java))
                        }
                    }
                }
            }),
            ZTextVR(),
            ProfileFooterVR(),
            TextIconItemViewRenderer(object : TextIconItemViewRenderer.TextIconItemInteraction {
                override fun onItemClicked(data: TextListingData) {
                    when (data.title?.text) {
                        "address book" -> {
                            if (LoginSignUpUtils.isUserLoggedIn()) {
                                UserAddressesActivity.startActivity(activity)
                            } else {
                                openLoginActivity()
                            }
                        }
                        "order history" -> {
                            startActivity(Intent(activity, BlinkitOrderHistoryActivity::class.java))
                        }
                        "Log Out" -> {
                            this@ProfileFragment.childFragmentManager?.let {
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
                            // viewModel.fetchLogoutResponse()
                        }
                        "about" -> {
                            startActivity(Intent(activity, AboutUsActivity::class.java))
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
        initViews()
        baseRvView.init()
//        viewModel.getProfileResponse().observe(viewLifecycleOwner){
//            binding.header.title.text =
//            binding.header.subtitle.text =
//        }
    }

    private fun initViews() {
        initProfileHeader()
        viewModel.fetchMockData(getEmptyProfileJsonFromAssets())
        viewModel.getProfileMockResponse().observe(viewLifecycleOwner) { responseData ->
            val transformedData = viewModel.transformListingData(responseData)
            baseRvView.getAdapter().clearItems()
            baseRvView.getAdapter().setItems(transformedData.itemList)
        }
        viewModel.isUserLogoutSuccess.observe(viewLifecycleOwner) {
            if (it && LoginSignUpUtils.isUserLoggedIn()) {
                viewModel.logoutUser()
                (activity as? HomeActivity)?.refreshFeed()
            }
        }
        viewModel.getSideMenuData().observe(viewLifecycleOwner) {

        }
    }

    private fun initProfileHeader() {
        if (LoginSignUpUtils.isUserLoggedIn()) {
            PreferencesManager.get(
                Constants.SharedPrefsKeys.USER_NAME,
                null
            ).let {
                if (!it.isNullOrBlank())
                    binding.header.title.text = it
            }
            PreferencesManager.get(Constants.SharedPrefsKeys.USER_PHONE, null).let {
                if (!it.isNullOrBlank())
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
        (activity as HomeActivity).startActivityLogin()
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
}
