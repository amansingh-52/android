package com.grofers.customerapp.devoptions

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.ContextCompat.startActivity
import androidx.fragment.app.FragmentActivity
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.grofers.customerapp.databinding.DeeplinkFragmentBinding
import com.zomato.commons.helpers.KeyboardUtil.hideKeyBoard

class BlDeepLinkHelper(val binding: DeeplinkFragmentBinding) {

    init {
        setDefaultData()
    }

    private fun setDefaultData() {
        DeepLinkPref.apply {
            binding.inputTextField.editText.setText(getDeeplink())
        }
    }

    fun saveDeepLinkPreferences() {
        DeepLinkPref.saveDeepLinkPreferences(binding.inputTextField.editText.text.toString())
    }

    fun openDeeplink(context: Context) {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.data = Uri.parse(binding.inputTextField.editText.text.toString())
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        (context as? FragmentActivity)?.let {
            startActivity(context, intent, null)
        }
    }

    fun closeKeyboard(context: Context?) {
        context?.let {
            hideKeyBoard(it, binding.inputTextField)
        }
    }
}

object DeepLinkPref {

    private const val DEEPLINK = "deeplink_text"

    fun saveDeepLinkPreferences(deeplink: String) {
        saveDeeplink(deeplink)
    }

    fun getDeeplink(): String = PreferencesManager.get(DEEPLINK, "")

    private fun saveDeeplink(deeplink: String) {
        PreferencesManager.putStringNow(DEEPLINK, deeplink)
    }
}
