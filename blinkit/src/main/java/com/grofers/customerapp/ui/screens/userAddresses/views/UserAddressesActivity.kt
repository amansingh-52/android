package com.grofers.customerapp.ui.screens.userAddresses.views

import android.view.LayoutInflater
import com.grofers.customerapp.base.ViewBindingActivity
import com.grofers.customerapp.databinding.ActivityUserAddressesBinding

class UserAddressesActivity : ViewBindingActivity<ActivityUserAddressesBinding>() {
    override val bindingInflater: (LayoutInflater) -> ActivityUserAddressesBinding
        get() = ActivityUserAddressesBinding::inflate

    override fun setup() {

    }

}