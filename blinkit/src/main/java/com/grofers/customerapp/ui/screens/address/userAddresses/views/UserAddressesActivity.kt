package com.grofers.customerapp.ui.screens.address.userAddresses.views

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import com.grofers.customerapp.R
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.openFragment
import com.grofers.customerapp.databinding.ActivityUserAddressesBinding
import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.ui.screens.address.map.MapActivity
import com.grofers.customerapp.ui.screens.address.userAddresses.UserAddressesViewModel
import com.grofers.customerapp.ui.screens.home.HomeActivity
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.base.ViewBindingActivity
import com.grofers.quickdelivery.common.QdStatusBarConfig
import com.mindorks.framework.mvvm.ViewModelProviderFactory
import com.zomato.commons.helpers.ResourceUtils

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
        supportFragmentManager.openFragment(UserAddressesFragment.newInstance(), binding.fragmentContainer.id)
    }

    override fun customStatusBar(): QdStatusBarConfig {
        return QdStatusBarConfig(
            QdStatusBarConfig.StatusBarColorType.LIGHT,
            ResourceUtils.getColor(R.color.GRC9)
        )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if(requestCode == MapActivity.REQUEST_CODE && resultCode == MapActivity.ADDRESS_CHANGED) {
            data?.let {
                intent.putExtras(it)
            }
            viewModel.fetchUserAddresses()
        }
    }

    override fun onBackPressed() {
        when (intent?.extras?.getSerializable(CommonLib.BundleConstants.MAP_ENTRY_SOURCE)) {
            MapEntrySource.EDIT_ADDRESS_WITH_REFRESH -> {
                setResult(MapActivity.ADDRESS_CHANGED, intent)
            }
        }
        super.onBackPressed()
    }

    companion object {
        const val REQUEST_CODE = 2200

        fun startActivity(activity: Activity?, requestCode: Int? = null) {
            activity?.let {
                if (LoginSignUpUtils.isUserLoggedIn()) {
                    val intent = getIntent(it)
                    it.startActivityForResult(intent, requestCode ?: REQUEST_CODE)
                } else {
                    (activity as? HomeActivity)?.startActivityLogin(LoginEntrySource.OTHERS)
                }
            }
        }

        private fun getIntent(context: Context): Intent {
            return Intent(context, UserAddressesActivity::class.java)
        }
    }
}