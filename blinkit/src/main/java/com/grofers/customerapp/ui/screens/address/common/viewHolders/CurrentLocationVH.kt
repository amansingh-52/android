package com.grofers.customerapp.ui.screens.address.common.viewHolders

import android.view.View
import com.grofers.customerapp.databinding.ItemLocationTextIconBinding
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.common.models.LocationTextIconData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel
import com.zomato.ui.atomiclib.utils.setIconData
import com.zomato.ui.atomiclib.utils.setTextData
import com.zomato.ui.lib.R

/**
 * Created by Himanshu Yadav
 */
class CurrentLocationVH(
    private val itemBinding: ItemLocationTextIconBinding,
    private val interaction: LocationSearchAdapter.LocationInteraction?
) :
    ItemViewModel<LocationTextIconData?>() {

    private var currentData: LocationTextIconData? = null
    fun getData(): LocationTextIconData? = currentData

    override fun setItem(item_T: LocationTextIconData?) {
        currentData = item_T

        currentData?.let { itemData ->
            itemBinding.locationItem.setTextData(itemData.title)
            itemBinding.locationIcon.setIconData(itemData.icon)
            itemBinding.locationForward.setIconData(
                ZIconData.create(
                    icon = ResourceUtils.getString(R.string.icon_font_current_location_arrow),
                    colorRes = R.color.sushi_grey_600,
                    size = ResourceUtils.getDimension(R.dimen.dimen_14).toInt()
                )
            )
            itemBinding.locationSubtitle.visibility = View.GONE
            itemBinding.bottomSeparator.visibility = View.VISIBLE

            itemBinding.root.setOnClickListener {
                interaction?.onCurrentLocationSnippetClicked(LocationSearchAdapter.FLOW_LOCATION_PAGE)
            }
        }
    }
}