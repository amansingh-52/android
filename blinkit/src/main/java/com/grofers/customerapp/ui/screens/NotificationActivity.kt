// Not in current use - notification tab is removed from account section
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
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlayType
import com.grofers.customerapp.ui.nitroerroroverlay.models.NitroOverlayData
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.models.NoContentViewData
import com.grofers.customerapp.ui.screens.aboutUs.AboutUsActivity
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.common.ToolbarCallback
import com.grofers.quickdelivery.common.deeplink.QDPageModel
import com.grofers.quickdelivery.common.setCallback
import com.grofers.quickdelivery.common.setToolbarTitle
import com.grofers.quickdelivery.ui.screens.orderhistory.BlinkitOrderHistoryActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class NotificationActivity : BaseActivity<ActivityNotificationBinding>(), CTInboxListener {

    private var cleverTapDefaultInstance: CleverTapAPI? = null

    @Inject
    lateinit var remoteConfigUtils: RemoteConfigUtils


    override val bindingInflater: (LayoutInflater) -> ActivityNotificationBinding
        get() = ActivityNotificationBinding::inflate

    private fun initializeActionBar() {
        binding.includeToolbarSearch.apply {
            setToolbarTitle(getString(R.string.my_inbox))
            setCallback(toolbarCallback)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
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
        binding.nitroOverlay.apply {
            visibility = View.VISIBLE
            setItem(NitroOverlayData().apply {
                overlayType = OverlayType.NO_CONTENT_VIEW
                overlaySizeType = OverlaySizeType.FULL_SCREEN
                ncvData = NoContentViewData(
                    NoContentViewType.TYPE_CUSTOM,
                    imageDrawableId = R.drawable.no_notification,
                    titleText = noNotificationData.title,
                    subtitleText = noNotificationData.subTitle
                )
            })
        }
        initializeActionBar()
        cleverTapDefaultInstance = CleverTapAPI.getDefaultInstance(this@NotificationActivity)
        cleverTapDefaultInstance?.apply {
            ctNotificationInboxListener = this@NotificationActivity
            //Initialize the inbox and wait for callbacks on overridden methods
            initializeInbox()
        }
    }
    private val toolbarCallback = object : ToolbarCallback {
        override fun onLeftIconClick() {
            onBackPressed()
        }

        override fun onRightIconClick() {
        }
    }

    companion object {
        fun getModel() = object : QDPageModel {
            override val clazz: Class<*>
                get() = NotificationActivity::class.java
        }
    }
}
