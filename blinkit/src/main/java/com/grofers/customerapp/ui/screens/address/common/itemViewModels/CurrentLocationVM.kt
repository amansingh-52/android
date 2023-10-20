package com.grofers.customerapp.ui.screens.address.common.itemViewModels

import android.view.View
import com.grofers.customerapp.databinding.ItemLocationTextIconBinding
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.common.models.LocationTextIconData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel
import com.zomato.ui.atomiclib.utils.setIconData
import com.zomato.ui.atomiclib.utils.setPaddingDimens
import com.zomato.ui.atomiclib.utils.setRoundedShape
import com.zomato.ui.atomiclib.utils.setTextData
import com.zomato.ui.lib.R

/**
 * Created by Himanshu Yadav
 */
class CurrentLocationVM(
	private val itemBinding: ItemLocationTextIconBinding,
	private val interaction: LocationSearchAdapter.LocationInteraction?
): ItemViewModel<LocationTextIconData?>() {

	private var currentData: LocationTextIconData? = null
	fun getData(): LocationTextIconData? = currentData

	override fun setItem(item_T: LocationTextIconData?) {
		currentData = item_T

		currentData?.let { itemData ->
			itemBinding.locationItem.setTextData(itemData.title)
			itemBinding.leftIcon.setIconData(itemData.leftIcon)
			itemBinding.rightIcon.setIconData(
				ZIconData.create(
					icon = ResourceUtils.getString(R.string.icon_font_chevron_right_large),
					colorRes = R.color.sushi_grey_600,
					size = ResourceUtils.getDimension(R.dimen.dimen_14).toInt()
				)
			)
			itemBinding.root.setRoundedShape(
				ResourceUtils.getColor(R.color.sushi_white),
				ResourceUtils.getDimension(R.dimen.dimen_12),
				ResourceUtils.getDimension(R.dimen.dimen_12)
			)
			itemBinding.root.setPaddingDimens(
				R.dimen.sushi_spacing_base,
				R.dimen.sushi_spacing_base,
				R.dimen.sushi_spacing_base,
				R.dimen.sushi_spacing_base
			)
			itemBinding.locationSubtitle.visibility = View.GONE

			itemBinding.root.setOnClickListener {
				interaction?.onDetectCurrentLocationClick(LocationSearchAdapter.FLOW_LOCATION_PAGE)
			}
		}
	}
}
