package com.grofers.customerapp.base

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import com.grofers.customerapp.common.deeplink.BlinkitModelFetcher
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.action.blinkitaction.BlinkitDeeplinkActionData
import com.grofers.quickdelivery.common.deeplink.QDBaseModel
import com.grofers.quickdelivery.common.deeplink.QDBottomSheetModal
import com.grofers.quickdelivery.common.deeplink.QDPageModel

/**
 * Created by shubhamgupta on 11/04/22
 */

const val MODEL = "model"

class DeeplinkHelper {

    fun handleDeeplinkActionData(context: Context, deeplink: String) {
        val isDeeplinkHandled =
            QuickDeliveryLib.getQuickDeliveryCommunicator().handleDeeplink(context, deeplink)
        if (isDeeplinkHandled) {
            return
        }
        val model = BlinkitModelFetcher().getModel(deeplink) ?: return
        fireDeeplink(context, model)
    }

    fun handleDeeplinkActionData(context: Context, deeplinkActionData: BlinkitDeeplinkActionData) {
        deeplinkActionData.deeplink?.let {
            val isDeeplinkHandled =
                QuickDeliveryLib.getQuickDeliveryCommunicator().handleDeeplink(context, it)
            if (isDeeplinkHandled) {
                return
            }
            val model = BlinkitModelFetcher().getModel(it) ?: return
            fireDeeplink(context, model)
        }
    }

    private fun fireDeeplink(context: Context, model: QDBaseModel) {
        when(model) {
            is QDPageModel -> {
                val bundle = Bundle()
                bundle.putSerializable(MODEL, model)
                val intent = Intent(context, model.clazz)
                intent.putExtras(bundle)
                context.startActivity(intent)
            }
            is QDBottomSheetModal -> {
                (context as? FragmentActivity)?.let { fragmentActivity ->
                    model.bottomSheetDialogFragment.show(
                        fragmentActivity.supportFragmentManager,
                        model.bottomSheetDialogFragment.tag
                    )
                }
            }
        }
    }
}