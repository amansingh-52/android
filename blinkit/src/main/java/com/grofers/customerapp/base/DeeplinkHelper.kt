package com.grofers.customerapp.base

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import com.blinkit.blinkitCommonsKit.models.base.QDBaseModel
import com.blinkit.blinkitCommonsKit.models.base.QDPageCustomModel
import com.blinkit.blinkitCommonsKit.models.base.QDPageModel
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.grofers.customerapp.common.deeplink.BlinkitModelFetcher
import com.grofers.customerapp.ui.screens.home.HomeActivity
import com.grofers.customerapp.ui.webviews.ChromeCustomTab
import com.grofers.customerapp.ui.webviews.QDCustomTabModel
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.QuickDeliveryLib
import com.blinkit.blinkitCommonsKit.models.base.QDBottomSheetModel
import com.grofers.quickdelivery.common.deeplink.NonSupportedDeeplinkHelper


/**
 * Created by shubhamgupta on 11/04/22
 */

const val DEEPLINK_MODEL = "model"

class DeeplinkHelper {

    fun handleDeeplinkActionData(
        context: Context,
        deeplink: String,
        extraParams: Map<String, Any>? = null
    ) {
        BlinkitModelFetcher.getCustomIntent(context, deeplink)?.let {
            val isSupportedDeeplink =
                NonSupportedDeeplinkHelper.checkForNonSupportedDeepLink(context, deeplink, extraParams)
            if (isSupportedDeeplink.not()) return
            fireDeeplink(context, customIntent = it)
        } ?: BlinkitModelFetcher.getModel(deeplink, extraParams)?.let {
            val isSupportedDeeplink =
                NonSupportedDeeplinkHelper.checkForNonSupportedDeepLink(context, deeplink, extraParams)
            if (isSupportedDeeplink.not()) return
            fireDeeplink(context, model = it)
        } ?: QuickDeliveryLib.getQuickDeliveryCommunicator().handleDeeplink(context, deeplink)
    }

    fun handleDeeplinkPostLogin(context: Context) {
        CommonUtils.getPageToOpenPostLogin()?.let {
            fireDeeplink(context, it)
        }
    }

    private fun fireDeeplink(
        context: Context,
        model: QDBaseModel? = null,
        customIntent: Intent? = null
    ) {
        if (customIntent != null) {
            context.startActivity(customIntent)
            return
        }

        if (ignoreDeeplink(context, model)) return

        when (model) {
            is QDCustomTabModel -> {
                model.url?.let {
                    ChromeCustomTab.openCustomTab(
                        it,
                        context,
                        remoteConfigUtils = model.remoteConfigUtils
                    )
                }
            }
            is QDPageCustomModel -> {
                val intent = Intent(context, model.clazz).apply {
                    putExtras(Bundle().apply {
                        putSerializable(DEEPLINK_MODEL, model)
                    })
                }

                model.requestCode?.let {
                    (context as? FragmentActivity)?.startActivityForResult(intent, it)
                } ?: run {
                    context.startActivity(intent)
                }
            }
            is QDPageModel -> {
                val bundle = Bundle()
                bundle.putSerializable(DEEPLINK_MODEL, model)
                val intent = Intent(context, model.clazz)
                intent.putExtras(bundle)
                context.startActivity(intent)
            }
            is QDBottomSheetModel -> {
                (context as? FragmentActivity)?.let { fragmentActivity ->
                    model.bottomSheetDialogFragment.show(
                        fragmentActivity.supportFragmentManager,
                        model.bottomSheetDialogFragment.tag
                    )
                }
            }
        }
    }

    fun openNativeDeeplink(
        context: Context,
        deeplink: String?,
        remoteConfigUtils: RemoteConfigUtils
    ) {
        if (deeplink.isNullOrEmpty() || Uri.parse(deeplink).host == null) {
            return
        }

        handleDeeplinkActionData(context, deeplink, mapOf(Pair("remote_config", remoteConfigUtils)))
    }

    private fun ignoreDeeplink(context: Context, model: QDBaseModel?): Boolean {

        val intent = (model as? QDPageModel)?.let { Intent(context, it.clazz) }

        return intent?.let {
            when (context) {
                is Activity -> {
                    context.intent.filterEquals(intent) || (
                            intent.component?.className
                                .equals(HomeActivity::class.java.name))
                }
                else -> false
            }
        } ?: false
    }
}