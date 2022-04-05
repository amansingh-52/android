package com.grofers.customerapp.ui.bottomnavbar.adapters

import android.annotation.SuppressLint
import android.util.SparseArray
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabData
import com.grofers.customerapp.ui.bottomnavbar.utils.TabsFragmentProvider

/**
 * Created by sachin on 24/03/22.
 */
class HomeFragmentStateAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity),
    BottomTabData.DataProvider, LifecycleEventObserver, FragmentViewPagerAdapter {
    
    private val bottomTabsData = mutableListOf<BottomTabData>()
    
    private val fragmentsMap: SparseArray<Fragment> by lazy { SparseArray<Fragment>() }
    
    override fun getItemCount(): Int = bottomTabsData.size
    
    override fun getFragmentAt(position: Int): Fragment? = fragmentsMap.get(position)
    
    override fun createFragment(position: Int): Fragment {
        val fragment = TabsFragmentProvider.getFragment(bottomTabsData[position]).apply {
            lifecycle.addObserver(this@HomeFragmentStateAdapter)
        }
        fragmentsMap.put(position, fragment)
        return fragment
    }
    
    override fun getTabData(position: Int): BottomTabData = bottomTabsData[position]
    
    @SuppressLint("NotifyDataSetChanged")
    override fun setItems(items: List<BottomTabData>) {
        fragmentsMap.clear()
        bottomTabsData.apply {
            clear()
            addAll(items)
        }
        notifyDataSetChanged()
    }
    
    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when (event) {
            Lifecycle.Event.ON_DESTROY -> {
                fragmentsMap.indexOfValue(source as? Fragment).takeIf { it > 0 }?.let {
                    fragmentsMap.remove(it)
                }
                source.lifecycle.removeObserver(this)
            }
            else -> {}
        }
    }
}