package com.grofers.customerapp.ui.screens.home

import android.app.Activity
import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.grofers.customerapp.R
import com.grofers.customerapp.ui.component.bottomnavigationbar.BottomNavigationBar
import com.grofers.customerapp.ui.component.bottomnavigationbar.HomeFragmentStateAdapter
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.init.ContactDetails
import com.grofers.quickdelivery.base.init.InitModel
import com.grofers.quickdelivery.base.init.LoadingErrorStateData
import com.grofers.quickdelivery.base.init.LocationDetails
import com.grofers.quickdelivery.base.init.QuickDeliverySDKCallback
import com.grofers.quickdelivery.base.init.UserAddress
import com.grofers.quickdelivery.base.init.UserDetails
import com.zomato.ui.atomiclib.init.AtomicUiKit

class HomeActivity : AppCompatActivity() {
    private val bottomNavigationBar: BottomNavigationBar by lazy {
        findViewById(R.id.bottom_navigator_bar)
    }
    private val viewPager: ViewPager2 by lazy {
        findViewById(R.id.view_pager)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        AtomicUiKit.initialize(application,null)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        val viewPagerAdapter = HomeFragmentStateAdapter(this)
        viewPager.adapter = viewPagerAdapter
        bottomNavigationBar.setupWithViewPager(viewPager)
    }
}
class TempFragment(val position: Int): Fragment() {

    override fun onResume() {
        super.onResume()
        Log.d("zimati",position.toString())
    }
}