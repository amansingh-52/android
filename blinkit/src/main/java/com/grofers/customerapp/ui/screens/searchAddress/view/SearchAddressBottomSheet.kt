package com.grofers.customerapp.ui.screens.searchAddress.view

import android.view.LayoutInflater
import android.view.ViewGroup
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseBottomSheetFragment
import com.grofers.customerapp.databinding.BottomSheetSearchAddressBinding
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.setTextData
import com.zomato.ui.lib.R as ZR

class SearchAddressBottomSheet : BaseBottomSheetFragment<BottomSheetSearchAddressBinding>() {
    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> BottomSheetSearchAddressBinding
        get() = BottomSheetSearchAddressBinding::inflate

    override fun afterViewCreated() {
        setUpTitle()
    }

    private fun setUpTitle() {
        binding.searchAddressTitle.setTextData(
            ZTextData.create(
                textData = TextData(
                    text = ResourceUtils.getString(R.string.select_a_location),
                    font = TextSizeData(
                        weight = FontName.SEMI_BOLD,
                        size = VariationType.VARIATION_600
                    )
                ),
                textColorRes = ZR.color.sushi_black,
                textViewType = ZTextViewType.SEMIBOLD_600
            )
        )
    }
}