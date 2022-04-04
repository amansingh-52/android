package com.grofers.customerapp.ui.screens.searchAddress.view

import android.view.LayoutInflater
import com.grofers.customerapp.common.openBottomSheet
import com.grofers.customerapp.databinding.ActivitySearchAddressBinding
import com.grofers.quickdelivery.base.ViewBindingActivity

const val SEARCH_ADDRESS_TAG = "search_address"

class SearchAddressActivity : ViewBindingActivity<ActivitySearchAddressBinding>() {
    
    override val bindingInflater: (LayoutInflater) -> ActivitySearchAddressBinding
        get() = ActivitySearchAddressBinding::inflate

    override fun setup() {
        supportFragmentManager.openBottomSheet(SearchAddressBottomSheet(), SEARCH_ADDRESS_TAG)
    }
}