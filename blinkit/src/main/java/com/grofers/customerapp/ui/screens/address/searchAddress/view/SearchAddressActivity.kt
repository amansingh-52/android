package com.grofers.customerapp.ui.screens.address.searchAddress.view

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.common.openBottomSheet
import com.grofers.customerapp.common.preferences.Constants
import com.grofers.customerapp.databinding.ActivitySearchAddressBinding
import com.grofers.customerapp.ui.screens.address.searchAddress.SearchActivityStarterConfig
import com.grofers.quickdelivery.common.QdStatusBarConfig
import com.zomato.commons.helpers.ResourceUtils

const val SEARCH_ADDRESS_TAG = "search_address"

enum class SearchAddressScreenSource {
    QUICK_GROCERY,
    BASE_APP
}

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
        supportFragmentManager.openBottomSheet(SearchAddressBottomSheet.newInstance(intent.extras), SEARCH_ADDRESS_TAG)
    }

    companion object {
        const val QUICK_DELIVERY_REQUEST_CODE = 666

        fun startActivity(activity: Activity, starterConfig: SearchActivityStarterConfig, requestCode: Int? = null) {
            val intent = getIntent(activity, starterConfig)
            requestCode?.let {
                activity.startActivityForResult(intent, it)
            } ?: run {
                activity.startActivity(intent)
            }
        }

        private fun getIntent(context: Context, starterConfig: SearchActivityStarterConfig): Intent {
            val intent = Intent(context, SearchAddressActivity::class.java)
            intent.putExtras(Bundle().apply {
                putSerializable(Constants.Common.SEARCH_ADDRESS_CONFIG, starterConfig)
            })
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            return intent
        }
    }
}