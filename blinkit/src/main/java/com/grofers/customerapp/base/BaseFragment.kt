package com.grofers.customerapp.base

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding
import com.grofers.customerapp.base.interfaces.ChangeFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.GrofersToast
import com.grofers.quickdelivery.base.ViewBindingFragment

abstract class BaseFragment<VB : ViewBinding> : ViewBindingFragment<VB>() {

    protected var mContext: Context? = null
    private var mChangeFragment: ChangeFragment? = null
    protected var grofersToast: GrofersToast? = null
    private var uniqueId: String? = null
    private var screenEntrySource: String? = null
    protected val baseFragmentLoader: ChangeFragment?
        get() = mChangeFragment

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mContext = context
        grofersToast = GrofersToast(mContext)
        mChangeFragment = when (context) {
            is ChangeFragment -> context
            else -> null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        populateAttrsFromBundle(savedInstanceState)
        super.onCreate(savedInstanceState)
    }

    override fun onResume() {
        super.onResume()
        updatePageAttributes()
    }

    protected fun updatePageAttributes() {}

    protected fun hideKeyboard(view: View) {
        (mContext?.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)?.let {
            it.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

    protected fun showKeyboard(view: View) {
        view.postDelayed({
            view.requestFocus()
            (mContext?.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)?.let {
                it.showSoftInput(view, InputMethodManager.RESULT_UNCHANGED_SHOWN)
            }
        }, 50)
    }

    protected fun showAToast(toastText: String?) {
        grofersToast?.showToastMessage(toastText)
    }

    fun onBackPressed(): Boolean {
        return true
    }

    override fun getContext(): Context? {
        return mContext
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        populateAttrsFromBundle(savedInstanceState)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(CommonLib.BundleConstants.SCREEN_UUID, uniqueId)
        outState.putString(CommonLib.BundleConstants.ENTRY_SOURCE, screenEntrySource)
    }


    private fun populateAttrsFromBundle(savedInstanceState: Bundle?) {
        savedInstanceState?.let { savedState ->
            // unique id
            if (savedState.containsKey(CommonLib.BundleConstants.SCREEN_UUID)) {
                uniqueId = savedState.getString(CommonLib.BundleConstants.SCREEN_UUID)
            }
            // entry source
            if (savedState.containsKey(CommonLib.BundleConstants.DEEPLINK)) {
                val deeplink = savedState.getString(CommonLib.BundleConstants.DEEPLINK)
                if (deeplink != null) {
                    val parsedDeeplink = Uri.parse(deeplink)
                    screenEntrySource =
                        parsedDeeplink.getQueryParameter(CommonLib.BundleConstants.ENTRY_SOURCE)
                }
            } else if (savedState.containsKey(CommonLib.BundleConstants.ENTRY_SOURCE)) {
                screenEntrySource =
                    savedState.getString(CommonLib.BundleConstants.ENTRY_SOURCE)
            }
        }
    }
}