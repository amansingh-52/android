package com.grofers.customerapp.ui.screens.address.userAddresses.views

import android.view.LayoutInflater
import com.grofers.customerapp.common.openFragment
import com.grofers.customerapp.databinding.ActivityUserAddressesBinding
import com.grofers.quickdelivery.base.ViewBindingActivity

class UserAddressesActivity : ViewBindingActivity<ActivityUserAddressesBinding>() {
    override val bindingInflater: (LayoutInflater) -> ActivityUserAddressesBinding
        get() = ActivityUserAddressesBinding::inflate

    override fun setup() {
        supportFragmentManager.openFragment(UserAddressesFragment.newInstance(), binding.fragmentContainer.id)
    }

}