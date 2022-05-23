package com.grofers.customerapp.ui.bottomnavbar

import android.content.Context
import android.content.Intent
import android.database.DataSetObserver
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.View.OnClickListener
import android.widget.LinearLayout
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.common.addIfNotExists
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabData
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabIds
import com.grofers.customerapp.ui.bottomnavbar.tabs.OnTabClickedListener
import com.grofers.customerapp.ui.bottomnavbar.tabs.OnTabReselectedListener
import com.grofers.customerapp.ui.bottomnavbar.tabs.OnTabSelectedListener
import com.grofers.customerapp.ui.bottomnavbar.tabs.OnTabUnSelectedListener
import com.grofers.customerapp.ui.bottomnavbar.tabs.TabView
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.ui.screens.searchListing.views.SearchListingActivity
import com.zomato.ui.atomiclib.utils.activity

/**
 * Created by Karan Gourisaria on 06/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
class BottomNavBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {
    
    private var viewPager: ViewPager2? = null
    private var viewPagerAdapter: FragmentStateAdapter? = null
    
    private var tabDataProvider: BottomTabData.DataProvider? = null
    private var tabAnimationProvider: BottomTabData.AnimationProvider? = null
    
    private val tabClickedListeners = mutableListOf<OnTabClickedListener>()
    private val tabSelectedListeners = mutableListOf<OnTabSelectedListener>()
    private val tabUnSelectedListeners = mutableListOf<OnTabUnSelectedListener>()
    private val tabReSelectedListeners = mutableListOf<OnTabReselectedListener>()
    
    private var selectedPosition = NO_ID
    private var isDrawn = MutableLiveData(false)
    
    init {
        orientation = HORIZONTAL
    }
    
    override fun dispatchDraw(canvas: Canvas?) {
        super.dispatchDraw(canvas)
        if (childCount > 0) {
            isDrawn.value = true
        }
    }
    
    fun setUpWithViewPager(
        viewPager: ViewPager2,
        defaultSelectedTab: Int = 0,
        tabAnimationProvider: BottomTabData.AnimationProvider? = null,
        isPageSlidingEnabled: Boolean = false
    ) {
        this.viewPager = viewPager
        this.tabAnimationProvider = tabAnimationProvider
        
        (viewPager.adapter as? FragmentStateAdapter)?.let { setAdapter(it) }
        
        populateTabData(defaultSelectedTab)
        
        if (isPageSlidingEnabled) {
            viewPager.registerOnPageChangeCallback(OnPageChangeListener())
        }
        
        addOnTabSelectedListener(ViewPagerOnTabSelectedListener())
    }
    
    private fun setAdapter(adapter: FragmentStateAdapter) {
        if (adapter is BottomTabData.DataProvider) {
            viewPagerAdapter = adapter
            tabDataProvider = adapter
        } else {
            throw RuntimeException("Adapter must be an instance of " + BottomTabData.DataProvider::class.java.name)
        }
    }
    
    fun selectTab(position: Int) {
        dispatchTabClickedEvent(position)
        
        // check if tab is reselected
        if (selectedPosition == position) {
            // dispatch tab reselected event
            dispatchTabReselectedEvent(position)
        } else {
            // un-select previous tab
            if (selectedPosition != -1) {
                getChildAt(selectedPosition)?.isSelected = false
                
                dispatchTabUnSelectedEvent(selectedPosition)
            }
            
            // select tab at new position
            getChildAt(position)?.isSelected = true
            
            selectedPosition = position
            
            // dispatch tab selected event
            dispatchTabSelectedEvent(position)
        }
    }
    
    fun getSelectedTabData(): BottomTabData? {
        return tabDataProvider?.getTabData(selectedPosition)
    }
    
    fun populateTabData(newSelectedPosition: Int = 0) {
        removeAllViews()
        
        selectedPosition = -1
        
        val adapterItemCount = viewPagerAdapter?.itemCount
        if (adapterItemCount == null || adapterItemCount == 0) return
        
        for (idx in 0 until adapterItemCount) {
            tabDataProvider?.getTabData(idx)?.let { tabData ->
                addView(TabView(context, tabData, shouldProceedWithLottieAnim(tabData)).apply {
                    tabClickedListener = OnClickListener {
                        if (tabData.tabId == BottomTabIds.SEARCH_TAB.route) {
                            val intent =
                                Intent(context.activity(), SearchListingActivity::class.java)
                            context.startActivity(intent)
                        } else {
                            selectTab(tabData.position)
                        }
                        trackBottomBarClicked(tabData.tabId)
                    }
                })
            }
        }
        
        postDelayed({
                        viewPager?.currentItem?.takeIf { it >= 0 && it < adapterItemCount }?.let {
                            // Sometimes after rendering tabs,we may need to open specific tab. So if it's not a non-zero value, select that tab.
                            val tabIndexForSelection =
                                if (newSelectedPosition < adapterItemCount && newSelectedPosition >= 0) newSelectedPosition else it
                            selectTab(tabIndexForSelection)
                        }
            
                    }, TAB_VIEW_INFLATE_DURATION)
    }

    private fun trackBottomBarClicked(tabName: String?) {
        tabName?.let {
            InteractionAnalytics.trackClick(
                hashMapOf(
                    Pair(Constants.EVENT_NAME, AnalyticsEvent.BottomBarClicked.event),
                    Pair(Constants.ClickSource, tabName)
                )
            )
        }
    }
    
    fun getTabViewAtPosition(position: Int): TabView? {
        return if (position in 0 until childCount) (getChildAt(position) as TabView?) else null
    }
    
    fun addOnTabClickedListener(listener: OnTabClickedListener) {
        tabClickedListeners.addIfNotExists(listener)
    }
    
    fun removeOnTabClickedListener(listener: OnTabClickedListener) {
        tabClickedListeners.remove(listener)
    }
    
    private fun dispatchTabClickedEvent(position: Int) {
        for (listener in tabClickedListeners) {
            listener.onTabClicked(tabDataProvider?.getTabData(position))
        }
    }
    
    fun addOnTabSelectedListener(listener: OnTabSelectedListener) {
        tabSelectedListeners.addIfNotExists(listener)
    }
    
    fun removeOnTabSelectedListener(listener: OnTabSelectedListener) {
        tabSelectedListeners.remove(listener)
    }
    
    private fun dispatchTabSelectedEvent(position: Int) {
        for (listener in tabSelectedListeners) {
            listener.onTabSelected(tabDataProvider?.getTabData(position))
        }
    }
    
    fun addOnTabUnSelectedListener(listener: OnTabUnSelectedListener) {
        tabUnSelectedListeners.addIfNotExists(listener)
    }
    
    fun removeOnTabUnSelectedListener(listener: OnTabUnSelectedListener) {
        tabUnSelectedListeners.remove(listener)
    }
    
    private fun dispatchTabUnSelectedEvent(position: Int) {
        for (listener in tabUnSelectedListeners) {
            listener.onTabUnSelected(tabDataProvider?.getTabData(position))
        }
    }
    
    fun addOnTabReselectedListener(listener: OnTabReselectedListener) {
        tabReSelectedListeners.addIfNotExists(listener)
    }
    
    fun removeOnTabReselectedListener(listener: OnTabReselectedListener) {
        tabReSelectedListeners.remove(listener)
    }
    
    private fun dispatchTabReselectedEvent(position: Int) {
        for (listener in tabReSelectedListeners) {
            listener.onTabReselected(tabDataProvider?.getTabData(position))
        }
    }
    
    fun setIsDrawnListener(lifecycleOwner: LifecycleOwner, listener: () -> Unit) {
        if (isDrawn.value != false) listener.invoke()
        else {
            isDrawn.removeObservers(lifecycleOwner)
            isDrawn.observe(lifecycleOwner, Observer {
                if (it != true) return@Observer
                isDrawn.removeObservers(lifecycleOwner)
                listener.invoke()
            })
        }
    }
    
    /**
     * there can be cases where we want to show lottie view only once.
     * tabAnimationLogicProvider helps in deciding that.
     * @return returns true if we want to show lottie view else false.
     */
    private fun shouldProceedWithLottieAnim(tabData: BottomTabData): Boolean {
        return tabAnimationProvider?.shouldShowTabAnimation(tabData) ?: false
    }
    
    private inner class OnPageChangeListener : ViewPager2.OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            if (position != selectedPosition) {
                selectTab(position)
            }
        }
    }
    
    private inner class ViewPagerOnTabSelectedListener : OnTabSelectedListener {
        override fun onTabSelected(tabData: BottomTabData?) {
            tabData?.position?.let { viewPager?.setCurrentItem(it, false) }
        }
    }
    
    private inner class ViewPagerAdapterObserver : DataSetObserver() {
        override fun onChanged() {
            populateTabData()
        }
        
        override fun onInvalidated() {
            populateTabData()
        }
    }
    
    companion object {
        const val TAB_VIEW_INFLATE_DURATION = 300L
    }
}
