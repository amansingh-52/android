package com.grofers.customerapp.ui.screens.userAddresses.viewHolders

import android.view.View
import com.grofers.customerapp.databinding.ItemLocationHeaderBinding
import com.grofers.customerapp.ui.screens.userAddresses.models.LocationTextIconData
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel
import com.zomato.ui.atomiclib.utils.setTextData
/**
 * Created by Himanshu Yadav
 */
class LocationSectionHeaderVH(private val itemBinding: ItemLocationHeaderBinding) :
    ItemViewModel<LocationTextIconData?>() {

    private var currentData: LocationTextIconData? = null

    fun getData(): LocationTextIconData? = currentData

    override fun setItem(item_T: LocationTextIconData?) {
        currentData = item_T

        currentData?.let { headerData ->
            itemBinding.locationItem.setTextData(
                ZTextData.create(
                    textData = TextData(
                        text = headerData.title,
                        font = TextSizeData(
                            weight = FontName.SEMI_BOLD,
                            size = VariationType.VARIATION_700
                        )
                    ),
                    textColorRes = com.zomato.ui.lib.R.color.sushi_black,
                    textViewType = ZTextViewType.SEMIBOLD_700
                )
            )

            itemBinding.locationItemSeparator.visibility = View.GONE
        }
    }
}