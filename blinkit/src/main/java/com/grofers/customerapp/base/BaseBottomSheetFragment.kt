package com.grofers.customerapp.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.grofers.customerapp.common.CommonLib

abstract class BaseBottomSheetFragment : BottomSheetDialogFragment() {

    private var rootView: View? = null


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(getLayoutId(), container,
                false)
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        rootView?.let { viewCreated(it, savedInstanceState) }
    }

    override fun onStart() {
        super.onStart()
        val peekHeight = getPeekHeight()
        var mBehavior: BottomSheetBehavior<View>? = null
        rootView?.parent?.let {
            mBehavior = BottomSheetBehavior.from(it as View)
        }
        if (peekHeight > 0) {
            mBehavior?.peekHeight = CommonLib.convertDpToPixel(peekHeight.toFloat(), context).toInt()
        }
        mBehavior?.let { modifyBottomSheetBehaviour(it) }
    }

    abstract fun getLayoutId(): Int
    abstract fun viewCreated(view: View, savedInstanceState: Bundle?)

    open fun modifyBottomSheetBehaviour(mBehavior: BottomSheetBehavior<View>) {
    }

    open fun getPeekHeight(): Int = 0

}