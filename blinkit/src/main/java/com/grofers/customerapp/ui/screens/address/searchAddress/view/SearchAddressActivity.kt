package com.grofers.customerapp.ui.screens.address.searchAddress.view

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.openBottomSheet
import com.grofers.customerapp.common.preferences.Constants
import com.grofers.customerapp.databinding.ActivitySearchAddressBinding
import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource
import com.grofers.customerapp.ui.screens.address.map.MapActivity
import com.grofers.customerapp.ui.screens.address.searchAddress.SearchActivityStarterConfig
import com.grofers.quickdelivery.common.QdStatusBarConfig
import com.zomato.commons.helpers.ResourceUtils

const val SEARCH_ADDRESS_TAG = "search_address"

enum class SearchAddressScreenSource {
    QUICK_GROCERY,
    BASE_APP_MAP,
}

class SearchAddressActivity : BaseLocationActivity<ActivitySearchAddressBinding>() {

    override fun customStatusBar(): QdStatusBarConfig {
        return QdStatusBarConfig(
            QdStatusBarConfig.StatusBarColorType.LIGHT,
            ResourceUtils.getColor(R.color.GRC9)
        )
    }

    override val bindingInflater: (LayoutInflater) -> ActivitySearchAddressBinding
        get() = ActivitySearchAddressBinding::inflate

    override fun setup() {
        supportFragmentManager.openBottomSheet(SearchAddressBottomSheet.newInstance(intent.extras), SEARCH_ADDRESS_TAG)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if(requestCode == MapActivity.REQUEST_CODE && resultCode == MapActivity.ADDRESS_CHANGED) {
            when (data?.extras?.getSerializable(CommonLib.BundleConstants.MAP_ENTRY_SOURCE)) {
                MapEntrySource.ADD_ADDRESS_WITH_REFRESH, MapEntrySource.EDIT_ADDRESS_WITH_REFRESH -> {
                    setResult(MapActivity.ADDRESS_CHANGED, data)
                }
            }
            finish()
        }
    }

    companion object {
        const val QUICK_DELIVERY_REQUEST_CODE = 666
        const val REQUEST_CODE = 1100

        fun startActivity(activity: Activity, starterConfig: SearchActivityStarterConfig, requestCode: Int? = null) {
            val intent = getIntent(activity, starterConfig)
            activity.startActivityForResult(intent, REQUEST_CODE)
        }

        private fun getIntent(context: Context, starterConfig: SearchActivityStarterConfig): Intent {
            val intent = Intent(context, SearchAddressActivity::class.java)
            intent.putExtras(Bundle().apply {
                putSerializable(Constants.Common.SEARCH_ADDRESS_CONFIG, starterConfig)
            })
            return intent
        }
    }

}