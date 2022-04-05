package com.grofers.customerapp.ui.screens.home

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.databinding.ActivityHomeBinding
import com.grofers.customerapp.ui.component.bottomnavigationbar.BottomNavigationBar
import com.grofers.customerapp.ui.component.bottomnavigationbar.BottomTabData
import com.grofers.customerapp.ui.component.bottomnavigationbar.FragmentViewPagerAdapter
import com.grofers.customerapp.ui.component.bottomnavigationbar.HomeFragmentStateAdapter
import com.grofers.customerapp.ui.screens.locationPicker.LocationSearchFragment
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.common.QdStatusBarConfig
import com.grofers.quickdelivery.common.helpers.AddressAndLocationHelper
import com.mindorks.framework.mvvm.ViewModelProviderFactory
import com.zomato.commons.helpers.ResourceUtils
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeActivity : BaseLocationActivity<ActivityHomeBinding>() {
    private var homeVM: HomeVM? = null

    private val bottomNavigationBar: BottomNavigationBar by lazy {
        findViewById(R.id.bottom_navigator_bar)
    }
    private val shimmerBackground: LinearLayout  by lazy {
        findViewById(R.id.shimmer_background)
    }
    private val viewPager: ViewPager2 by lazy {
        val viewPager = findViewById<ViewPager2>(R.id.view_pager)
        viewPager.adapter = viewPagerAdapter as FragmentStateAdapter
        viewPager
    }
    private val viewPagerAdapter: FragmentViewPagerAdapter by lazy {
        HomeFragmentStateAdapter(this)
    }

    override fun customStatusBar(): QdStatusBarConfig? {
        return QdStatusBarConfig(QdStatusBarConfig.StatusBarColorType.LIGHT, ResourceUtils.getColor(R.color.GRO3))
    }

    private fun setupViewModel() {
        val supplier = Supplier { HomeVM(HomeRepo()) }
        homeVM = ViewModelProvider(
            this,
            ViewModelProviderFactory(HomeVM::class.java, supplier)
        ).get(
            HomeVM::class.java
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val itemList = Gson().fromJson<List<BottomBarConfigData>>(
            "[\n" +
                    "    {\n" +
                    "      \"icon_font\": \"e828\",\n" +
                    "      \"animation_url\": \"https://cdn.grofers.com/assets/ui/lottie/home.json\",\n" +
                    "      \"route\": \"home-tab\",\n" +
                    "      \"data\": {},\n" +
                    "      \"text\": \"home\"\n" +
                    "    },\n" +
                    "    {\n" +
                    "      \"icon_font\": \"e91e\",\n" +
                    "      \"animation_url\": \"https://cdn.grofers.com/assets/ui/lottie/category.json\",\n" +
                    "      \"route\": \"brands-tab\",\n" +
                    "      \"data\": {\n" +
                    "        \"deeplink\": \"grofers://layout?widget_layout_id=shop_category\"\n" +
                    "      },\n" +
                    "      \"text\": \"categories\"\n" +
                    "    },\n" +
                    "    {\n" +
                    "      \"icon_font\": \"e8b6\",\n" +
                    "      \"animation_url\": \"https://cdn.grofers.com/assets/ui/lottie/offer.json\",\n" +
                    "      \"route\": \"offers-tab\",\n" +
                    "      \"data\": {\n" +
                    "        \"deeplink\": \"grofers://layout?widget_layout_id=bottom_nav_sales_feed\"\n" +
                    "      },\n" +
                    "      \"text\": \"offers\"\n" +
                    "    },\n" +
                    "    {\n" +
                    "      \"icon_font\": \"e88f\",\n" +
                    "      \"animation_url\": \"https://cdn.grofers.com/assets/ui/lottie/user.json\",\n" +
                    "      \"route\": \"account-tab\",\n" +
                    "      \"data\": {},\n" +
                    "      \"text\": \"account\"\n" +
                    "    }\n" +
                    "  ]", object : TypeToken<List<BottomBarConfigData>>() {}.type
        ) ?: emptyList()
        setupViewModel()
        setUpObservers()
        fetchConfig()
        viewPagerAdapter.setItems(
            itemList.mapIndexed { index, bottomBarConfigData ->
                BottomTabData.getFromNetworkData(bottomBarConfigData, index)
            }
        )
        startNextActivity()
    }

    private fun fetchConfig() {
        homeVM?.fetchPrimaryConfig()
        homeVM?.fetchSecondaryConfig()
    }

    private fun setUpObservers() {
        homeVM?.shimmerBgVisiblityLd?.observe(this) {
            when (it) {
                true -> shimmerBackground.visibility = View.VISIBLE
                false -> {
                    shimmerBackground.visibility = View.GONE
                    // todo: remove this when config flow is ready
                    openFeed()
                }
            }
        }
    }

    private fun startActivityLogin() {
        val oldIntent = intent
        val newIntent = Intent(
            oldIntent.action, oldIntent.data,
            this, ActivityLogin::class.java
        )
        newIntent.putExtra(CommonLib.BundleConstants.SOURCE, "Home")
        startActivityForResult(newIntent, CommonLib.ID_PHONE_VERIFICATION)
    }

    private fun startNextActivity() {
        if (!LoginSignUpUtils.isUserLoggedIn()) {
            startActivityLogin()
        } else if (AddressAndLocationHelper.checkIfLocationAbsent()){
            openAddressBottomSheet()
        } else {
            openFeed()
        }
    }

    private fun openAddressBottomSheet() {
        shimmerBackground.visibility = View.VISIBLE
        LocationSearchFragment().show(supportFragmentManager, "location")
    }


    fun openFeed() {
        shimmerBackground.visibility = View.GONE
        bottomNavigationBar.setupWithViewPager(viewPager)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            CommonLib.ID_PHONE_VERIFICATION -> {
                when (resultCode == Activity.RESULT_OK) {
                    true -> {
                        if (LocationHelper.isLatLonPresent()) {
                            // todo: makeconfigcall here
                            homeVM?.fetchPrimaryConfig()
                            homeVM?.fetchSecondaryConfig()
                            homeVM?.getLocationInfo(
                                null,
                                PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "0.0"),
                                PreferencesManager.get(CommonLib.SharedPrefsKeys.LONGITUDE, "0.0")
                            )
                        } else {
                            openAddressBottomSheet()
                        }
                    }
                    false -> {}
                }
            }
            else -> {}
        }
    }

    override val bindingInflater: (LayoutInflater) -> ActivityHomeBinding
        get() = ActivityHomeBinding::inflate

    override fun setup() {
    }
}