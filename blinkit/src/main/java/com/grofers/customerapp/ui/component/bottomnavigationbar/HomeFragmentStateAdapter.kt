package com.grofers.customerapp.ui.component.bottomnavigationbar

import android.util.SparseArray
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.viewpager2.adapter.FragmentStateAdapter

/**
 * Created by sachin on 24/03/22.
 */
class HomeFragmentStateAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity),
    BottomTabData.Provider, LifecycleEventObserver, FragmentViewPagerAdapter {
    private val bottomTabsData = mutableListOf<BottomTabData>()
    private val fragmentsMap: SparseArray<Fragment> by lazy { SparseArray<Fragment>() }

    override fun getItemCount(): Int {
        return bottomTabsData.size
    }

    override fun getFragmentAt(position: Int): Fragment? = fragmentsMap.get(position)

    override fun createFragment(position: Int): Fragment {
        val fragment = TabFragmentProvider.get(bottomTabsData[position])
        fragment.lifecycle.addObserver(this)
        fragmentsMap.put(position, fragment)
        return fragment
    }

    override fun getTabData(position: Int): BottomTabData {
        return bottomTabsData[position]
        /**
        return BottomTabData(
        position.toString(),
        position.toString(),
        position,
        "grofers"+position,
        null,
        "e893",
        "",
        "ok",
        AtomicUiKit.getColor(com.zomato.sushilib.R.color.sushi_white),
        AtomicUiKit.getColor(com.zomato.sushilib.R.color.sushi_avacado_100),
        "",
        null,
        null
        )
         **/
    }

    override fun getShowPriorityTab(): Boolean? {
        return false
    }

    override fun setItems(items: List<BottomTabData>) {
        bottomTabsData.clear()
        bottomTabsData.addAll(items)
        fragmentsMap.clear()
        notifyDataSetChanged()
    }

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when (event) {
            Lifecycle.Event.ON_DESTROY -> {
                val index = fragmentsMap.indexOfValue(source as? Fragment).takeIf { it > 0 }
                source.lifecycle.removeObserver(this)
                index?.let {
                    fragmentsMap.remove(it)
                }
            }
            else -> {
            }
        }
    }
}
interface FragmentViewPagerAdapter {
    fun getFragmentAt(position: Int): Fragment?
    fun setItems(items: List<BottomTabData>)
}