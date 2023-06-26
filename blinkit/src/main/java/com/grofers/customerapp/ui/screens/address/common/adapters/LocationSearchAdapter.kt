package com.grofers.customerapp.ui.screens.address.common.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.blinkit.blinkitCommonsCode.common.address.common.ViewHolderType
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.databinding.QdLayoutCrystalSnippetV2Type1Binding
import com.blinkit.blinkitCommonsKit.models.CheckboxState
import com.grofers.customerapp.R
import com.grofers.customerapp.databinding.ItemAddressLoaderBinding
import com.grofers.customerapp.databinding.ItemLocationErrorBinding
import com.grofers.customerapp.databinding.ItemLocationHeaderBinding
import com.grofers.customerapp.databinding.ItemLocationItemBinding
import com.grofers.customerapp.databinding.ItemLocationTextIconBinding
import com.grofers.customerapp.databinding.ItemSeeMoreBinding
import com.grofers.customerapp.ui.screens.address.common.viewHolders.AddAddressVH
import com.grofers.customerapp.ui.screens.address.common.viewHolders.CurrentLocationVH
import com.grofers.customerapp.ui.screens.address.common.viewHolders.ErrorItemVH
import com.grofers.customerapp.ui.screens.address.common.viewHolders.ImportAddressBannerVH
import com.grofers.customerapp.ui.screens.address.common.viewHolders.LoaderVH
import com.grofers.customerapp.ui.screens.address.common.viewHolders.LocationDetailVH
import com.grofers.customerapp.ui.screens.address.common.viewHolders.LocationSectionHeaderVH
import com.grofers.customerapp.ui.screens.address.common.viewHolders.LocationSuggestionsVH
import com.grofers.customerapp.ui.screens.address.common.viewHolders.RecentLocationVH
import com.grofers.customerapp.ui.screens.address.common.viewHolders.SeeMoreVH
import com.grofers.customerapp.ui.screens.address.locationPicker.models.GooglePlacesLocationObject
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.utils.rv.ItemViewHolder
import com.zomato.ui.atomiclib.utils.rv.ItemViewModelInterface
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewAdapter
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface

