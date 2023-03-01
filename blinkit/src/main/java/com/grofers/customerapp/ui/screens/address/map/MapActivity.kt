package com.grofers.customerapp.ui.screens.address.map

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import com.blinkit.blinkitCommonsKit.base.interaction.constants.BlinkitInteractionSources
import com.blinkit.blinkitCommonsKit.utils.extensions.openFragment
import com.google.android.libraries.places.api.Places
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.databinding.MapActivityBinding
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.blinkit.blinkitCommonsKit.base.viewmodel.factory.ViewModelProviderFactory
import com.blinkit.blinkitCommonsKit.ui.interaction.BlinkitSnippetInteractionProvider
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MapActivity : BaseLocationActivity<MapActivityBinding>() {

    private fun openMapFragment() {
        val mapFragment = MapFragment()
        mapFragment.arguments = intent.extras
        supportFragmentManager.openFragment(
            mapFragment,
            containerId = R.id.fragment_map_container
        )
    }

    private val viewModel: SaveAddressViewModel by lazy {
        val supplier: Supplier<SaveAddressViewModel> = Supplier<SaveAddressViewModel> {
            SaveAddressViewModel(
                repo = LocationRepo(),
                snippetInteractionProvider = BlinkitSnippetInteractionProvider(
                    BlinkitInteractionSources.CONFIRM_LOCATION
                )
            )
        }
        ViewModelProvider(
            this,
            ViewModelProviderFactory(
                SaveAddressViewModel::class.java, supplier
            )
        )[SaveAddressViewModel::class.java]
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        viewModel.updateMapLocation(intent?.extras)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }

    override val bindingInflater: (LayoutInflater) -> MapActivityBinding
        get() = MapActivityBinding::inflate

    override fun setup() {
        initializePlacesApi()
        openMapFragment()
    }

    private fun initializePlacesApi() {
        Places.initialize(this, getString(R.string.maps_api_key))
    }

    override fun onResume() {
        super.onResume()
        if (viewModel.searchBarVisibilityLd.value != View.VISIBLE) {
            viewModel.searchBarVisibilityLd.postValue(View.VISIBLE)
        }
    }

    companion object {
        const val TAG = "map_activity"
        const val REQUEST_CODE = 1111
        const val ADDRESS_CHANGED = 1110

        fun startActivity(activity: Activity, newArguments: Bundle?) {
            activity.startActivityForResult(getIntent(activity, newArguments), REQUEST_CODE)
        }

        private fun getIntent(context: Context, newArguments: Bundle?): Intent {
            val intent = Intent(context, MapActivity::class.java)
            intent.putExtras(newArguments ?: Bundle())
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            return intent
        }
    }
}