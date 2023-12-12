package com.grofers.customerapp.ui.screens.address.importAddress

import android.os.Bundle
import android.view.LayoutInflater
import com.blinkit.blinkitCommonsKit.base.Provider
import com.blinkit.blinkitCommonsKit.base.interaction.InteractionClickHandler
import com.blinkit.blinkitCommonsKit.init.BlinkitCommonsKitInit
import com.blinkit.blinkitCommonsKit.utils.extensions.openFragment
import com.grofers.customerapp.base.BaseActivity
import com.grofers.customerapp.databinding.ActivityImportAddressBinding
import com.zomato.ui.atomiclib.data.action.ActionItemData

class ImportAddressActivity: BaseActivity<ActivityImportAddressBinding>(), Provider, InteractionClickHandler {

	override val bindingInflater: (LayoutInflater) -> ActivityImportAddressBinding
		get() = ActivityImportAddressBinding::inflate

	override fun setup(savedInstanceState: Bundle?) {
		super.setup(savedInstanceState)

		openFragment()
	}

	private fun openFragment() {
		supportFragmentManager.openFragment(
			containerId = binding.container.id,
			fragment = ImportAddressFragment.getInstance(),
			tag = ImportAddressFragment.IMPORT_ADDRESS_FRAGMENT
		)
	}

	override fun handleClickActionEvents(actionDataList: List<ActionItemData>?) {
		super.handleClickActionEvents(actionDataList)
		BlinkitCommonsKitInit.blinkitCommonsKitCallback.performActions(this, actionDataList)
	}

	override fun <T> get(clazz: Class<T>): T? {
		if (clazz.isAssignableFrom(InteractionClickHandler::class.java)) return this as? T
		return null
	}
}
