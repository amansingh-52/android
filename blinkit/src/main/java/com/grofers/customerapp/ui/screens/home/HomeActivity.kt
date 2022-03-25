package com.grofers.customerapp.ui.screens.home

import android.os.Bundle
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseLocationActivity

class HomeActivity : BaseLocationActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
    }

    override fun noResourceButtonClicked(bundle: Bundle?) {

    }
}