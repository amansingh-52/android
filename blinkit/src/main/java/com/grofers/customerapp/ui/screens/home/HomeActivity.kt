package com.grofers.customerapp.ui.screens.home

import android.Manifest
import android.animation.Animator
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.core.app.ActivityCompat
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.DeviceLocation
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.models.application.PrimaryConfigData
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.common.visibleGoneIf
import com.grofers.customerapp.databinding.ActivityHomeBinding
import com.grofers.customerapp.ui.bottomnavbar.adapters.HomeFragmentStateAdapter
import com.grofers.customerapp.ui.bottomnavbar.interactors.IBottomNavBarInteractor
import com.grofers.customerapp.ui.bottomnavbar.models.BottomNavBarConfigData
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabData
import com.grofers.customerapp.ui.bottomnavbar.tabs.OnTabReselectedListener
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationSearchFragment
import com.grofers.customerapp.ui.screens.address.locationPicker.models.LatLon
import com.grofers.customerapp.ui.screens.address.locationPicker.models.LocationInfo
import com.grofers.customerapp.ui.screens.address.map.MapActivity
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.PermissionUtils
import com.grofers.quickdelivery.common.QdStatusBarConfig
import com.grofers.quickdelivery.common.helpers.AddressAndLocationHelper
import com.mindorks.framework.mvvm.ViewModelProviderFactory
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.helpers.getSafely
import com.zomato.ui.lib.data.interfaces.TopLevelNavigator
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

