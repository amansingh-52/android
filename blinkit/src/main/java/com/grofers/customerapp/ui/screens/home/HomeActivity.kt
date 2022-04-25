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
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.core.app.ActivityCompat
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.base.DeeplinkHelper
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.DeviceLocation
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.models.application.PrimaryConfigData
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.common.visibleGoneIf
import com.grofers.customerapp.databinding.ActivityHomeBinding
import com.grofers.customerapp.ui.aerobar.AeroBar
import com.grofers.customerapp.ui.aerobar.AeroBarHelper
import com.grofers.customerapp.ui.aerobar.AeroBarObservable
import com.grofers.customerapp.ui.aerobar.AerobarLayoutListener
import com.grofers.customerapp.ui.bottomnavbar.adapters.HomeFragmentStateAdapter
import com.grofers.customerapp.ui.bottomnavbar.interactors.IBottomNavBarInteractor
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabData
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabIds
import com.grofers.customerapp.ui.bottomnavbar.tabs.OnTabClickedListener
import com.grofers.customerapp.ui.bottomnavbar.tabs.OnTabReselectedListener
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationSearchFragment
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationSelectedListener
import com.grofers.customerapp.ui.screens.address.locationPicker.models.LatLon
import com.grofers.customerapp.ui.screens.address.locationPicker.models.LocationInfo
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.PermissionUtils
import com.grofers.quickdelivery.common.QdStatusBarConfig
import com.grofers.quickdelivery.common.deeplink.PageConstant.ACCOUNT
import com.grofers.quickdelivery.common.deeplink.PageConstant.HOME
import com.grofers.quickdelivery.common.helpers.AddressAndLocationHelper
import com.grofers.quickdelivery.quickDeliveryCrystalPage.viewmodel.CrystalAerobarProvider
import com.mindorks.framework.mvvm.ViewModelProviderFactory
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.helpers.getSafely
import com.zomato.ui.lib.data.interfaces.TopLevelNavigator
import com.zomato.ui.lib.data.tab.PageTypeEnum
import com.zomato.ui.lib.utils.AerobarStateListener
import com.zomato.ui.lib.utils.SubTabToTabsFragmentCommunicator
import com.zomato.ui.lib.utils.getActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber

