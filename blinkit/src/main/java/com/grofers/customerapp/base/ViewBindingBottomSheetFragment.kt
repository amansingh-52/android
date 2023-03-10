package com.grofers.customerapp.base

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Build
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.annotation.NonNull
import androidx.annotation.RequiresApi
import androidx.lifecycle.Lifecycle
import androidx.viewbinding.ViewBinding
import com.blinkit.blinkitCommonsKit.base.ui.bottomsheet.BaseBottomSheetFragment
import com.blinkit.blinkitCommonsKit.ui.spacing.SpacingConfigExtProvider
import com.blinkit.blinkitCommonsKit.ui.spacing.SpacingHelper
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter
import com.zomato.ui.atomiclib.utils.rv.helper.SpacingConfigDecoration

/**
 * Created by shubhamgupta on {01/03/22}
 */

abstract class ViewBindingBottomSheetFragment<VB : ViewBinding> : BaseBottomSheetFragment() {

    private var _binding: ViewBinding? = null
    abstract val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> VB

    @Suppress("UNCHECKED_CAST")
    protected val binding: VB
        get() = _binding as VB

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        super.onCreateView(inflater, container, savedInstanceState)
        _binding = bindingInflater.invoke(inflater, container, false)
        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        return requireNotNull(_binding).root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        afterViewCreated()
    }

    override fun onCancel(dialog: DialogInterface) {
        super.onCancel(dialog)
        onBottomSheetCancel()
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = object : BottomSheetDialog(requireActivity(), theme) {
            @SuppressLint("MissingSuperCall")
            override fun onBackPressed() {
                onBottomSheetBackPress()
            }
        }
        /**
         * There's an issue with some of the devices (eg: Poco) where the navigation bar behaviour is odd and icons are not visible.
         * This is a fix for the issue. It works on all devices.
         */
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.M) {
            setNavigationBarColor(dialog)
        }
        return dialog
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private fun setNavigationBarColor(@NonNull dialog: Dialog) {
        dialog.window?.apply {
            val metrics = DisplayMetrics()
            windowManager.defaultDisplay.getMetrics(metrics)

            val navigationBarDrawable = GradientDrawable()
            navigationBarDrawable.shape = GradientDrawable.RECTANGLE
            navigationBarDrawable.setColor(activity?.window?.navigationBarColor ?: Color.WHITE)

            val layers = arrayOf<Drawable>(GradientDrawable(), navigationBarDrawable)

            val windowBackground = LayerDrawable(layers)
            windowBackground.setLayerInsetTop(1, metrics.heightPixels)

            setBackgroundDrawable(windowBackground)
        }
    }

    abstract fun afterViewCreated()

    open fun onBottomSheetCancel() {}

    open fun onBottomSheetBackPress() {
        dialog?.dismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    protected fun getSpacingConfigProvider(adapter: UniversalAdapter): SpacingConfigDecoration.SpacingConfigurationProvider {
        return SpacingConfigExtProvider(
            adapter,
            getSpacingHelper(adapter)
        )
    }

    protected open fun getSpacingHelper(adapter: UniversalAdapter): SpacingHelper {
        return SpacingHelper()
    }

    protected fun isInResumedState(): Boolean {
        return lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
    }
}