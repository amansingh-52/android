package com.grofers.customerapp.base

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.view.ContextThemeWrapper
import androidx.viewbinding.ViewBinding
import com.grofers.quickdelivery.base.SpacingConfigExtProvider
import com.grofers.quickdelivery.base.SpacingHelper
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter
import com.zomato.ui.atomiclib.utils.rv.helper.SpacingConfigDecoration

/**
 * Created by shubhamgupta on {01/03/22}
 */

abstract class ViewBindingFragment<VB : ViewBinding> : BaseFragment() {

    private var _binding: ViewBinding? = null
    abstract val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> VB

    open fun customTheme() : Int? {
        return null
    }

    @Suppress("UNCHECKED_CAST")
    protected val binding: VB
        get() = _binding as VB

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val customThemeInflater: LayoutInflater? = customTheme()?.let { theme ->
            val contextThemeWrapper: Context = ContextThemeWrapper(requireActivity(),theme)
            inflater.cloneInContext(contextThemeWrapper)
        }
        _binding = bindingInflater.invoke(customThemeInflater ?: inflater, container, false)
        return requireNotNull(_binding).root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setup()
    }

    abstract fun setup()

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
}