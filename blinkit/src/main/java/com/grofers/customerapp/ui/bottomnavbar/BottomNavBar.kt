package com.grofers.customerapp.ui.bottomnavbar

import android.content.Context
import android.util.AttributeSet
import android.widget.LinearLayout
import androidx.core.view.children
import com.blinkit.blinkitCommonsKit.R
import com.blinkit.blinkitCommonsKit.base.tracking.helpers.AnalyticsHelper
import com.blinkit.blinkitCommonsKit.utils.extensions.performHapticFeedback
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.blinkit.commonWidgetizedUiKit.ui.repository.helper.tracking.TrackingRepoHelper
import com.grofers.customerapp.ui.bottomnavbar.tabs.BottomNavTabView
import com.grofers.quickdelivery.config.response.BottomNavConfigData
import com.grofers.quickdelivery.config.response.BottomTabData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.helpers.getSafely

class BottomNavBar @JvmOverloads constructor(
	context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
): LinearLayout(context, attrs, defStyleAttr) {

	private var tabsConfigData: BottomNavConfigData? = null
	private var bottomNavInterface: IBottomNavUI? = null
	private var onBoardingSelectedTab: BottomTabData? = null
	private var normalSelectedTab: BottomTabData? = null

	var currentSelectedTab: BottomTabData?
		get() = onBoardingSelectedTab?.takeIf { isOnBoardingActive } ?: normalSelectedTab
		private set(value) {
			if (isOnBoardingActive) {
				onBoardingSelectedTab = value
			} else {
				normalSelectedTab = value
			}
		}

	var isOnBoardingActive: Boolean = false
		set(value) {
			field = value
			onBoardingSelectedTab?.isSelected = value
			normalSelectedTab?.isSelected = value.not()
		}

	init {
		orientation = HORIZONTAL

		setPadding(
			ResourceUtils.getDimensionPixelSize(R.dimen.sushi_spacing_macro),
			0,
			ResourceUtils.getDimensionPixelSize(R.dimen.sushi_spacing_macro),
			0
		)
	}

	fun removeOnBoardingSelection() {
		val onBoardingTabViewPosition = getTabPosition(onBoardingSelectedTab?.id) ?: 0
		onBoardingSelectedTab?.isSelected = false
		changeTabSelectionState(onBoardingTabViewPosition, false)
	}

	fun setData(tabsConfigData: BottomNavConfigData?, bottomNavInterface: IBottomNavUI) {
		this.tabsConfigData = tabsConfigData
		this.bottomNavInterface = bottomNavInterface

		setTabsUI()
	}

	private fun setTabsUI() {
		removeAllTabs()

		tabsConfigData?.tabs?.takeIf { it.isNotEmpty() }?.let { tabs ->
			tabs.forEachIndexed { _, data ->
				data.tracking?.let { TrackingRepoHelper.addTracking(data, it) }
				addTabView(data)
			}

			postDelayed({
				val selectedTab =
					tabsConfigData?.tabs?.find { it.isSelected == true } ?: tabsConfigData?.tabs.getSafely(0)
				selectTab(selectedTab, animate = false)
			}, TAB_VIEW_INFLATE_DURATION)
		}
	}

	private fun addTabView(tabData: BottomTabData) {
		val tabView = BottomNavTabView(context)
		tabView.tag = tabData.id
		tabView.setData(tabData)
		tabView.setOnClickListener {
			if (isOnBoardingActive.not()) {
				it.performHapticFeedback()
				selectTab(tabData, isUserClickDriven = true)
			}
		}
		addView(tabView)
		AnalyticsHelper.trackViewImpression(tabData)
	}

	private fun removeAllTabs() {
		removeAllViews()
	}

	fun selectTab(data: BottomTabData?, isUserClickDriven: Boolean = false, animate: Boolean = true) {
		when {
			data == null -> {
				val onBoardingTabViewPosition = getTabPosition(onBoardingSelectedTab?.id) ?: 0
				changeTabSelectionState(onBoardingTabViewPosition, false)

				safeLet(getTabPosition(normalSelectedTab?.id), normalSelectedTab) { position, tabData ->
					bottomNavInterface?.onTabSelected(position, tabData, false)
				}

				val normalTabViewPosition = getTabPosition(normalSelectedTab?.id) ?: 0
				changeTabSelectionState(normalTabViewPosition, true)
			}
			data.config?.shouldShowInTab == false && isUserClickDriven -> {
				bottomNavInterface?.onTabClicked(context, data)
			}
			currentSelectedTab?.id == data.id -> {
				val currentSelectedTabViewPosition = getTabPosition(data.id) ?: 0
				changeTabSelectionState(currentSelectedTabViewPosition, true)
				getTabPosition(data.id)?.let {
					bottomNavInterface?.onTabReselected(it, data)
				}
			}
			else -> {
				val currentSelectedTabViewPosition = getTabPosition(currentSelectedTab?.id) ?: 0
				currentSelectedTab?.isSelected = false
				changeTabSelectionState(currentSelectedTabViewPosition, false)
				currentSelectedTab = null

				tabsConfigData?.tabs?.find { it.id == data.id }?.let { newSelectedTab ->
					val newSelectedTabViewPosition = getTabPosition(newSelectedTab.id) ?: 0
					newSelectedTab.isSelected = true
					changeTabSelectionState(newSelectedTabViewPosition, true)
					bottomNavInterface?.onTabSelected(newSelectedTabViewPosition, newSelectedTab, animate)
					currentSelectedTab = newSelectedTab

					if (isUserClickDriven) {
						bottomNavInterface?.onTabClicked(context, newSelectedTab)
					}
				}
			}
		}
	}

	private fun getTabPosition(tabId: String?): Int? {
		return children.indexOfFirst { (it.tag as? String) == tabId }.takeIf { it >= 0 }
	}

	private fun changeTabSelectionState(position: Int, isSelected: Boolean) {
		if (childCount > position) (getChildAt(position) as? BottomNavTabView)?.isSelected = isSelected
	}

	companion object {

		const val TAB_VIEW_INFLATE_DURATION = 300L
	}
}
