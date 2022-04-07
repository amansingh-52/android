package com.grofers.customerapp.ui.screens.home

import android.animation.Animator
import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.databinding.ActivityHomeBinding
import com.grofers.customerapp.ui.bottomnavbar.adapters.HomeFragmentStateAdapter
import com.grofers.customerapp.ui.bottomnavbar.interactors.IBottomNavBarInteractor
import com.grofers.customerapp.ui.bottomnavbar.models.BottomNavBarConfigData
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabData
import com.grofers.customerapp.ui.bottomnavbar.tabs.OnTabReselectedListener
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationSearchFragment
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.common.QdStatusBarConfig
import com.grofers.quickdelivery.common.helpers.AddressAndLocationHelper
import com.mindorks.framework.mvvm.ViewModelProviderFactory
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.lib.data.interfaces.TopLevelNavigator
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

@AndroidEntryPoint
class HomeActivity : BaseLocationActivity<ActivityHomeBinding>(), IBottomNavBarInteractor,
    OnTabReselectedListener {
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
                    if (LocationHelper.isLatLonPresent()) {
                        homeViewModel.fetchPrimaryConfig()
                        homeViewModel.fetchSecondaryConfig()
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
    
    override val bindingInflater: (LayoutInflater) -> ActivityHomeBinding
        get() = ActivityHomeBinding::inflate
    
    override fun customStatusBar(): QdStatusBarConfig {
        return QdStatusBarConfig(
            QdStatusBarConfig.StatusBarColorType.LIGHT,
            ResourceUtils.getColor(R.color.GRO3)
        )
    }
    
    override fun setup() {
        setUpViews()
        addAnimationListeners()
//        setUpObservers()
        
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
        
        fetchConfig()
        
        viewPagerAdapter.setItems(
            itemList.mapIndexedNotNull { index, bottomBarConfigData ->
                BottomTabData.getFromNetworkData(index, bottomBarConfigData)
            }
        )
        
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

    fun refreshFeed(){
        homeViewModel.fetchPrimaryConfig()
        homeViewModel.fetchSecondaryConfig()
        homeViewModel.getLocationInfo(
            null,
            PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "0.0"),
            PreferencesManager.get(CommonLib.SharedPrefsKeys.LONGITUDE, "0.0")
        )
        binding.bottomNavBar.selectTab(0)
    }
    
    fun openFeed() {
        binding.shimmerBackground.visibility = View.GONE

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
        homeViewModel.shimmerBgVisibility.observe(this) {
            if (it) {
                binding.shimmerBackground.visibility = View.VISIBLE
            } else {
                binding.shimmerBackground.visibility = View.GONE
                // todo: remove this when config flow is ready
                openFeed()
            }
        }
    }
    
    private fun fetchConfig() {
        homeViewModel.fetchPrimaryConfig()
        homeViewModel.fetchSecondaryConfig()
    }
    
    private fun startActivityLogin() {
        getResultForPhoneVerification.launch(
            Intent(this, ActivityLogin::class.java).apply {
                action = intent.action
                data = intent.data
                putExtra(CommonLib.BundleConstants.SOURCE, "Home")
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

    private fun onAnimationFinished(){
        binding.lottieSplash.visibility = View.GONE
        startNextActivity()
        setUpObservers()
    }
    
    fun startNextActivity() {
        if (!LoginSignUpUtils.isUserLoggedIn()) {
            startActivityLogin()
        } else if (AddressAndLocationHelper.checkIfLocationAbsent()) {
            openAddressBottomSheet()
        } else {
            openFeed()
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