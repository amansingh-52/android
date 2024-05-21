package com.grofers.customerapp.ui.screens.address.common.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.blinkit.blinkitCommonsKit.base.constants.AddressViewHolderType
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants
import com.blinkit.blinkitCommonsKit.databinding.QdLayoutCrystalSnippetV2Type1Binding
import com.grofers.customerapp.R
import com.grofers.customerapp.databinding.ItemAddressLoaderBinding
import com.grofers.customerapp.databinding.ItemLocationErrorBinding
import com.grofers.customerapp.databinding.ItemLocationHeaderBinding
import com.grofers.customerapp.databinding.ItemLocationItemBinding
import com.grofers.customerapp.databinding.ItemLocationTextIconBinding
import com.grofers.customerapp.ui.screens.address.common.itemViewModels.AddAddressVM
import com.grofers.customerapp.ui.screens.address.common.itemViewModels.CurrentLocationVM
import com.grofers.customerapp.ui.screens.address.common.itemViewModels.ErrorItemVM
import com.grofers.customerapp.ui.screens.address.common.itemViewModels.ImportAddressBannerVM
import com.grofers.customerapp.ui.screens.address.common.itemViewModels.LoaderVM
import com.grofers.customerapp.ui.screens.address.common.itemViewModels.LocationDetailVM
import com.grofers.customerapp.ui.screens.address.common.itemViewModels.LocationSectionHeaderVM
import com.grofers.customerapp.ui.screens.address.common.itemViewModels.LocationSuggestionsVM
import com.grofers.customerapp.ui.screens.address.common.itemViewModels.RecentLocationVM
import com.grofers.customerapp.ui.screens.address.common.models.GooglePlacesLocationObject
import com.grofers.customerapp.ui.screens.address.common.viewholders.LocationDetailVH
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.utils.rv.ItemViewHolder
import com.zomato.ui.atomiclib.utils.rv.ItemViewModelInterface
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewAdapter
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface

class LocationSearchAdapter(private val interactionListener: LocationInteraction?):
	RecyclerViewAdapter<RecyclerViewDataInterface>() {

	companion object {

		const val FLOW_LOCATION_PAGE = "location_page"
	}

	override fun getViewHolderByType(
		parent: ViewGroup, viewType: Int
	): ItemViewHolder<*, out ItemViewModelInterface<*>> {
		parent.let { viewGroup ->
			return when (viewType) {
				AddressViewHolderType.NO_RESULT_MSG -> getErrorTextVH(viewGroup)
				AddressViewHolderType.CURRENT_LOCATION -> getCurrentLocationVH(viewGroup)
				AddressViewHolderType.ADD_ADDRESS -> getAddAddressFieldVH(viewGroup)
				AddressViewHolderType.SECTION_HEADER -> getSectionHeaderVH(viewGroup)
				AddressViewHolderType.SAVED_LOCATION_ITEM -> getLocationItemVH(viewGroup)
				AddressViewHolderType.SAVED_ADDRESS_ITEM_IN_SEARCH -> getLocationItemVH(viewGroup)
				AddressViewHolderType.RECENT_LOCATION_ITEM -> getRecentLocationItemVH(viewGroup)
				AddressViewHolderType.SUGGESTION_ITEM -> getSuggestionItemVH(viewGroup)
				AddressViewHolderType.IMPORT_ADDRESS_BANNER -> getImportBannerItemVH(viewGroup)
				AddressViewHolderType.LOADER -> getLoaderVH(viewGroup)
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
		return ItemViewHolder(binding.root, ImportAddressBannerVM(binding, interactionListener))
	}

	private fun getErrorTextVH(parent: ViewGroup): ItemViewHolder<*, out ItemViewModelInterface<*>> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.item_location_error, parent, false)
		view.setPadding(getSidePadding(), 0, getSidePadding(), getBitSmallPadding())
		val binding = ItemLocationErrorBinding.bind(view)
		return ItemViewHolder(binding.root, ErrorItemVM(binding))
	}

	private fun getLoaderVH(parent: ViewGroup): ItemViewHolder<*, out ItemViewModelInterface<*>> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.item_address_loader, parent, false)
		val binding = ItemAddressLoaderBinding.bind(view)
		return ItemViewHolder(binding.root, LoaderVM(binding))
	}

	private fun getCurrentLocationVH(parent: ViewGroup): ItemViewHolder<*, *> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.item_location_text_icon, parent, false)
		val binding = ItemLocationTextIconBinding.bind(view)
		return ItemViewHolder(binding.root, CurrentLocationVM(binding, interactionListener))
	}

	private fun getAddAddressFieldVH(parent: ViewGroup): ItemViewHolder<*, *> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.item_location_text_icon, parent, false)
		val binding = ItemLocationTextIconBinding.bind(view)
		return ItemViewHolder(binding.root, AddAddressVM(binding, interactionListener))
	}

	private fun getSectionHeaderVH(parent: ViewGroup): ItemViewHolder<*, *> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.item_location_header, parent, false)
		val binding = ItemLocationHeaderBinding.bind(view)
		return ItemViewHolder(binding.root, LocationSectionHeaderVM(binding))
	}

	private fun getLocationItemVH(parent: ViewGroup): ItemViewHolder<*, *> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.item_location_item, parent, false)
		val binding = ItemLocationItemBinding.bind(view)
		return LocationDetailVH(binding.root, LocationDetailVM(binding, interactionListener))
	}

	private fun getRecentLocationItemVH(parent: ViewGroup): ItemViewHolder<*, *> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.item_location_item, parent, false)
		val binding = ItemLocationItemBinding.bind(view)
		return ItemViewHolder(binding.root, RecentLocationVM(binding, interactionListener))
	}

	private fun getSuggestionItemVH(parent: ViewGroup): ItemViewHolder<*, *> {
		val layoutInflater = LayoutInflater.from(parent.context)
		val view = layoutInflater.inflate(R.layout.item_location_item, parent, false)
		val binding = ItemLocationItemBinding.bind(view)
		return ItemViewHolder(binding.root, LocationSuggestionsVM(binding, interactionListener))
	}

	private fun getSidePadding(): Int = ResourceUtils.getDimensionPixelOffset(R.dimen.nitro_side_padding)

	private fun getBitSmallPadding(): Int = ResourceUtils.getDimensionPixelOffset(R.dimen.padding_4)

	interface LocationInteraction {

		fun onAddressClick(data: Address?) {}
		fun onAddAddressClick() {}
		fun onDetectCurrentLocationClick(flow: String) {}
		fun onEditLocationClicked(data: Address) {}
		fun onDeleteLocationClicked(data: Address) {}
		fun onShareAddressClicked(data: Address) {}
		fun onSeeMoreButtonClicked() {}
		fun onSuggestedItemClicked(googlePlaceModel: GooglePlacesLocationObject?) {}

		fun onImportAddressClicked() {}

		fun onTooltipRightIconClicked() {
			PreferencesManager.putBoolean(Constants.SharedPrefsKeys.IS_ADDRESS_TOOLTIP_SHOWN, true)
		}
	}
}
