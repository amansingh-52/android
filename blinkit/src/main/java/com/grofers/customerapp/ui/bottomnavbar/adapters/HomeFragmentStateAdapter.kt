package com.grofers.customerapp.ui.bottomnavbar.adapters

import android.annotation.SuppressLint
import android.util.SparseArray
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabData
import com.grofers.customerapp.ui.bottomnavbar.utils.TabsFragmentProvider
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.base.tracking.transformers.AnalyticsEvent

/**
 * Created by sachin on 24/03/22.
 */
class HomeFragmentStateAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity),
    BottomTabData.DataProvider, FragmentViewPagerAdapter {
    
    private val bottomTabsData = mutableListOf<BottomTabData>()
    
    private val fragmentsMap: SparseArray<Fragment> by lazy { SparseArray<Fragment>() }
    
    override fun getItemCount(): Int = bottomTabsData.size
    
    override fun getFragmentAt(position: Int): Fragment? = fragmentsMap.get(position)
    
    override fun createFragment(position: Int): Fragment {
        val fragment = TabsFragmentProvider.getFragment(bottomTabsData[position])
        fragmentsMap.put(position, fragment)
        return fragment
    }
    
    override fun getTabData(position: Int): BottomTabData? = bottomTabsData.getOrNull(position)
    
    @SuppressLint("NotifyDataSetChanged")
    override fun setItems(items: List<BottomTabData>) {
        bottomTabsData.apply {
            clear()
            addAll(items)
        }
        notifyDataSetChanged()
    }
}