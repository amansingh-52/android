package com.grofers.customerapp.ui.screens.address.map

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.lifecycle.ViewModelProvider
import com.blinkit.blinkitCommonsKit.utils.extensions.openFragment
import com.google.android.libraries.places.api.Places
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.databinding.MapActivityBinding
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.blinkit.blinkitCommonsKit.base.viewmodel.factory.ViewModelProviderFactory
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MapActivity : BaseLocationActivity<MapActivityBinding>() {

    private lateinit var _mapVM: MapVM

    private fun openMapFragment() {
        val mapFragment = MapFragment()
        mapFragment.arguments = intent.extras
        supportFragmentManager.openFragment(
            mapFragment,
            containerId = R.id.fragment_map_container
        )
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        _mapVM.updateMapLocation(intent?.extras)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }

    override val bindingInflater: (LayoutInflater) -> MapActivityBinding
        get() = MapActivityBinding::inflate

    override fun setup() {
        initializePlacesApi()
        setupViewModel()
        openMapFragment()
    }

    private fun initializePlacesApi() {
        Places.initialize(this, getString(R.string.maps_api_key))
    }

    override fun onResume() {
        super.onResume()
        if (_mapVM.searchBarVisibility.value != View.VISIBLE) {
            _mapVM.searchBarVisibility.postValue(View.VISIBLE)
        }
    }

    private fun setupViewModel() {
        _mapVM = ViewModelProvider(this, ViewModelProviderFactory(MapVM::class.java) {
            MapVM(LocationRepo())
        }).get(MapVM::class.java)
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