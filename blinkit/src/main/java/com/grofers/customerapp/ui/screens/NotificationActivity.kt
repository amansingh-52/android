package com.grofers.customerapp.ui.screens

import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import com.clevertap.android.sdk.CTInboxListener
import com.clevertap.android.sdk.CTInboxStyleConfig
import com.clevertap.android.sdk.CleverTapAPI
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseActivity
import com.grofers.customerapp.common.models.cart.DialogBoxData
import com.grofers.customerapp.databinding.ActivityNotificationBinding
import com.grofers.customerapp.utils.RemoteConfigUtils
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class NotificationActivity : BaseActivity<ActivityNotificationBinding>(), CTInboxListener {

    private var cleverTapDefaultInstance: CleverTapAPI? = null

    @Inject
    lateinit var remoteConfigUtils: RemoteConfigUtils


    override val bindingInflater: (LayoutInflater) -> ActivityNotificationBinding
        get() = ActivityNotificationBinding::inflate


    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }

    private fun initializeActionBar() {
        // Set up your ActionBar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowTitleEnabled(false)
            setDisplayShowHomeEnabled(true)
            setHomeButtonEnabled(true)
        }
        supportActionBar?.setHomeAsUpIndicator(R.drawable.arrow_back)
        binding.toolbarTitle.text = this.getString(R.string.my_inbox)
    }

    override fun inboxDidInitialize() {
        cleverTapDefaultInstance?.apply {
            if (inboxMessageCount > 0) {
                CTInboxStyleConfig().apply {
                    val context = this@NotificationActivity
//                    navBarTitleColor = context.getString(R.color.white)
//                    backButtonColor = context.getString( R.color.white)
                    navBarTitle = context.getString(R.string.my_inbox)
//                    navBarColor = context.getString(R.color.searchbar)
//                    inboxBackgroundColor = context.getString(R.color.white)
                    cleverTapDefaultInstance?.showAppInbox(this)
                }
                finish()
            }
        }
    }

    override fun inboxMessagesDidUpdate() {}

    override fun setup() {

        val noNotificationData: DialogBoxData = remoteConfigUtils.noNotificationData
        binding.image.setImageResource(R.drawable.no_notification)
        binding.tvHeading.text = noNotificationData.title
        binding.tvSubHeading.text = noNotificationData.subTitle
        binding.tvButton.visibility = View.GONE
        initializeActionBar()
        cleverTapDefaultInstance = CleverTapAPI.getDefaultInstance(this@NotificationActivity)
        cleverTapDefaultInstance?.apply {
            ctNotificationInboxListener = this@NotificationActivity
            //Initialize the inbox and wait for callbacks on overridden methods
            initializeInbox()
        }
    }

}
