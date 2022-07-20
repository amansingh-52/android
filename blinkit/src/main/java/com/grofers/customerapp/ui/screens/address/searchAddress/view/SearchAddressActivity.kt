package com.grofers.customerapp.ui.screens.address.searchAddress.view

import android.content.Intent
import android.view.LayoutInflater
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import com.blinkit.blinkitCommonsKit.base.viewmodel.factory.ViewModelProviderFactory
import com.blinkit.blinkitCommonsKit.models.base.QDPageCustomModel
import com.blinkit.blinkitCommonsKit.utils.address.constants.AddressSelectionType
import com.google.android.libraries.places.api.net.PlacesClient
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.openBottomSheet
import com.grofers.customerapp.databinding.ActivitySearchAddressBinding
import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.ui.screens.address.map.MapActivity
import com.grofers.customerapp.ui.screens.address.searchAddress.SearchActivityStarterConfig
import com.grofers.customerapp.ui.screens.address.searchAddress.SearchAddressViewModel
import com.grofers.customerapp.utils.AddressUtils
import dagger.hilt.android.AndroidEntryPoint
import java.io.Serializable
import javax.inject.Inject

const val SEARCH_ADDRESS_TAG = "search_address"

enum class SearchAddressScreenSource {
    QUICK_GROCERY_SCREEN, // cart and feed
    BASE_APP_MAP_SCREEN,
    BASE_APP_NON_SERVICEABLE,
}

@AndroidEntryPoint
class SearchAddressActivity : BaseLocationActivity<ActivitySearchAddressBinding>() {

    @Inject
    lateinit var placesClient: PlacesClient

    private val viewModel: SearchAddressViewModel by lazy {
        val supplier: Supplier<SearchAddressViewModel> = Supplier<SearchAddressViewModel> {
            SearchAddressViewModel(
                LocationRepo(),
                placesClient
            )
        }
        ViewModelProvider(
            this,
            ViewModelProviderFactory(SearchAddressViewModel::class.java, supplier)
        ).get(
            SearchAddressViewModel::class.java
        )
    }

    override val bindingInflater: (LayoutInflater) -> ActivitySearchAddressBinding
        get() = ActivitySearchAddressBinding::inflate

    override fun setup() {
        setOrientationPortrait()
        supportFragmentManager.openBottomSheet(
            SearchAddressBottomSheet.newInstance(intent.extras),
            SEARCH_ADDRESS_TAG
        )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == MapActivity.REQUEST_CODE && resultCode == MapActivity.ADDRESS_CHANGED) {
            when (data?.extras?.getSerializable(CommonLib.BundleConstants.MAP_ENTRY_SOURCE)) {
                MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH -> {
                    viewModel.fetchUserAddressesWithRecentSearches(onInfoUpdate = true)
                }
                else -> {
                    finish()
                }
            }
        }
    }

    companion object {
        private const val REQUEST_CODE = 1100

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

            return SearchAddressActivityModel(
                starterConfig = AddressUtils.getSearchActivityConfig(
                    selectionType,
                    source ?: SearchAddressScreenSource.QUICK_GROCERY_SCREEN
                )
            )
        }
    }

}

data class SearchAddressActivityModel(
    override var requestCode: Int? = null,
    val starterConfig: SearchActivityStarterConfig
) : Serializable, QDPageCustomModel() {
    override val clazz: Class<*>
        get() = SearchAddressActivity::class.java
}