package com.grofers.customerapp.uikit

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.R
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.action.ApiCallActionListener
import com.zomato.ui.lib.organisms.snippets.crystal.type6.HighlightConfigData
import payments.zomato.paymentkit.PaymentSdkCommunicator
import payments.zomato.paymentkit.common.AppConfigState
import payments.zomato.paymentkit.paymentszomato.utils.PaymentsFunctions

class PaymentSdkCommunicatorImpl: PaymentSdkCommunicator {

	override fun getAppVersion(): Int {
		return BuildConfig.VERSION_CODE_API
	}

	override fun getCloudProjectId(): Long {
		return ResourceUtils.getString(R.string.gcm_defaultSenderId).toLong()
	}

	override fun getPaymentSuccessfulAudioSoundResourceID(): Int? {
		return null
	}

	override fun getPaymentsClient(
		context: Context, serviceType: String, countryId: String
	): PaymentsFunctions? {
		return null
	}

	override fun getPersonalDetailsIntent(context: Context): Intent? {
		return null
	}

	override fun getPpiWalletInsufficientBalanceIntent(context: Context): Intent {
		return Intent()
	}

	override fun getPpiWalletRechargeIntent(context: Context): Intent {
		return Intent()
	}

	override fun getPpiWalletOnboardingIntent(context: Context): Intent {
		return Intent()
	}

	override fun onPpiWalletCancelAutoPaySuccess() {
	}

	override fun openLoginPage(activity: Activity) {}

	override fun resolveActionItemData(
		context: Context, actionItemData: ActionItemData, apiCallActionListener: ApiCallActionListener?
	) {}

	override fun getAppConfig(): AppConfigState {
		return AppConfigState(HighlightConfigData(shouldHide = true))
	}
}
