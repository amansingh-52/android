package com.grofers.customerapp.ui.screens.home

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.ui.component.bottomnavigationbar.BottomNavigationBar
import com.grofers.customerapp.ui.component.bottomnavigationbar.BottomTabData
import com.grofers.customerapp.ui.component.bottomnavigationbar.FragmentViewPagerAdapter
import com.grofers.customerapp.ui.component.bottomnavigationbar.HomeFragmentStateAdapter
import com.zomato.ui.atomiclib.init.AtomicUiKit
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeActivity : BaseLocationActivity() {
    private val bottomNavigationBar: BottomNavigationBar by lazy {
        findViewById(R.id.bottom_navigator_bar)
    }
    private val viewPager: ViewPager2 by lazy {
        val viewPager = findViewById<ViewPager2>(R.id.view_pager)
        viewPager.adapter = viewPagerAdapter as FragmentStateAdapter
        viewPager
    }
    private val viewPagerAdapter: FragmentViewPagerAdapter by lazy {
        HomeFragmentStateAdapter(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        AtomicUiKit.initialize(application, null)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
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
        viewPagerAdapter.setItems(
            itemList.mapIndexed { index, bottomBarConfigData ->
                BottomTabData.getFromNetworkData(bottomBarConfigData, index)
            }
        )
        bottomNavigationBar.setupWithViewPager(viewPager)
    }
}

class TempFragment(val position: Int) : Fragment() {

    override fun onResume() {
        super.onResume()
        Log.d("zimati", position.toString())
    }
}