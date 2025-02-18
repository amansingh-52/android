package com.blinkit.callbacks.consumerappsdk.payments

import com.blinkit.consumerappsdk.init.callbacks.payments.PaymentsCallback
import com.grofers.quickdelivery.ui.base.payments.utils.PaymentServiceType

class BlinkitPaymentsCallback: PaymentsCallback {

	override fun getDefaultPaymentServiceType(): PaymentServiceType = PaymentServiceType.BLINKIT
}
