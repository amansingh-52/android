package com.grofers.customerapp.utils.appupdateutil

import android.view.Gravity
import android.view.View
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.BlinkitActionKey
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.BlinkitDeeplinkActionData
import com.blinkit.blinkitCommonsKit.ui.popup.BlinkitDialogFragment
import com.blinkit.blinkitCommonsKit.ui.popup.BlinkitPopupData
import com.blinkit.blinkitCommonsKit.ui.popup.BottomShowcaseData
import com.grofers.customerapp.R
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.ButtonType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.config.LayoutConfigData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.lib.utils.rv.data.ORIENTATION_HORIZONTAL
import java.lang.ref.WeakReference
import javax.inject.Inject

class NonPlayStoreInAppUpdate @Inject constructor(private val redirectionUrl: String) :
    AppUpdateInterface {

    private lateinit var activityContext: WeakReference<FragmentActivity>

    override fun init(lifecycle: Lifecycle, activity: FragmentActivity) {
        activityContext = WeakReference(activity)
    }

    override fun checkForUpdate(isForceUpdate: Boolean) {
        when {
            isForceUpdate -> {
                showForceUpdateDialog()
            }
            else -> {
                showUpdateDialog()
            }
        }
    }

    override fun handleActivityResult(resultCode: Int) {}

    private fun showForceUpdateDialog() {
        activityContext.get()?.supportFragmentManager?.let {
            InAppForceUpdateDialog.showDialog(
                BottomShowcaseData(
                    title = ZTextData.create(
                        ZTextViewType.SEMIBOLD_500,
                        text = ResourceUtils.getString(
                            R.string.blinkit_app_update_title,
                            ResourceUtils.getString(R.string.app_name)
                        ),
                    ),
                    subtitle = ZTextData.create(
                        ZTextViewType.REGULAR_300,
                        text = ""
                    ),
                    description = ZTextData.create(
                        ZTextViewType.REGULAR_300,
                        text = ResourceUtils.getString(R.string.blinkit_app_force_update_desc)
                    ),
                    image = null,
                    separator = null,
                    buttons = arrayListOf(ButtonData().apply {
                        text = ResourceUtils.getString(R.string.update)
                        clickAction =
                            ActionItemData(
                                actionData = BlinkitDeeplinkActionData(
                                    redirectionUrl
                                )
                            )
                    }),
                    buttonWeight = emptyList(),
                    buttonsGravity = Gravity.CENTER,
                    orientation = ORIENTATION_HORIZONTAL,
                    isBlocker = true,
                    closeIconVisibility = View.GONE
                ), it
            )
        }
    }

    private fun showUpdateDialog() {
        activityContext.get()?.supportFragmentManager?.let { it ->
            BlinkitDialogFragment.showFragment(
                BottomShowcaseData(
                    title = ZTextData.create(
                        ZTextViewType.SEMIBOLD_500,
                        text = "Update ${ResourceUtils.getString(R.string.app_name)} ?",
                    ),
                    subtitle = ZTextData.create(
                        ZTextViewType.REGULAR_300,
                        text = ""
                    ),
                    description = ZTextData.create(
                        ZTextViewType.REGULAR_300,
                        text = ResourceUtils.getString(R.string.blinkit_app_update_desc)
                    ),
                    image = null,
                    separator = null,
                    buttons = buttons.buttons?.onEach { buttonData ->
                        buttonData.apply {
                            type = buttonData.type?:ButtonType.TEXT
                            layoutConfig = LayoutConfigData(
                                paddingBottom = com.blinkit.blinkitCommonsKit.R.dimen.qd_padding_16
                            )
                        }
                    }?: emptyList(),
                    buttonWeight = emptyList(),
                    buttonsGravity = Gravity.CENTER,
                    orientation = ORIENTATION_HORIZONTAL,
                    isBlocker = false,
                    closeIconVisibility = View.GONE
                ), it
            )
        }
    }

    private val buttons = BlinkitPopupData.PopupButtonListHolder(
        null,
        ORIENTATION_HORIZONTAL,
        gravity = Gravity.CENTER,
        mutableListOf(
            ButtonData().apply {
                clickAction = null
                text = "No, Thanks"
            },
            ButtonData().apply {
                clickAction = ActionItemData(
                    actionType = BlinkitActionKey.DEEPLINK,
                    actionData = BlinkitDeeplinkActionData(
                        redirectionUrl
                    )
                )
                text = "Update"
            }
        )
    )
}