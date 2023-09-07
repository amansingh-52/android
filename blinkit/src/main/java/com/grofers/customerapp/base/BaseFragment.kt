package com.grofers.customerapp.base

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.viewbinding.ViewBinding
import com.blinkit.blinkitCommonsKit.base.ui.fragment.ViewBindingFragment
import com.grofers.customerapp.base.interfaces.ChangeFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.GrofersToast

abstract class BaseFragment<VB: ViewBinding>: ViewBindingFragment<VB>() {

	private var mChangeFragment: ChangeFragment? = null
	private var grofersToast: GrofersToast? = null
	private var uniqueId: String? = null


	protected val baseFragmentLoader: ChangeFragment?
		get() = mChangeFragment

	override fun onAttach(context: Context) {
		super.onAttach(context)
		grofersToast = GrofersToast(context)
		mChangeFragment = when (context) {
			is ChangeFragment -> context
			else -> null
		}
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		populateAttrsFromBundle(savedInstanceState)
		super.onCreate(savedInstanceState)
	}

	protected fun hideKeyboard(view: View) {
		(context?.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)?.hideSoftInputFromWindow(view.windowToken, 0)
	}

	protected fun showKeyboard(view: View) {
		view.postDelayed({
			view.requestFocus()
			(context?.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)?.showSoftInput(view, InputMethodManager.RESULT_UNCHANGED_SHOWN)
		}, 50)
	}

	fun onBackPressed(): Boolean {
		return true
	}

	override fun onViewStateRestored(savedInstanceState: Bundle?) {
		super.onViewStateRestored(savedInstanceState)
		populateAttrsFromBundle(savedInstanceState)
	}

	override fun onSaveInstanceState(outState: Bundle) {
		super.onSaveInstanceState(outState)
		outState.putString(CommonLib.BundleConstants.SCREEN_UUID, uniqueId)
	}

	private fun populateAttrsFromBundle(savedInstanceState: Bundle?) {
		savedInstanceState?.getString(CommonLib.BundleConstants.SCREEN_UUID)?.let { id ->
			uniqueId = id
		}
	}
}
