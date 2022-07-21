package com.grofers.customerapp.ui.screens.address.userAddresses.views

import android.content.Intent
import android.view.LayoutInflater
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import com.blinkit.blinkitCommonsKit.utils.extensions.openFragment
import com.grofers.customerapp.databinding.ActivityUserAddressesBinding
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.ui.screens.address.map.MapActivity
import com.grofers.customerapp.ui.screens.address.userAddresses.UserAddressesViewModel
import com.grofers.quickdelivery.base.ViewBindingActivity
import com.blinkit.blinkitCommonsKit.base.viewmodel.factory.ViewModelProviderFactory
import com.blinkit.blinkitCommonsKit.models.base.QDPageCustomModel
import java.io.Serializable

class UserAddressesActivity : ViewBindingActivity<ActivityUserAddressesBinding>() {

    private val viewModel: UserAddressesViewModel by lazy {
        val supplier: Supplier<UserAddressesViewModel> = Supplier<UserAddressesViewModel> {
            UserAddressesViewModel(LocationRepo())
        }
        ViewModelProvider(
            this,
            ViewModelProviderFactory(UserAddressesViewModel::class.java, supplier)
        ).get(UserAddressesViewModel::class.java)
    }

    override val bindingInflater: (LayoutInflater) -> ActivityUserAddressesBinding
        get() = ActivityUserAddressesBinding::inflate

    override fun setup() {
        supportFragmentManager.openFragment(
            UserAddressesFragment.newInstance(),
            binding.fragmentContainer.id
        )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == MapActivity.REQUEST_CODE && resultCode == MapActivity.ADDRESS_CHANGED) {
            viewModel.fetchUserAddresses()
        }
    }

    companion object {
        private const val REQUEST_CODE = 2200

        fun getModel(): UserAddressModel {
            return UserAddressModel(
                requestCode = REQUEST_CODE
            )
        }
    }
}

data class UserAddressModel(
    override var requestCode: Int? = null
) : Serializable, QDPageCustomModel() {
    override val clazz: Class<*>
        get() = UserAddressesActivity::class.java
}