@AndroidEntryPoint
class HomeActivity : BaseLocationActivity<ActivityHomeBinding>(), IBottomNavBarInteractor,
    OnTabReselectedListener, LocationSelectedListener, AeroBarObservable, SubTabToTabsFragmentCommunicator,
    AerobarStateListener, AerobarLayoutListener  {
    private var _curAddress: Address? = null
    private var locationManager: LocationManager? = null
    private val previousLatLon = LocationHelper.getPreviousLatLng()
    private val MAX_CONFIG_LOCATION_CHANGE_RETRY_COUNT = 1
    private var refetchLocationChangeConfigCount = 0
    private var defaultNavigationBarColor = 0
    private var entrySource: LoginEntrySource? = null
    private var homeTabPosition = 0
    private var isAerobarAvailable = false

    private val homeViewModel by lazy {
        ViewModelProvider(
            this,
            ViewModelProviderFactory(HomeViewModel::class.java) { HomeViewModel(HomeRepository()) }
        ).get(HomeViewModel::class.java)
    }

    private val viewPagerAdapter by lazy { HomeFragmentStateAdapter(this) }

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

    override fun onBackPressed() {
        val currentSelectedTabData = binding.bottomNavBar.getSelectedTabData()
        currentSelectedTabData?.let {
            if (it.position != homeTabPosition && it.tabId != BottomTabIds.HOME_TAB.route) {
                binding.bottomNavBar.selectTab(homeTabPosition)
            } else {
                super.onBackPressed()
            }
        } ?: run { super.onBackPressed() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        defaultNavigationBarColor = window.navigationBarColor
        window.navigationBarColor = ResourceUtils.getColor(R.color.sushi_corn_700)

        if (PermissionUtils.hasPermission(PermissionUtils.REQUEST_LOCATION, this)) {
            locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        }
        CrystalAerobarProvider.registerViewLifecycleOwner(this)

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
        locationManager = getSystemService(LOCATION_SERVICE) as? LocationManager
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


    override fun onResume() {
        super.onResume()
        CrystalAerobarProvider.registerViewLifecycleOwner(this)
        homeViewModel.showAerobarIfPossible(binding.viewPager.currentItem)
    }

    private fun registerReceivers() {
        AeroBar.addAeroBarObservable(this)
    }

    override fun setup() {
        setUpViews()
        addAnimationListeners()
        registerReceivers()

        var shouldFetchNearestAddress = false
        var prevLatLon: LatLon? = null
        if (LocationHelper.isPreviousLatLonPresent() && canFetchDeviceLatLon()) {
            detectLocation(object : DeviceLocation.DeviceLocationResultCallback {
                override fun gotLocation(location: Location?) {
                    super.gotLocation(location)
                    if (location != null) {
                        saveLatLonInPreferences(
                            location.latitude.toString(),
                            location.longitude.toString()
                        )
                        shouldFetchNearestAddress = true
                        prevLatLon = LatLon(
                            previousLatLon.latitude.toString(),
                            previousLatLon.longitude.toString()
                        )
                    }
                    fetchConfig(shouldFetchNearestAddress, prevLatLon)
                }
            }, DeviceLocation.LocationUpdateType.ONE_SHOT)
        } else {
            fetchConfig(shouldFetchNearestAddress, prevLatLon)
        }
    }

    private fun handleDeeplink() {
        intent.dataString?.let {
            DeeplinkHelper().handleDeeplinkActionData(this, it)
        }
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
        binding.bottomNavBar.selectTab(homeTabPosition)
    }

    private fun openFeed() {
        binding.shimmerBackground.visibility = View.GONE

        ConfigCall.getAppPrimaryConfigData?.bottomBarConfig?.let {
            viewPagerAdapter.setItems(it.mapIndexedNotNull { index, bottomBarConfigData ->
                if (bottomBarConfigData.route == BottomTabIds.HOME_TAB.route) {
                    homeTabPosition = index
                }
                BottomTabData.getFromNetworkData(index, bottomBarConfigData)
            })
        }

        binding.bottomNavBar.addOnTabClickedListener(object : OnTabClickedListener {
            override fun onTabClicked(tabData: BottomTabData?) {
                when (tabData?.title) {
                    ACCOUNT -> {
                        homeViewModel.onAeroBarHidden()
                        binding.aerobarContainer.visibility = View.GONE
                        binding.cartStripContainer.visibility = View.GONE
                    }
                    HOME -> {
                        if (isAerobarAvailable) {
                            homeViewModel.onAeroBarShown()
                        }
                        binding.cartStripContainer.visibility = View.VISIBLE
                        binding.aerobarContainer.visibility = View.VISIBLE
                    }
                    else -> {
                        homeViewModel.onAeroBarHidden()
                        binding.cartStripContainer.visibility = View.VISIBLE
                        binding.aerobarContainer.visibility = View.GONE
                    }
                }
            }
        })

        binding.bottomNavBar.setUpWithViewPager(
            binding.viewPager,
            tabAnimationProvider = object : BottomTabData.AnimationProvider {
                override fun shouldShowTabAnimation(tabData: BottomTabData): Boolean {
                    return tabData.animation?.url?.isNotEmpty() ?: false
                }
            },
            isPageSlidingEnabled = false
        )
        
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
        }

        homeViewModel.showAerobarEvent.observe(this, Observer {
            it?.let {
                if (it.first) {
                    AeroBarHelper.showAeroBar(this, it.second,this)
                } else {
                    AeroBarHelper.hideAerobar(this)
                }
            }
        })

        lifecycleScope.launch {
            ConfigCall.getAppConfigRefreshFlow().collectLatest {
                it?.let {
                    redirectToHome(it)
                }
            }
        }

        lifecycleScope.launch {
            AddressUtils.getAppAddressRefreshFlow().collectLatest {
                _curAddress = it.address
                fetchConfig(false, null)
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
        if (canFetchConfig()) {
            homeViewModel.fetchConfigs(shouldFetchNearestAddress, previousLatLon)
        }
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

    private fun redirectToHome(config: PrimaryConfigData) {
        updateCurrentAddress(config)
        openFeed()
        handleDeeplink()
    }

    private fun onAnimationFinished() {
        startNextActivity()
        setUpObservers()
    }

    private fun startNextActivity() {
        when {
            !LoginSignUpUtils.isUserLoggedIn() && PreferencesManager.getBoolean(CommonLib.SharedPrefsKeys.SHOW_ONBOARDING, true) -> {
                startActivityLogin(LoginEntrySource.APP_LAUNCH)
            }
            AddressAndLocationHelper.checkIfLocationAbsent() -> {
                onFeedShown()
                openAddressBottomSheet()
            }
            else -> {
                onFeedShown()
            }
        }
    }

    override fun getContainerIdForAeroBar(): Int {
        return R.id.aerobar_container
    }

    private fun canFetchConfig(): Boolean {
        return LocationHelper.isPreviousLatLonPresent()
    }

    private fun openAddressBottomSheet() {
        binding.shimmerBackground.visibility = View.VISIBLE
        LocationSearchFragment().show(supportFragmentManager, "location")
    }

    private fun onFeedShown() {
        binding.lottieSplash.visibility = View.GONE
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

    companion object {
        private const val ANIMATION_DURATION = 150L
    }

    override fun startFetchingConfig(shouldFetchNearestAddress: Boolean, previousLatLon: LatLon?) {
        fetchConfig(shouldFetchNearestAddress, previousLatLon)
    }

    override fun notifyObservable() {
        if (getActivity()?.isDestroyed == false) {
            homeViewModel.showAerobarIfPossible(binding.viewPager.currentItem, true)
        }
    }

    override fun addViewInSubtabFrameContainer(view: View) {
        val layoutParams =
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        layoutParams.gravity = Gravity.BOTTOM
        layoutParams.bottomMargin =
            ResourceUtils.getDimensionAsInt(com.zomato.ui.lib.R.dimen.dimen_0)
        view.rootView.layoutParams = layoutParams
        binding.cartStripContainer.addView(view)
    }

    override fun getSelectedSubTabPageTypeEnum(): PageTypeEnum? {
        return null
    }

    override fun getSubTabHeight(): Int {
        return 0
    }

    override fun onDestroy() {
        super.onDestroy()
        AeroBar.removeAeroBarObservables(this)
    }

    override fun getAerobarVisibilityLD(): LiveData<Boolean> {
        return homeViewModel.aerobarVisibilityLD
    }

    override fun onAeroBarAboutToBeShown() {
    }

    override fun onAeroBarShown() {
        isAerobarAvailable = true
        homeViewModel.onAeroBarShown()
    }

    override fun onAeroBarHidden() {
        isAerobarAvailable = false
        homeViewModel.onAeroBarHidden()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        onFeedShown()
    }
}