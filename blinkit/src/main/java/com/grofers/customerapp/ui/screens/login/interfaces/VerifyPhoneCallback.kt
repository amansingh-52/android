package com.grofers.customerapp.ui.screens.login.interfaces

import com.grofers.customerapp.ui.screens.login.models.Verification

/**
 * Created by arjun on 25/04/17.
 */
interface VerifyPhoneCallback {

	fun onSuccessResponse(verification: Verification?,loginMethod:String)
	fun setReferralCode(referralCode: String?)
	fun trackLoginSuccessful(loginMode: String)
}
