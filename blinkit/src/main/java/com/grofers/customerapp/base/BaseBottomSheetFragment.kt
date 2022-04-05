package com.grofers.customerapp.base

import android.view.View
import androidx.viewbinding.ViewBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior

abstract class BaseBottomSheetFragment<VB: ViewBinding> : ViewBindingBottomSheetFragment<VB>() {

    override fun afterViewCreated() {
        val peekHeight = getPeekHeight()
        val mBehavior: BottomSheetBehavior<View>?
        mBehavior = BottomSheetBehavior.from(binding.root.parent as View)
        if (peekHeight > 0) {
            mBehavior.peekHeight = peekHeight
        }
        modifyBottomSheetBehaviour(mBehavior)
    }

    open fun modifyBottomSheetBehaviour(mBehavior: BottomSheetBehavior<View>) {}

    open fun getPeekHeight(): Int = 0

    override fun onBottomSheetCancel() {}
}