@AndroidEntryPoint
class HomeActivity : BaseLocationActivity<ActivityHomeBinding>(), IBottomNavBarInteractor,
    OnTabReselectedListener {
    private var _curAddress: Address? = null
    private lateinit var locationManager: LocationManager
    private val previousLatLon = LocationHelper.getPreviousLatLng()
    private val MAX_CONFIG_LOCATION_CHANGE_RETRY_COUNT = 1
    private var refetchLocationChangeConfigCount = 0
    private var defaultNavigationBarColor = 0
    private var entrySource: LoginEntrySource? = null

    private val homeViewModel by lazy {
        ViewModelProvider(
            this,
            ViewModelProviderFactory(HomeViewModel::class.java) { HomeViewModel(HomeRepository()) }
        ).get(HomeViewModel::class.java)
    }
    
    private val viewPagerAdapter by lazy {
        HomeFragmentStateAdapter(this)
    }
    
    private val getResultForPhoneVerification =
        registerForActivityResult(StartActivityForResult()) { result ->
            when (result.resultCode) {
                Activity.RESULT_OK -> {
                    if (LocationHelper.isPreviousLatLonPresent()) {
                        fetchConfig(false, null)
                        homeViewModel.getLocationInfo(
                            null,
                            PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "0.0"),
                            PreferencesManager.get(CommonLib.SharedPrefsKeys.LONGITUDE, "0.0")
                        )
                    } else {
                        openAddressBottomSheet()
                    }
                }
                else -> {}
            }
        }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        defaultNavigationBarColor = window.navigationBarColor
        window.navigationBarColor = ResourceUtils.getColor(R.color.sushi_corn_700)
        if (PermissionUtils.hasPermission(PermissionUtils.REQUEST_LOCATION, this)) {
            locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        }
        if (LocationHelper.isPreviousLatLonPresent() && canFetchDeviceLatLon()) {
            detectLocation(object : DeviceLocation.DeviceLocationResultCallback {
                override fun gotLocation(location: Location?) {
                    super.gotLocation(location)
                    if (location != null) {
                        saveLatLonInPreferences(
                            location.latitude.toString(),
                            location.longitude.toString()
                        )
                        fetchConfig(
                            true,
                            LatLon(
                                previousLatLon.latitude.toString(),
                                previousLatLon.longitude.toString()
                            )
                        )
                    } else {
                        fetchConfig(false, null)
                    }
                }
            }, DeviceLocation.LocationUpdateType.ONE_SHOT)
        } else {
            fetchConfig(false, null)
        }
    }

    override fun customStatusBar(): QdStatusBarConfig {
        return QdStatusBarConfig(
            QdStatusBarConfig.StatusBarColorType.LIGHT,
            ResourceUtils.getColor(R.color.GRO3)
        )
    }
    
    private fun canFetchDeviceLatLon(): Boolean {
        return (PermissionUtils.hasPermission(PermissionUtils.REQUEST_LOCATION, this)
                && LocationHelper.isProviderEnabled(locationManager)
                && ActivityCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
                == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED)
    }
    
    override val bindingInflater: (LayoutInflater) -> ActivityHomeBinding
        get() = ActivityHomeBinding::inflate
    
    override fun setup() {
        setUpViews()
        addAnimationListeners()
//        setUpObservers()
//        startNextActivity()
    }
    
    
    override fun showBottomNavBar() {
        binding.bottomNavBar.apply {
            post {
                animate()
                    .setDuration(ANIMATION_DURATION)
                    .setInterpolator(FastOutSlowInInterpolator())
                    .translationY(0F)
                    .setListener(object : Animator.AnimatorListener {
                        override fun onAnimationStart(animation: Animator?) {
                            binding.bottomNavBar.visibility = View.VISIBLE
                        }
                        
                        override fun onAnimationEnd(animation: Animator?) {}
                        
                        override fun onAnimationCancel(animation: Animator?) {}
                        
                        override fun onAnimationRepeat(animation: Animator?) {}
                    })
            }
        }
    }
    
    override fun hideBottomNavBar() {
        binding.bottomNavBar.apply {
            post {
                animate()
                    .setInterpolator(FastOutSlowInInterpolator())
                    .setDuration(ANIMATION_DURATION)
                    .translationY(this.height.toFloat())
                    .setListener(object : Animator.AnimatorListener {
                        override fun onAnimationStart(animation: Animator?) {}
                        
                        override fun onAnimationEnd(animation: Animator?) {
                            binding.bottomNavBar.visibility = View.GONE
                        }
                        
                        override fun onAnimationCancel(animation: Animator?) {}
                        
                        override fun onAnimationRepeat(animation: Animator?) {}
                    })
            }
        }
    }
    
    override fun setBottomNavBarOffset(offset: Float) {
        val translation = when {
            offset < 0 -> 1f
            offset > 1 -> 0f
            else -> offset
        }
        
        binding.bottomNavBar.apply {
            translationY = translation * height
        }
    }
    
    override fun getBottomNavBarHeight(): Int = binding.bottomNavBar.height
    
    override fun getBottomNavBarVisibility(): Int = binding.bottomNavBar.visibility
    
    override fun onTabReselected(tabData: BottomTabData?) {
        val fragment = tabData?.let { viewPagerAdapter.getFragmentAt(it.position) }
        if (fragment is TopLevelNavigator) {
            fragment.goToTopLevel()
        }
    }
    
    fun refreshFeed() {
        fetchConfig(false, null)
        homeViewModel.getLocationInfo(
            null,
            PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "0.0"),
            PreferencesManager.get(CommonLib.SharedPrefsKeys.LONGITUDE, "0.0")
        )
        binding.bottomNavBar.selectTab(0)
    }
    
    fun openFeed() {
        binding.shimmerBackground.visibility = View.GONE
        val itemList = Gson().fromJson<List<BottomNavBarConfigData>>(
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
                    "      \"icon_font\": \"e806\",\n" +
                    "      \"route\": \"search-tab\",\n" +
                    "      \"action\": {\n" +
                    "           \"type\": \"deeplink\",\n" +
                    "           \"data\": {\n" +
                    "               \"deeplink\": \"grofers://search-products\"\n" +
                    "           }\n" +
                    "      },\n" +
                    "      \"data\": {\n" +
                    "        \"deeplink\": \"grofers://search-products\"\n" +
                    "      },\n" +
                    "      \"text\": \"search\"\n" +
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
                    "  ]", object : TypeToken<List<BottomNavBarConfigData>>() {}.type
        ) ?: emptyList()
        viewPagerAdapter.setItems(
            itemList.mapIndexedNotNull { index, bottomBarConfigData ->
                BottomTabData.getFromNetworkData(index, bottomBarConfigData)
            }
        )
        // TODO: Uncomment for driving bottom tabs from network once icons come correct
//        ConfigCall.primaryConfigData?.bottomBarConfig?.let {
//            viewPagerAdapter.setItems(it.mapIndexedNotNull { index, bottomBarConfigData ->
//                BottomTabData.getFromNetworkData(index, bottomBarConfigData)
//            })
//        }
        binding.bottomNavBar.setUpWithViewPager(
            binding.viewPager,
            tabAnimationProvider = object : BottomTabData.AnimationProvider {
                override fun shouldShowTabAnimation(tabData: BottomTabData): Boolean {
                    return tabData.animation?.url?.isNotEmpty() ?: false
                }
            })
        binding.bottomNavBar.addOnTabReselectedListener(this)
    }
    
    private fun setUpViews() {
        setUpViewPager()
    }
    
    private fun setUpViewPager() {
        binding.viewPager.apply {
            isUserInputEnabled = false
            adapter = viewPagerAdapter
            
            // Required since ViewPager Scraps the Fragments without this
            try {
                offscreenPageLimit = 5
            } catch (t: Throwable) {
                Timber.e(t)
            }
        }
    }
    
    private fun setUpObservers() {
        homeViewModel.shimmerBgVisibility.observe(this) { showShimmer ->
            when (entrySource) {
                LoginEntrySource.APP_LAUNCH -> {
                    binding.shimmerBackground.visibleGoneIf(showShimmer)
                }
                else -> {
                    binding.shimmerBackground.visibility = View.GONE
                }
            }

            if(showShimmer.not()) {
                openFeed()
            }
        }
        ConfigCall.primaryConfigDataLD.observe(this) {
            if (it?.isSuccess == true) {
                if (it.shouldRefetchConfig && refetchLocationChangeConfigCount < MAX_CONFIG_LOCATION_CHANGE_RETRY_COUNT) {
                    saveLatLonInPreferences(
                        previousLatLon.latitude.toString(),
                        previousLatLon.longitude.toString()
                    )
                    fetchConfig(false, null)
                    refetchLocationChangeConfigCount++
                } else {
                    updateCurrentAddress(it)
                }
            } else {
                // todo handle failure
            }
        }
    }

    private fun updateCurrentAddress(config: PrimaryConfigData) {
        val nearestAddresses: List<Address>? = config.nearestAddresses
        val locationInfo: LocationInfo? = config.locationInfo

        // Case when nearby address is autoselected
        if (nearestAddresses?.isNotEmpty() == true) {
            val nearestAddress: Address = nearestAddresses[0]
            LocationHelper.onLocationChanged(nearestAddress)
            AddressUtils.sendAddressToQdSdk(nearestAddress)
        }
        // Case when current location is autoselected
        else if (locationInfo != null) {
            val geocodeAddressResult = locationInfo.geocodeResult?.addressResults.getSafely(0)
            val address = Address(
                lat = LocationHelper.getPreviousLatLng().latitude,
                lon = LocationHelper.getPreviousLatLng().longitude,
                addressLineFirst = geocodeAddressResult?.formattedAddress ?: ""
            )
            LocationHelper.onLocationChanged(address)
            AddressUtils.sendAddressToQdSdk(address)
        }
        // Case when manual location is selected
        else {
            AddressUtils.sendAddressToQdSdk(_curAddress)
        }
    }
    
    private fun saveLatLonInPreferences(lat: String, lon: String) {
        PreferencesManager.putStringNow(CommonLib.SharedPrefsKeys.LATITUDE, lat)
        PreferencesManager.putStringNow(CommonLib.SharedPrefsKeys.LONGITUDE, lon)
    }
    
    private fun fetchConfig(shouldFetchNearestAddress: Boolean, previousLatLon: LatLon?) {
        homeViewModel.fetchPrimaryConfig(shouldFetchNearestAddress, previousLatLon)
        homeViewModel.fetchSecondaryConfig()
    }
    
    fun startActivityLogin(entrySource: LoginEntrySource) {
        this.entrySource = entrySource
        getResultForPhoneVerification.launch(
            Intent(this, ActivityLogin::class.java).apply {
                action = intent.action
                data = intent.data
                putExtra(CommonLib.BundleConstants.SOURCE, entrySource)
            }
        )
    }
    
    private fun addAnimationListeners() {
        binding.lottieSplash.addAnimatorListener(object : Animator.AnimatorListener {
            override fun onAnimationStart(p0: Animator?) {
            }
            
            override fun onAnimationEnd(p0: Animator?) {
                onAnimationFinished()
            }
            
            override fun onAnimationCancel(p0: Animator?) {
                onAnimationFinished()
            }
            
            override fun onAnimationRepeat(p0: Animator?) {
            }
        })
    }

    private fun onAnimationFinished() {
        binding.lottieSplash.visibility = View.GONE
        startNextActivity()
        setUpObservers()
        configureStatusBar(
            QdStatusBarConfig(
                QdStatusBarConfig.StatusBarColorType.LIGHT,
                ResourceUtils.getColor(R.color.GRC9)
            )
        )
        window.navigationBarColor = Color.parseColor(
            String.format(
                "#%06X",
                0xFFFFFF and defaultNavigationBarColor
            )
        )
    }

    private fun startNextActivity() {
        if (!LoginSignUpUtils.isUserLoggedIn()) {
            startActivityLogin(LoginEntrySource.APP_LAUNCH)
        } else if (AddressAndLocationHelper.checkIfLocationAbsent()) {
            openAddressBottomSheet()
        } else {
            openFeed()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when(resultCode) {
            MapActivity.ADDRESS_CHANGED -> {
                _curAddress = data?.extras?.getSerializable(CommonLib.BundleConstants.ADDRESS) as? Address
                fetchConfig(false, null)
            }
        }
    }
    
    private fun openAddressBottomSheet() {
        binding.shimmerBackground.visibility = View.VISIBLE
        LocationSearchFragment().show(supportFragmentManager, "location")
    }
    
    companion object {
        private const val ANIMATION_DURATION = 150L
    }
    
}