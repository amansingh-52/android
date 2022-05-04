package com.grofers.customerapp.ui.screens.wallet.views

import android.os.Bundle
import android.view.LayoutInflater
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseActivity
import com.grofers.customerapp.databinding.ActivityWalletBinding
import com.grofers.customerapp.ui.screens.NotificationActivity
import com.grofers.quickdelivery.common.deeplink.QDPageModel

class WalletActivity : BaseActivity<ActivityWalletBinding>() {

    override val bindingInflater: (LayoutInflater) -> ActivityWalletBinding
        get() = ActivityWalletBinding::inflate

    companion object {
        const val ID_WALLET = 100
        private const val TAG_WALLET = "wallet"

        fun getModel() = object : QDPageModel {
            override val clazz: Class<*>
                get() = WalletActivity::class.java
        }
    }

    override fun setup() {
        loadFragment(null, ID_WALLET, TAG_WALLET)
    }

    override fun loadFragment(bundle: Bundle?, fragmentId: Int, tag: String?) {
        super.loadFragment(bundle, fragmentId, tag)
        val fragment = WalletFragment()
        fragment.arguments = bundle
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, fragment, tag).commit()
    }
}