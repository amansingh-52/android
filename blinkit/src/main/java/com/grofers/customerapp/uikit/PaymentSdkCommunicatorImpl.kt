package com.grofers.customerapp.uikit

import android.content.Context
import android.content.Intent
import com.grofers.customerapp.BuildConfig
import com.zomato.ui.lib.organisms.snippets.crystal.type6.HighlightConfigData
import payments.zomato.paymentkit.PaymentSdkCommunicator
import payments.zomato.paymentkit.common.AppConfigState
import payments.zomato.paymentkit.paymentszomato.utils.PaymentsFunctions

class PaymentSdkCommunicatorImpl : PaymentSdkCommunicator {

    override fun getAppVersion(): Int {
        return BuildConfig.VERSION_CODE_API
    }

    override fun getPaymentsClient(
        context: Context,
        serviceType: String,
        countryId: String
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

    override fun isHmsDevice(): Boolean = false

    override fun getPpiWalletOnboardingIntent(context: Context): Intent {
        return Intent()
    }

    override fun onPpiWalletCancelAutoPaySuccess() {

    }

    override fun getAppConfig(): AppConfigState {
        return AppConfigState(HighlightConfigData(shouldHide = true))
    }
}
