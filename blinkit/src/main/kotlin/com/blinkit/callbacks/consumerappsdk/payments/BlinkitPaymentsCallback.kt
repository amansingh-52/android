package com.blinkit.callbacks.consumerappsdk.payments

import com.blinkit.consumerapp.init.callbacks.payments.PaymentsCallback
import com.blinkit.quickdelivery.ui.base.payments.utils.PaymentServiceType

class BlinkitPaymentsCallback : PaymentsCallback {

	override fun getDefaultPaymentServiceType(): PaymentServiceType = PaymentServiceType.BLINKIT
}
