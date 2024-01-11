package com.grofers.customerapp.ui.screens.address.searchAddress.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import com.blinkit.blinkitCommonsKit.base.viewmodel.factory.ViewModelProviderFactory
import com.blinkit.blinkitCommonsKit.models.address.MapEntrySource
import com.blinkit.blinkitCommonsKit.models.address.SearchAddressScreenSource
import com.blinkit.blinkitCommonsKit.models.address.SearchAddressScreenSource.DEFAULT_SCREEN
import com.blinkit.blinkitCommonsKit.models.base.IRequestCodeProvider
import com.blinkit.blinkitCommonsKit.models.base.QDPageModel
import com.blinkit.blinkitCommonsKit.utils.address.constants.AddressSelectionType
import com.blinkit.blinkitCommonsKit.utils.extensions.dismissSafely
import com.google.android.libraries.places.api.net.PlacesClient
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.base.DEEPLINK_MODEL
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.openBottomSheet
import com.grofers.customerapp.databinding.ActivitySearchAddressBinding
import com.grofers.customerapp.ui.screens.address.common.LocationRepo
import com.grofers.customerapp.ui.screens.address.importAddress.IImportAddressCallback
import com.grofers.customerapp.ui.screens.address.importAddress.ImportAddressActivity
import com.grofers.customerapp.ui.screens.address.map.MapActivity
import com.grofers.customerapp.ui.screens.address.searchAddress.SearchActivityStarterConfig
import com.grofers.customerapp.ui.screens.address.searchAddress.SearchAddressViewModel
import com.grofers.customerapp.utils.AddressUtils
import com.zomato.commons.helpers.ResourceUtils
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

const val SEARCH_ADDRESS_TAG = "search_address"

@AndroidEntryPoint
class SearchAddressActivity: BaseLocationActivity<ActivitySearchAddressBinding>(), IImportAddressCallback {

	@Inject
	lateinit var placesClient: PlacesClient

	private var searchAddressBottomSheet : SearchAddressBottomSheet? = null

	private val viewModel: SearchAddressViewModel by lazy {
		val supplier: Supplier<SearchAddressViewModel> = Supplier<SearchAddressViewModel> {
			SearchAddressViewModel(
				LocationRepo(), placesClient
			)
		}
		ViewModelProvider(
			this, ViewModelProviderFactory(SearchAddressViewModel::class.java, supplier)
		)[SearchAddressViewModel::class.java]
	}

	private val starterConfig by lazy {
		(intent.extras?.getSerializable(DEEPLINK_MODEL) as? SearchAddressActivityModel)?.starterConfig
	}

	private val getResultForImportAddress =
		registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
			if (result.resultCode == Activity.RESULT_OK) {
				val importedIds = result.data?.getLongArrayExtra(CommonLib.BundleConstants.IMPORTED_ADDRESS_IDS)
				openAddressBottomSheet(Bundle().apply {
					putSerializable(
						DEEPLINK_MODEL, SearchAddressActivityModel(
							starterConfig = SearchActivityStarterConfig(
								starterConfig?.source ?: DEFAULT_SCREEN,
								starterConfig?.sectionsConfig ?: AddressUtils.getDefaultSectionConfig(),
								importedIds?.toMutableList() ?: listOf(),
								true,
								starterConfig?.pageSource,
							)
						)
					)
				})
			} else {
				openAddressBottomSheet()
			}
		}

	override val bindingInflater: (LayoutInflater) -> ActivitySearchAddressBinding
		get() = ActivitySearchAddressBinding::inflate

	override fun setup(savedInstanceState: Bundle?) {
		super.setup(savedInstanceState)

		setOrientationPortrait()
		openAddressBottomSheet()
	}

	private fun openAddressBottomSheet(bundle: Bundle? = null) {
		searchAddressBottomSheet?.dismissSafely()
		searchAddressBottomSheet = SearchAddressBottomSheet.newInstance(bundle ?: intent.extras).apply {
			supportFragmentManager.openBottomSheet(
				this@SearchAddressActivity, this, SEARCH_ADDRESS_TAG
			)
		}
	}

	override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
		super.onActivityResult(requestCode, resultCode, data)
		if (requestCode == MapActivity.REQUEST_CODE && resultCode == MapActivity.ADDRESS_CHANGED) {
			when (data?.extras?.getSerializable(CommonLib.BundleConstants.MAP_ENTRY_SOURCE)) {
				MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH -> {
					viewModel.fetchUserAddressesWithRecentSearches(onInfoUpdate = true)
				}
				else -> {
					setResult(resultCode)
					finish()
				}
			}
		}
	}

	companion object {

		const val REQUEST_CODE = 1100

		fun getModel(params: Map<String, Any>): SearchAddressActivityModel {
			val selectionType = try {
				AddressSelectionType.valueOf(
					(params[CommonLib.BundleConstants.ADDRESS_SELECTION_TYPE] as? String) ?: ""
				)
			} catch (e: Exception) {
				null
			}

			val source = try {
				SearchAddressScreenSource.valueOf(
					(params[CommonLib.BundleConstants.SOURCE] as? String) ?: ""
				)
			} catch (e: Exception) {
				null
			}

			val title = (params[CommonLib.BundleConstants.TITLE] as? String)
				?: ResourceUtils.getString(R.string.select_a_location)

			val addressId = (params[CommonLib.BundleConstants.ADDRESS_ID] as? String)

			val queryMeta = (params[CommonLib.BundleConstants.QUERY_META] as? String)

			return SearchAddressActivityModel(
				starterConfig = AddressUtils.getSearchActivityConfig(
					selectionType, source ?: DEFAULT_SCREEN, title, addressId
				),
				requestCode = REQUEST_CODE,
				queryMeta = queryMeta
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

	override fun onNewIntent(intent: Intent?) {
		super.onNewIntent(intent)
		this.intent = intent
		setup(intent?.extras)
		viewModelStore.clear()
	}
}

data class SearchAddressActivityModel(
	override var requestCode: Int? = null, val starterConfig: SearchActivityStarterConfig, val queryMeta: String? = null
): QDPageModel, IRequestCodeProvider {

	override val clazz: Class<*>
		get() = SearchAddressActivity::class.java
}
