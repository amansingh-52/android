package com.grofers.customerapp.ui.screens.profile.views

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import com.grofers.customerapp.common.preferences.Constants
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.databinding.FragmentProfileBinding
import com.grofers.customerapp.ui.screens.address.map.MapActivity
import com.grofers.customerapp.ui.screens.profile.ProfileRepository
import com.grofers.customerapp.ui.screens.profile.ProfileSpacingHelper
import com.grofers.customerapp.ui.screens.profile.ProfileViewModel
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionItemsBarVR
import com.grofers.customerapp.ui.screens.profile.snippets.profileFooter.ProfileFooterVR
import com.grofers.customerapp.ui.screens.address.searchAddress.view.SearchAddressActivity
import com.grofers.customerapp.ui.screens.address.userAddresses.views.UserAddressesActivity
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.base.BaseRecyclerViewInitializerImpl
import com.grofers.quickdelivery.base.BaseRvViewInitializer
import com.grofers.quickdelivery.base.SpacingHelper
import com.grofers.quickdelivery.base.ViewBindingFragment
import com.grofers.quickdelivery.quickDeliveryCrystalPage.view.viewrenderer.SnippetSeparatorVR
import com.mindorks.framework.mvvm.ViewModelProviderFactory
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter
import com.zomato.ui.atomiclib.utils.rv.viewrenderer.ZTextVR
import com.zomato.ui.lib.data.listing.TextListingData
import com.zomato.ui.lib.utils.rv.viewrenderer.TextIconItemViewRenderer
import com.zomato.ui.lib.utils.rv.viewrenderer.TextTagItemViewRenderer
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProfileFragment : ViewBindingFragment<FragmentProfileBinding>() {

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
                )
            }
        ViewModelProvider(
            this,
            ViewModelProviderFactory(ProfileViewModel::class.java, supplier)
        ).get(
            ProfileViewModel::class.java
        )
    }

    private fun getVerticalRenderers(): MutableList<Any> {
        return arrayListOf(
            SnippetSeparatorVR(),
            ActionItemsBarVR(null),
            ZTextVR(),
            ProfileFooterVR(),
            TextIconItemViewRenderer(object : TextIconItemViewRenderer.TextIconItemInteraction {
                override fun onItemClicked(data: TextListingData) {
                    if(data.title?.text == "address book") {
                        startActivity(Intent(activity, UserAddressesActivity::class.java))
                    } else if(data.title?.text == "order history") {
                        startActivity(Intent(activity, SearchAddressActivity::class.java))
                    } else if (data.title?.text == "share the app") {
                        startActivity(Intent(activity, MapActivity::class.java))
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

//        viewModel.getProfileResponse().observe(viewLifecycleOwner){
//            binding.header.title.text =
//            binding.header.subtitle.text =
//        }
    }

    private fun initViews() {
        baseRvView.init()
        viewModel.fetchMockData(getEmptyProfileJsonFromAssets())
        viewModel.getProfileMockResponse().observe(viewLifecycleOwner) { responseData ->
            val transformedData = viewModel.transformListingData(responseData)
            baseRvView.getAdapter().clearItems()
            baseRvView.getAdapter().setItems(transformedData.itemList)
        }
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
            }
        } else {
            binding.header.logIn.visibility = View.VISIBLE
            binding.header.logIn.setOnClickListener {
                openLoginActivity()
            }
        }
        viewModel.getSideMenuData().observe(viewLifecycleOwner) {

        }
    }

    private fun getEmptyProfileJsonFromAssets(): String {
        return context?.let { ctx ->
            ctx.assets.open("mocks/profile/profile-blinkit.json").bufferedReader()
                .use { it.readText() }
        } ?: ""
    }

    override fun getSpacingHelper(adapter: UniversalAdapter): SpacingHelper {
        return ProfileSpacingHelper(adapter)
    }

    fun openLoginActivity() {

    }
}
