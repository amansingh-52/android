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
        supportFragmentManager.openFragment(
            MapFragment(),
            containerId = R.id.fragment_map_container
        )
    }

    override val bindingInflater: (LayoutInflater) -> MapActivityBinding
        get() = MapActivityBinding::inflate

    override fun setup() {}
}