package com.grofers.customerapp.base.toolbar

import android.widget.LinearLayout
import androidx.annotation.Dimension
import androidx.viewbinding.ViewBinding
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseFragment
import com.grofers.customerapp.databinding.FragmentToolbarBaseBinding
import com.zomato.commons.helpers.ResourceUtils

/**
 * Created by shubhamgupta on 07/04/22
 */
abstract class BaseToolbarFragment<VB : ViewBinding> : BaseFragment<VB>() {

    private lateinit var toolbarManager: ToolbarManager
    private lateinit var fragmentToolbar: FragmentToolbar
    private var _toolbarBinding: ViewBinding? = null

    @Suppress("UNCHECKED_CAST")
    protected val toolbarBinding: FragmentToolbarBaseBinding
        get() = _toolbarBinding as FragmentToolbarBaseBinding

    abstract fun getInitialScreenTitle(): String

    override fun getToolbarBaseLayout(): LinearLayout? {
        _toolbarBinding = FragmentToolbarBaseBinding.inflate(layoutInflater)
        fragmentToolbar = FragmentToolbar(R.id.toolbar, homeDefaultAction = true)
        toolbarManager = ToolbarManager(
            fragmentToolbar,
            requireNotNull(_toolbarBinding) as FragmentToolbarBaseBinding
        )
        toolbarManager.prepareToolbar()
        setScreenTitle(getInitialScreenTitle())
        return requireNotNull(_toolbarBinding).root as LinearLayout
    }

    fun removeToolbarElevation(){
        toolbarBinding.toolbar.elevation = ResourceUtils.getDimension(R.dimen.dimen_0)
    }

    fun setScreenTitle(title: String) {
        toolbarManager.setTitle(title)
    }


}