class LocationSearchAdapter(private val interactionListener: LocationInteraction?):
	RecyclerViewAdapter<RecyclerViewDataInterface>() {

	companion object {

		const val ACTION_TYPE_USE_CURRENT_LOCATION = "use_current_location"
		const val FLOW_SEARCH = "search"
		const val FLOW_LOCATION_PAGE = "location_page"
	}

	override fun getViewHolderByType(
		parent: ViewGroup, viewType: Int
	): ItemViewHolder<*, out ItemViewModelInterface<*>> {
		parent.let { viewGroup ->
			return when (viewType) {
				ViewHolderType.NO_RESULT_MSG -> getErrorTextVH(viewGroup)
				ViewHolderType.CURRENT_LOCATION -> getCurrentLocationVH(viewGroup)
				ViewHolderType.ADD_ADDRESS -> getAddAddressFieldVH(viewGroup)
				ViewHolderType.SECTION_HEADER -> getSectionHeaderVH(viewGroup)
				ViewHolderType.SAVED_LOCATION_ITEM -> getLocationItemVH(viewGroup)
				ViewHolderType.SEE_MORE -> getSeeMoreItemVH(viewGroup)
				ViewHolderType.RECENT_LOCATION_ITEM -> getRecentLocationItemVH(viewGroup)
				ViewHolderType.SUGGESTION_ITEM -> getSuggestionItemVH(viewGroup)
				ViewHolderType.IMPORT_ADDRESS_BANNER -> getImportBannerItemVH(viewGroup)
				ViewHolderType.LOADER -> getLoaderVH(viewGroup)
				else -> ItemViewHolder<Any, ItemViewModelInterface<Any>>(
					View(viewGroup.context), null
				)
			}
		}
	}

	private fun getImportBannerItemVH(parent: ViewGroup): ItemViewHolder<*, ItemViewModelInterface<*>> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.qd_layout_crystal_snippet_v2_type_1, parent, false)
		val binding = QdLayoutCrystalSnippetV2Type1Binding.bind(view)
		return ItemViewHolder(binding.root, ImportAddressBannerVH(binding, interactionListener))
	}

	private fun getErrorTextVH(parent: ViewGroup): ItemViewHolder<*, out ItemViewModelInterface<*>> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.item_location_error, parent, false)
		view.setPadding(getSidePadding(), 0, getSidePadding(), getBitSmallPadding())
		val binding = ItemLocationErrorBinding.bind(view)
		return ItemViewHolder(binding.root, ErrorItemVH(binding))
	}

	private fun getLoaderVH(parent: ViewGroup): ItemViewHolder<*, out ItemViewModelInterface<*>> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.item_address_loader, parent, false)
		val binding = ItemAddressLoaderBinding.bind(view)
		return ItemViewHolder(binding.root, LoaderVH(binding))
	}

	private fun getCurrentLocationVH(parent: ViewGroup): ItemViewHolder<*, *> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.item_location_text_icon, parent, false)
		val binding = ItemLocationTextIconBinding.bind(view)
		return ItemViewHolder(binding.root, CurrentLocationVH(binding, interactionListener))
	}

	private fun getAddAddressFieldVH(parent: ViewGroup): ItemViewHolder<*, *> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.item_location_text_icon, parent, false)
		val binding = ItemLocationTextIconBinding.bind(view)
		return ItemViewHolder(binding.root, AddAddressVH(binding, interactionListener))
	}

	private fun getSectionHeaderVH(parent: ViewGroup): ItemViewHolder<*, *> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.item_location_header, parent, false)
		val binding = ItemLocationHeaderBinding.bind(view)
		return ItemViewHolder(binding.root, LocationSectionHeaderVH(binding))
	}

	private fun getLocationItemVH(parent: ViewGroup): ItemViewHolder<*, *> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.item_location_item, parent, false)
		val binding = ItemLocationItemBinding.bind(view)
		return ItemViewHolder(binding.root, LocationDetailVH(binding, interactionListener))
	}

	private fun getRecentLocationItemVH(parent: ViewGroup): ItemViewHolder<*, *> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.item_location_item, parent, false)
		val binding = ItemLocationItemBinding.bind(view)
		return ItemViewHolder(binding.root, RecentLocationVH(binding, interactionListener))
	}

	private fun getSuggestionItemVH(parent: ViewGroup): ItemViewHolder<*, *> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.item_location_item, parent, false)
		val binding = ItemLocationItemBinding.bind(view)
		return ItemViewHolder(binding.root, LocationSuggestionsVH(binding, interactionListener))
	}

	private fun getSeeMoreItemVH(parent: ViewGroup): ItemViewHolder<*, *> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.item_see_more, parent, false)
		val binding = ItemSeeMoreBinding.bind(view)
		return ItemViewHolder(binding.root, SeeMoreVH(binding, interactionListener))
	}

	private fun getSidePadding(): Int = ResourceUtils.getDimensionPixelOffset(R.dimen.nitro_side_padding)

	private fun getBitSmallPadding(): Int = ResourceUtils.getDimensionPixelOffset(R.dimen.padding_4)

	interface LocationInteraction {

		fun onAddressClick(data: Address) {}
		fun onAddAddressClick() {}
		fun onDetectCurrentLocationClick(flow: String) {}
		fun onEditLocationClicked(data: Address) {}
		fun onDeleteLocationClicked(data: Address) {}
		fun onShareAddressClicked(data: Address) {}
		fun onSeeMoreButtonClicked() {}
		fun onSuggestedItemClicked(googlePLaceModal: GooglePlacesLocationObject) {}

		fun onImportAddressClicked() {}

		fun onImportCheckboxClicked(newState: CheckboxState, currentData: Address?) {}
	}
}
