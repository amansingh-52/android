package com.grofers.customerapp.ui.screens.address.searchAddress.view

import android.view.LayoutInflater
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.common.openBottomSheet
import com.grofers.customerapp.databinding.ActivitySearchAddressBinding
import com.grofers.quickdelivery.base.ViewBindingActivity
import com.grofers.quickdelivery.common.QdStatusBarConfig
import com.zomato.commons.helpers.ResourceUtils

const val SEARCH_ADDRESS_TAG = "search_address"

class SearchAddressActivity : BaseLocationActivity<ActivitySearchAddressBinding>() {

    override fun customStatusBar(): QdStatusBarConfig {
        return QdStatusBarConfig(
            QdStatusBarConfig.StatusBarColorType.LIGHT,
            ResourceUtils.getColor(R.color.GRO3)
        )
    }

    override val bindingInflater: (LayoutInflater) -> ActivitySearchAddressBinding
        get() = ActivitySearchAddressBinding::inflate

    override fun setup() {
        supportFragmentManager.openBottomSheet(SearchAddressBottomSheet(), SEARCH_ADDRESS_TAG)
    }
}