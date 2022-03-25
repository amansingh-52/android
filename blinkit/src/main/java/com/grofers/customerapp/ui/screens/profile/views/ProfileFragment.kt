package com.grofers.customerapp.ui.screens.profile.views

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.RecyclerView
import com.grofers.customerapp.databinding.FragmentProfileBinding
import com.grofers.customerapp.ui.screens.profile.ProfileRepository
import com.grofers.customerapp.ui.screens.profile.ProfileSpacingHelper
import com.grofers.customerapp.ui.screens.profile.ProfileViewModel
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionItemsBarVR
import com.grofers.customerapp.ui.screens.profile.snippets.profileFooter.ProfileFooterVR
import com.grofers.quickdelivery.base.SpacingHelper
import com.grofers.quickdelivery.base.ViewBindingFragment
import com.grofers.quickdelivery.quickDeliveryCrystalPage.view.viewrenderer.SnippetSeparatorVR
import com.mindorks.framework.mvvm.ViewModelProviderFactory
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter
import com.zomato.ui.atomiclib.utils.rv.helper.SpacingConfigDecoration
import com.zomato.ui.atomiclib.utils.rv.helper.SpanLayoutConfigGridLayoutManager
import com.zomato.ui.atomiclib.utils.rv.viewrenderer.ZTextVR
import com.zomato.ui.lib.utils.rv.viewrenderer.TextIconItemViewRenderer
import com.zomato.ui.lib.utils.rv.viewrenderer.TextTagItemViewRenderer


class ProfileFragment : ViewBindingFragment<FragmentProfileBinding>() {

    private var adapter: UniversalAdapter = UniversalAdapter(getVerticalRenderers())
    private val viewModel: ProfileViewModel by lazy {
        val supplier: Supplier<ProfileViewModel> =
            Supplier<ProfileViewModel> {
                ProfileViewModel(
                    ProfileRepository()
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
            TextIconItemViewRenderer(null),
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
        binding.rv.adapter = adapter
        binding.rv.layoutManager = SpanLayoutConfigGridLayoutManager(requireContext(),
            interaction = object : SpanLayoutConfigGridLayoutManager.DataProvider {
                override fun getItemAtPosition(position: Int): Any? {
                    return adapter.getItem(position)
                }
            }).apply { recycleChildrenOnDetach = true }

        binding.rv.itemAnimator = object : DefaultItemAnimator() {
            override fun canReuseUpdatedViewHolder(viewHolder: RecyclerView.ViewHolder): Boolean {
                return true
            }
        }
        binding.rv.addItemDecoration(
            SpacingConfigDecoration(
                getSpacingConfigProvider(adapter)
            )
        )

        viewModel.fetchPageDataFromApi()
        viewModel.fetchMockData(getEmptyProfileJsonFromAssets())
        viewModel.getProfileMockResponse().observe(viewLifecycleOwner) { responseData ->
            val transformedData = viewModel.transformListingData(responseData)
            adapter.clearItems()
            adapter.setItems(transformedData.itemList)
        }
        viewModel.getSideMenuData().observe(viewLifecycleOwner) {
            binding.header.title.text = it.headerData?.title?.text
            binding.header.subtitle.text = it.headerData?.subtitle?.text
        }
//        viewModel.getProfileResponse().observe(viewLifecycleOwner){
//            binding.header.title.text =
//            binding.header.subtitle.text =
//        }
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
}
