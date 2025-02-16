package com.blinkit.callbacks.consumerappsdk.deleteaccount

import com.blinkit.constants.Constants
import com.blinkit.consumerappsdk.init.callbacks.deleteaccount.DeleteAccountCallback

class BlinkitDeleteAccountCallback: DeleteAccountCallback {

	override fun getDeleteAccountFeedbackPageJson(): String = Constants.DeleteAccount.FEEDBACK_PAGE_PATH
	override fun getDeleteAccountPrivacyPageJson(): String = Constants.DeleteAccount.PRIVACY_PAGE_PATH
	override fun getDeleteAccountReasonsPageJson(): String = Constants.DeleteAccount.REASONS_PAGE_PATH
}
