package com.blinkit.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.blinkitCommonsKit.utils.sharedPreferencesManager
import com.blinkit.consumerappsdk.constants.CommonLib

private const val GET_USER_DATA = "get_user_data"

private const val MIME_TYPE_BASE = "vnd.android.cursor.item/vnd.com.grofers.customerapp.lit."
private const val USER_DATA_MIME_TYPE = "${MIME_TYPE_BASE}.userdata"

private const val PHONE_NUMBER = "phone_number"
private const val ACCESS_TOKEN = "access_token"

class BlinkitUserDataContentProvider: ContentProvider() {

	override fun onCreate(): Boolean = true

	override fun getType(uri: Uri): String? = when (uri.toString()) {
		getUserDataUriString() -> USER_DATA_MIME_TYPE
		else -> null
	}

	override fun query(
		uri: Uri,
		projection: Array<out String>?,
		selection: String?,
		selectionArgs: Array<out String>?,
		sortOrder: String?
	): Cursor? = when (uri.toString()) {
		getUserDataUriString() -> {
			val phoneNumber = sharedPreferencesManager.getString(CommonLib.SharedPrefsKeys.USER_PHONE, "")
			val accessToken = sharedPreferencesManager.getString(NetworkConstants.Headers.ACCESS_TOKEN, "")

			val cursor = MatrixCursor(arrayOf(PHONE_NUMBER, ACCESS_TOKEN))
			if (phoneNumber.isNotBlank() && accessToken.isNotBlank()) cursor.addRow(arrayOf(phoneNumber, accessToken))
			cursor
		}

		else -> null
	}

	override fun insert(uri: Uri, values: ContentValues?): Uri =
		throw UnsupportedOperationException("Insert not supported")

	override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
		throw UnsupportedOperationException("Delete not supported")

	override fun update(
		uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?
	): Int = throw UnsupportedOperationException("Update not supported")

	private fun getUserDataUriString(): String = "${getBaseContentUri()}/${GET_USER_DATA}"

	private fun getBaseContentUri(): Uri =
		Uri.parse("content://com.grofers.customerapp.lit.BlinkitUserDataContentProvider")
}
