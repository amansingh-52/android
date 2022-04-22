package com.grofers.customerapp.common.preferences

import android.annotation.SuppressLint

@SuppressLint("ApplySharedPref")
object PreferencesManager : BasePreferencesManager() {

    fun putStringNow(key: String?, value: String?) {
        getPrefs()?.edit()?.putString(key, value)?.commit()
    }

    fun deleteStringNow(key: String?) {
        getPrefs()?.edit()?.remove(key)?.commit()
    }

    fun putIntNow(key: String?, value: Int) {
        getPrefs()?.edit()?.putInt(key, value)?.commit()
    }

    fun putBooleanNow(key: String?, value: Boolean) {
        getPrefs()?.edit()?.putBoolean(key, value)?.commit()
    }

    fun putLongNow(key: String?, value: Long) {
        getPrefs()?.edit()?.putLong(key, value)?.commit()
    }

    fun putDoubleNow(key: String?, value: Double) {
        getPrefs()?.edit()?.putLong(key, value.toRawBits())?.commit()
    }

}