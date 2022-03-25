package com.grofers.customerapp.ui.component.bottomnavigationbar

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.grofers.customerapp.R
import com.grofers.customerapp.ui.screens.home.TempFragment
import com.grofers.quickdelivery.ui.screens.feed.views.FeedFragment
import com.zomato.ui.atomiclib.init.AtomicUiKit

/**
 * Created by sachin on 24/03/22.
 */
class HomeFragmentStateAdapter(activity: FragmentActivity): FragmentStateAdapter(activity), BottomTabData.Provider {
    override fun getItemCount(): Int {
        return 3
    }

    override fun createFragment(position: Int): Fragment {
        return TempFragment(position)
    }

    override fun getTabData(position: Int): BottomTabData? {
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
    }

    override fun getShowPriorityTab(): Boolean? {
        return false
    }
}