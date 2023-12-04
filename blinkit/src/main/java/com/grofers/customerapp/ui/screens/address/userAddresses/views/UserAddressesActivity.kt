package com.grofers.customerapp.ui.screens.address.userAddresses.views

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import com.blinkit.blinkitCommonsKit.base.viewmodel.factory.ViewModelProviderFactory
import com.blinkit.blinkitCommonsKit.models.base.IRequestCodeProvider
import com.blinkit.blinkitCommonsKit.models.base.QDPageModel
import com.blinkit.blinkitCommonsKit.utils.extensions.openFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.databinding.ActivityUserAddressesBinding
import com.grofers.customerapp.ui.screens.address.importAddress.IImportAddressCallback
import com.grofers.customerapp.ui.screens.address.importAddress.ImportAddressActivity
import com.grofers.customerapp.ui.screens.address.common.LocationRepo
import com.grofers.customerapp.ui.screens.address.map.MapActivity
import com.grofers.customerapp.ui.screens.address.searchAddress.SearchActivityStarterConfig
import com.grofers.customerapp.ui.screens.address.searchAddress.view.SearchAddressActivity
import com.grofers.customerapp.ui.screens.address.userAddresses.UserAddressStarterConfig
import com.grofers.customerapp.ui.screens.address.userAddresses.UserAddressesViewModel
import com.grofers.quickdelivery.base.ViewBindingActivity
import java.io.Serializable

class UserAddressesActivity: ViewBindingActivity<ActivityUserAddressesBinding>(), IImportAddressCallback {

	private val viewModel: UserAddressesViewModel by lazy {
		val supplier: Supplier<UserAddressesViewModel> = Supplier<UserAddressesViewModel> {
			UserAddressesViewModel(LocationRepo())
		}
		ViewModelProvider(
			this, ViewModelProviderFactory(UserAddressesViewModel::class.java, supplier)
		)[UserAddressesViewModel::class.java]
	}

	private val getResultForImportAddress =
		registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
			if (result.resultCode == Activity.RESULT_OK) {
				val importedIds = result.data?.getLongArrayExtra(CommonLib.BundleConstants.IMPORTED_ADDRESS_IDS)
				viewModel.updateStarterConfig(
					UserAddressStarterConfig(
						highlightedAddressIds = importedIds?.toMutableList() ?: listOf(),
						pageSource = SearchActivityStarterConfig.SOURCE_PROFILE,
						areZAddressesImported = true
					)
				)
			} else {
				viewModel.updateStarterConfig(
					UserAddressStarterConfig(
						highlightedAddressIds = listOf(), pageSource = SearchActivityStarterConfig.SOURCE_PROFILE
					)
				)
			}
		}

	override val bindingInflater: (LayoutInflater) -> ActivityUserAddressesBinding
		get() = ActivityUserAddressesBinding::inflate

	override fun setup(savedInstanceState: Bundle?) {
		super.setup(savedInstanceState)

		openAddressesFragment()
	}

	private fun openAddressesFragment() {
		supportFragmentManager.openFragment(
			UserAddressesFragment.newInstance(),
			binding.fragmentContainer.id,
			tag = UserAddressesFragment::class.simpleName
		)
	}

	override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
		super.onActivityResult(requestCode, resultCode, data)
		if ((requestCode == MapActivity.REQUEST_CODE || requestCode == SearchAddressActivity.REQUEST_CODE) && resultCode == MapActivity.ADDRESS_CHANGED) {
			viewModel.fetchUserAddresses()
		}
	}

	companion object {

		private const val REQUEST_CODE = 2200

		fun getModel(): UserAddressModel {
			return UserAddressModel(
				requestCode = REQUEST_CODE
			)
		}
	}

	override fun onImportAddressClicked() {
		getResultForImportAddress.launch(
			Intent(
				this, ImportAddressActivity::class.java
			)
		)
	}
}

data class UserAddressModel(
	override var requestCode: Int? = null
): Serializable, QDPageModel, IRequestCodeProvider {

	override val clazz: Class<*>
		get() = UserAddressesActivity::class.java
}
