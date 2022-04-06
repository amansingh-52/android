package com.grofers.customerapp.ui.screens.address.map

import android.os.Bundle
import android.view.LayoutInflater
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.common.openFragment
import com.grofers.customerapp.databinding.MapActivityBinding

class MapActivity : BaseLocationActivity<MapActivityBinding>(){

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        openMapFragment()
    }

    private fun openMapFragment() {
        val mapFragment = MapFragment()
        mapFragment.arguments = intent.extras
        supportFragmentManager.openFragment(
            mapFragment,
            containerId = R.id.fragment_map_container
        )
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }

    override val bindingInflater: (LayoutInflater) -> MapActivityBinding
        get() = MapActivityBinding::inflate

    override fun setup() {}
}