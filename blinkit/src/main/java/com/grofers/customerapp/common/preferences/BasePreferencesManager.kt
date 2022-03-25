package com.grofers.customerapp.common.preferences

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences

open class BasePreferencesManager {


    private var prefs: SharedPreferences? = null
    private var editor: SharedPreferences.Editor? = null

    @SuppressLint("CommitPrefEdits")
    internal fun init(context: Context) {
        prefs = context.getSharedPreferences("LoginPref", Context.MODE_PRIVATE)?.also {
            editor = it.edit()
        }
    }

    internal fun getPrefs(): SharedPreferences? {
        return prefs
    }

    open fun get(key: String?, defaultValue: String?): String {
        return prefs?.getString(
            key,
            defaultValue
        ) ?: ""
    }

    open fun getBoolean(key: String?, defVal: Boolean): Boolean {
        return prefs?.getBoolean(
            key,
            defVal
        ) ?: defVal
    }

    open fun getLong(key: String?, defVal: Long): Long {
        return prefs?.getLong(
            key,
            defVal
        ) ?: defVal
    }

    fun getDouble(key: String?, defVal: Double): Double {
        if (containsKey(key)) {
            return prefs?.let {
                return Double.fromBits(it.getLong(key, 0))
            } ?: defVal
        }
        return defVal
    }

    open fun getFloat(key: String?, defVal: Float): Float {
        return prefs?.getFloat(
            key,
            defVal
        ) ?: defVal
    }

    open fun getStringSet(key: String?, set: Set<String?>?): Set<String?>? {
        return prefs?.getStringSet(
            key,
            set
        ) ?: set
    }

    @Synchronized
    open fun putStringSet(key: String?, set: Set<String?>?) {
        prefs?.edit()?.putStringSet(key, set)?.apply()
    }

    @Synchronized
    open fun putBoolean(key: String?, value: Boolean) {
        prefs?.edit()?.putBoolean(key, value)?.apply()
    }

    @Synchronized
    open fun putString(key: String?, value: String?) {
        prefs?.edit()?.putString(key, value)?.apply()
    }

    @Synchronized
    open fun putInt(key: String?, value: Int) {
        prefs?.edit()?.putInt(key, value)?.apply()
    }

    @Synchronized
    open fun putFloat(key: String?, value: Float) {
        prefs?.edit()?.putFloat(key, value)?.apply()
    }

    @Synchronized
    open fun putLong(key: String?, value: Long) {
        prefs?.edit()?.putLong(key, value)?.apply()
    }

    @Synchronized
    open fun putDouble(key: String?, value: Double) {
        prefs?.edit()?.putLong(key, value.toRawBits())?.apply()
    }

    open fun containsKey(key: String?): Boolean {
        return prefs?.contains(key) ?: false
    }

    open fun remove(key: String?) {
        prefs?.edit()?.remove(key)?.apply()
    }

    open fun getInt(key: String?, minValue: Int): Int {
        return prefs?.getInt(key, minValue) ?: minValue
    }
}