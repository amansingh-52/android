package com.grofers.customerapp.base

import android.app.Activity
import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.grofers.quickdelivery.base.action.blinkitaction.BlinkitDeeplinkActionData
import com.grofers.quickdelivery.base.action.popup.BlinkitDialogFragment
import com.grofers.quickdelivery.base.action.popup.BlinkitPopupData
import com.grofers.quickdelivery.base.action.popup.BottomShowcaseData
import com.grofers.quickdelivery.quickDeliveryCrystalPage.data.interaction.OpenDialerAction
import com.grofers.quickdelivery.quickDeliveryCrystalPage.util.placeCall
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.lib.data.action.DeeplinkActionData

object ActionManager {
    private const val BASE_APP_DOMAIN = "grofers://"

    const val HOME_ACTION = BASE_APP_DOMAIN + "home"

    fun performAction(context: Context?, blinkitGenericActionData: ActionItemData) {
        when (val actionData = blinkitGenericActionData.actionData) {
            is BlinkitDeeplinkActionData -> {
                actionData.deeplink?.let {
                    context?.let { context ->
                        DeeplinkHelper().handleDeeplinkActionData(
                            context, actionData
                        )
                    }
                }
            }
            is DeeplinkActionData -> {
                actionData.url?.let {
                    context?.let { context ->
                        DeeplinkHelper().handleDeeplinkActionData(
                            context, BlinkitDeeplinkActionData(actionData.url)
                        )
                    }
                }
            }
            is BlinkitPopupData -> {
                (context as? FragmentActivity)?.supportFragmentManager?.let {
                    it.fragments.find { it1 -> it1 is BlinkitDialogFragment }?.let { return }

                    BlinkitDialogFragment.showFragment(
                        BottomShowcaseData.getFromNetworkData(
                            actionData
                        ),
                        it
                    )
                }
            }

            is OpenDialerAction -> {
                actionData.number?.let { placeCall(context as? Activity, it) }
            }
            else -> {
            }
        }
    }
}