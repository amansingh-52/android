package com.grofers.customerapp.ui.screens.userAddresses.viewHolders

import android.view.View
import com.grofers.customerapp.databinding.ItemAddAddressBinding
import com.grofers.customerapp.ui.screens.userAddresses.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.userAddresses.models.LocationTextIconData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel
import com.zomato.ui.atomiclib.utils.setTextData
import com.zomato.ui.lib.R
/**
 * Created by Himanshu Yadav
 */
class AddAddressVH(
    private val itemBinding: ItemAddAddressBinding,
    private val interaction: LocationSearchAdapter.LocationInteraction?
) :
    ItemViewModel<LocationTextIconData?>() {

    private var currentData: LocationTextIconData? = null
    fun getData(): LocationTextIconData? = currentData

    override fun setItem(item_T: LocationTextIconData?) {
        currentData = item_T

        currentData?.let { itemData ->
            itemBinding.locationItem.setTextData(
                ZTextData.create(
                    textData = TextData(
                        text = itemData.title,
                        font = TextSizeData(
                            weight = FontName.REGULAR,
                            size = VariationType.VARIATION_400
                        )
                    ),
                    textColorRes = R.color.sushi_black,
                    textViewType = ZTextViewType.REGULAR_400,
                    iconStart = ResourceUtils.getString(R.string.icon_font_plus),
                    iconStartColorRes = R.color.sushi_avacado_700
                )
            )

            itemBinding.locationItemSeparator.visibility = View.VISIBLE

            itemBinding.locationItem.setOnClickListener {
                interaction?.onAddAddressClick()
            }
        }
    }
}