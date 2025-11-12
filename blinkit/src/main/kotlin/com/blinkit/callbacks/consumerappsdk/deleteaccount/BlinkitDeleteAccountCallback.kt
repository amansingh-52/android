package com.blinkit.callbacks.consumerappsdk.deleteaccount

import com.blinkit.constants.Constants
import com.blinkit.consumerapp.init.callbacks.deleteaccount.DeleteAccountCallback
import com.blinkit.features.consumer.ConsumerFeatures

class BlinkitDeleteAccountCallback : DeleteAccountCallback {

	override fun getDeleteAccountFeedbackPageJson(): String =
		if (ConsumerFeatures.OTHER.isDeleteAccount2faEnabled) Constants.DeleteAccount.FEEDBACK_PAGE_PATH_V2 else Constants.DeleteAccount.FEEDBACK_PAGE_PATH

	override fun getDeleteAccountPrivacyPageJson(): String = Constants.DeleteAccount.PRIVACY_PAGE_PATH
	override fun getDeleteAccountReasonsPageJson(): String = Constants.DeleteAccount.REASONS_PAGE_PATH
}
