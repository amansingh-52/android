package com.grofers.customerapp.ui.bottomnavbar

import android.content.Context
import android.view.View
import androidx.annotation.StringDef
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.doOnLayout
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.blinkit.analytics.Analytics
import com.blinkit.analytics.jumbo.tables.devlogging.DevLoggingEvent
import com.blinkit.blinkitCommonsKit.base.globalStore.globalState
import com.blinkit.blinkitCommonsKit.base.globalStore.globalStore
import com.blinkit.blinkitCommonsKit.base.tracking.helpers.AnalyticsHelper
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.ui.animation.common.postTranslateY
import com.blinkit.blinkitCommonsKit.utils.extensions.getSerializableObject
import com.blinkit.commonWidgetizedUiKit.R
import com.blinkit.commonWidgetizedUiKit.constants.CwConstants
import com.blinkit.commonWidgetizedUiKit.ui.view.fragment.CwFragment.CwFragmentModel
import com.blinkit.commonWidgetizedUiKit.ui.view.pagelevel.interfaces.ICwPageLevelComponents
import com.grofers.blinkitanalytics.ScreenAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants.Value
import com.grofers.blinkitanalytics.screen.ScreenMeta
import com.grofers.customerapp.base.DeeplinkHelper
import com.grofers.customerapp.ui.bottomnavbar.adapters.HomeTabsFragmentAdapter
import com.grofers.customerapp.ui.bottomnavbar.indicators.BottomNavBarIndicator
import com.grofers.customerapp.ui.bottomnavbar.onboarding.BottomNavigationOnBoardingHandler
import com.grofers.customerapp.ui.bottomnavbar.onboarding.BottomNavigationOnBoardingHandler.BottomNavigationOnBoardingElements
import com.grofers.customerapp.ui.bottomnavbar.onboarding.BottomNavigationOnBoardingHandler.OnBoardingCallback
import com.grofers.customerapp.ui.screens.home.helpers.DegradedModeUtil
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.common.deeplink.isFeedTabsDeeplink
import com.grofers.quickdelivery.common.deeplink.isHomeTabsDeeplink
import com.grofers.quickdelivery.config.response.BottomNavConfigData
import com.grofers.quickdelivery.config.response.BottomTabData
import com.grofers.quickdelivery.service.store.informationStripRuleset.selectors.getInformationRuleSetState
import com.grofers.quickdelivery.service.store.informationStripRuleset.state.InformationStripRulesState
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.helpers.getSafely
import com.zomato.ui.atomiclib.utils.runSafelyFragmentActivity
import com.zomato.ui.lib.data.interfaces.TopLevelNavigator
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference

internal class BottomNavWrapper(
	private val activityWeakRef: WeakReference<FragmentActivity>,
	private val viewPager2: ViewPager2,
	private val bottomNavContainer: ConstraintLayout,
	private val bottomNavView: BottomNavBar,
	private val indicator: BottomNavBarIndicator,
	private val dependedViews: List<View>? = null,
) {

	var currentData: BottomNavConfigData? = null
		private set

	private var currentState: @BottomNavState String = BottomNavState.DEFAULT

	private var defaultTabDeeplink: String? = null

	private var viewPagerItemsSetupJob: CompletableDeferred<Unit>? = null

	private val viewPagerAdapter
		get() = viewPager2.adapter as? HomeTabsFragmentAdapter

	private val activity: FragmentActivity?
		get() = activityWeakRef.get()

	private val communicator
		get() = activity as? IBottomNavWrapperCommunicator

	private val lifecycle: Lifecycle?
		get() = activity?.lifecycle

	private val onBoardingCallback by lazy {
		object: OnBoardingCallback {
			override fun onStart() {
				isOnBoardingActive = true
			}

			override fun onComplete() {
				isOnBoardingActive = false
			}

			override fun selectOnBoardingTab(tabId: String?) {
				bottomNavView.selectTab(currentData?.tabs?.find { it.id == tabId }, animate = isOnBoardingActive)
			}
		}
	}

	private var isOnBoardingActive: Boolean = false
		set(value) {
			field = value
			updateBottomNavShadow(globalState.getInformationRuleSetState(), value)
		}

	private val onBoardingHandler by lazy {
		(activity as? BottomNavigationOnBoardingElements)?.let { onBoardingViews ->
			BottomNavigationOnBoardingHandler(onBoardingViews, onBoardingCallback)
		}
	}

	private val onBottomNavListener = object: IBottomNavUI {
		override fun onTabClicked(context: Context, data: BottomTabData) {
			if (isOnBoardingActive.not()) {
				data.deeplink?.takeIf { data.config?.shouldShowInTab == false }?.let {
					DeeplinkHelper.handleDeeplinkActionData(context, it)
				}
				(viewPagerAdapter?.getFragment(data.id) as? ICwPageLevelComponents)?.let { cwPageLevelComponents ->
					cwPageLevelComponents.executeSafelyOnPageRender {
						(cwPageLevelComponents as? ScreenMeta)?.getScreenAttributesModel()?.let { screenAttributes ->
							ScreenAnalytics.screenVisit(screenAttributes.copy(eventName = AnalyticsEvent.BottomTabVisit.event))
						}
					}
				}
				AnalyticsHelper.trackWidgetClick(data)
			}
		}

		override fun onTabSelected(position: Int, data: BottomTabData, animate: Boolean) {
			activity.runSafelyFragmentActivity {
				if (isOnBoardingActive.not()) viewPager2.setCurrentItem(position, false)

				indicator.updatePosition(position, animate)

				(viewPagerAdapter?.getFragment(data.id) as? ICwPageLevelComponents)?.refreshToolbarConfig()
			}
		}

		override fun onTabReselected(position: Int, data: BottomTabData) {
			activity.runSafelyFragmentActivity {
				(viewPagerAdapter?.getFragment(data.id) as? TopLevelNavigator)?.goToTopLevel()
			}
		}
	}

	private val onPageChangeListener = object: ViewPager2.OnPageChangeCallback() {
		override fun onPageSelected(position: Int) {
			val tabData = currentData?.tabs?.find { it.id == viewPagerAdapter?.getItemData(position)?.id }
			bottomNavView.selectTab(tabData, animate = isOnBoardingActive)
		}
	}

	fun setupWithViewPager(data: BottomNavConfigData?, customFeedDeeplink: String? = null) {
		currentData = data.takeIf { it?.isValidToShow() == true } ?: return

		initViewPagerUI(customFeedDeeplink)
		initBottomNavUI()
		initBottomNavOnBoardingUI()
	}

	fun invalidate() {
		if (currentState == BottomNavState.DEFAULT && currentData == null) return

		hide(animate = false, force = true)
		viewPagerAdapter?.setItems(listOf())
		currentState = BottomNavState.DEFAULT
		bottomNavContainer.visibility = View.GONE
		indicator.postInvalidate()
		currentData = null
	}

	fun getCurrentSelectedTab() = bottomNavView.currentSelectedTab

	fun getCurrentSelectedApiParams(): ApiParams? =
		(viewPager2.currentItem.let { viewPagerAdapter?.getFragment(it) })?.arguments?.getSerializableObject<CwFragmentModel>(
			CwConstants.Bundle.FRAGMENT_DATA
		)?.apiParams

	fun isEnabled() = currentState != BottomNavState.DEFAULT

	fun isShown() = currentState == BottomNavState.SHOWN

	fun show(animate: Boolean = true) {
		show(animate, force = false)
	}

	fun hide(animate: Boolean = true) {
		hide(animate, force = false)
	}

	fun startOnBoardingFlow() {
		onBoardingHandler?.init()
	}

	fun fallbackToDefault() {
		handleDeeplink(defaultTabDeeplink)
	}

	fun handleDeeplink(deeplink: String?): Boolean {
		if (!canHandleDeeplink(deeplink)) {
			return false
		}

		bottomNavView.doOnLayout {
			(currentData?.tabs?.find { it.deeplink == deeplink })?.let {
				show()
				bottomNavView.selectTab(it, animate = false)
			}
		}

		return true
	}

	fun handleDegradedModePostDeeplink(isDeeplinkHandled: Boolean) {
		if (isDeeplinkHandled.not()) {
			initViewPagerItemSetupJob(forceSetup = true)
		}
	}

	fun handleBackPress(): Boolean {
		if (currentData?.isValidToShow() == false) return false

		return getCurrentSelectedTab()?.takeIf { it.deeplink != defaultTabDeeplink }?.let {
			handleDeeplink(defaultTabDeeplink)
		} ?: false
	}

	private fun initViewPagerUI(customFeedDeeplink: String? = null) {
		activity.runSafelyFragmentActivity {
			viewPagerItemsSetupJob = null

			activity?.let { activity ->
				viewPager2.apply {
					isUserInputEnabled = false
					adapter = HomeTabsFragmentAdapter(activity, customFeedDeeplink)
					offscreenPageLimit = currentData?.tabs?.size ?: DEFAULT_TABS_SIZE
					initViewPagerItemSetupJob()

					if (currentData?.isPageSlidingEnabled == true) {
						registerOnPageChangeCallback(onPageChangeListener)
					}
				}
			}
		}
	}

	private fun initBottomNavUI() {
		activity.runSafelyFragmentActivity {
			bottomNavContainer.visibility = View.VISIBLE
			bottomNavView.setData(currentData, onBottomNavListener)

			bottomNavContainer.doOnLayout { view ->
				val selectedTab = currentData?.tabs?.find { it.isSelected == true } ?: currentData?.tabs.getSafely(0)
				defaultTabDeeplink = selectedTab?.deeplink

				view.postDelayed({
					show(animate = false, force = true)
					communicator?.onBottomNavSetupComplete(selectedTab)
				}, 100)
			}
		}
	}

	private fun initViewPagerItemSetupJob(forceSetup: Boolean = false) {
		if (viewPagerItemsSetupJob?.isCompleted == true) return

		viewPagerItemsSetupJob = (viewPagerItemsSetupJob ?: CompletableDeferred()).also { it.start() }

		if (shouldProceedWithoutDegradedMode() || forceSetup) {
			setViewPagerItems()
			return
		}

		Analytics.JUMBO.trackEvent { DevLoggingEvent.newBuilder(Value.BOTTOM_NAV_SETUP_DELAYED).build() }

		//  add observer to setUpFeed on next resume event
		addObserverToSetupViewPagerOnResume()
	}

	private fun setViewPagerItems() {
		if (viewPagerItemsSetupJob?.isCompleted == true) return

		curateTabsForViewPager()?.let { viewPagerAdapter?.setItems(it) }
		communicator?.onBottomNavViewPagerSetupComplete()
		viewPagerItemsSetupJob?.complete(Unit)

		Analytics.JUMBO.trackEvent { DevLoggingEvent.newBuilder(Value.BOTTOM_NAV_SETUP_CALLED).build() }
	}

	private fun initBottomNavOnBoardingUI() {
		onBoardingHandler?.setup()
		activity?.lifecycleScope?.launchWhenResumed {
			globalStore.subscribe { it.getInformationRuleSetState() }.second.collectLatest {
				updateBottomNavShadow(it, isOnBoardingActive)
			}
		}
	}

	private fun updateBottomNavShadow(
		informationStripState: InformationStripRulesState?, isOnBoardingActive: Boolean?
	) {
		val shadow =
			(informationStripState?.isInformationStripVisible == true || informationStripState?.isAeroBarVisible == true || isOnBoardingActive == true).not()
		bottomNavContainer.elevation = ResourceUtils.getDimension(R.dimen.elevation_huge).takeIf { shadow } ?: 0f
	}

	private fun show(animate: Boolean = true, force: Boolean) {
		if (currentState == BottomNavState.SHOWN && !force) return

		activity.runSafelyFragmentActivity {
			currentState = BottomNavState.SHOWN

			bottomNavContainer.postTranslateY(animate, 0F, BOTTOM_NAV_TRANSLATION_DURATION)
			dependedViews?.forEach {
				it.postTranslateY(animate, 0F, BOTTOM_NAV_TRANSLATION_DURATION)
			}

			communicator?.onBottomNavShown(animate)
		}
	}

	private fun hide(animate: Boolean = true, force: Boolean) {
		if (currentState == BottomNavState.HIDDEN && !force) return

		activity.runSafelyFragmentActivity {
			currentState = BottomNavState.HIDDEN
			communicator?.onBottomNavHidden(animate)
			val bottomContainerHeight = bottomNavContainer.height.toFloat()

			bottomContainerHeight.let {
				bottomNavContainer.postTranslateY(
					animate, it, BOTTOM_NAV_TRANSLATION_DURATION
				)
			}

			dependedViews?.forEach {
				bottomContainerHeight.let { height ->
					it.postTranslateY(
						animate, height, BOTTOM_NAV_TRANSLATION_DURATION
					)
				}
			}
		}
	}

	private fun canHandleDeeplink(deeplink: String?): Boolean {
		deeplink ?: return false

		return currentData?.isValidToShow() == true && deeplink.isHomeTabsDeeplink() || deeplink.isFeedTabsDeeplink()
	}

	private fun curateTabsForViewPager(): List<BottomTabData>? {
		return currentData?.tabs?.filter { it.config?.shouldShowInTab == true && !it.deeplink.isNullOrEmpty() }?.map {
			it.copy(config = it.config?.copy(showLoader = it.isSelected?.not()))
		}
	}

	private fun shouldProceedWithoutDegradedMode(): Boolean {
		return canHandleDeeplink(communicator?.getProcessedDeeplink()) || DegradedModeUtil.isDisabled(activity) { communicator?.getProcessedDeeplink() }
	}

	private fun addObserverToSetupViewPagerOnResume() {
		val fallbackJob = activity?.lifecycleScope?.launch {
			delay(DegradedModeUtil.DEGRADED_MODE_FALLBACK_INTERVAL)

			if (lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED) == true) {
				Analytics.JUMBO.trackEvent {
					DevLoggingEvent.newBuilder(Value.BOTTOM_NAV_SETUP_CALLED_FROM_FALLBACK).build()
				}
				setViewPagerItems()
			}
		}

		val observer = object: LifecycleEventObserver {
			override fun onStateChanged(owner: LifecycleOwner, event: Lifecycle.Event) {
				if (event == Lifecycle.Event.ON_RESUME && shouldProceedWithoutDegradedMode()) {
					fallbackJob?.cancel()
					setViewPagerItems()
					lifecycle?.removeObserver(this)
				}
			}
		}

		viewPagerItemsSetupJob?.invokeOnCompletion { lifecycle?.removeObserver(observer) }
		lifecycle?.addObserver(observer)
	}

	@Target(AnnotationTarget.TYPE)
	@StringDef(BottomNavState.SHOWN, BottomNavState.HIDDEN, BottomNavState.DEFAULT)
	@Retention(AnnotationRetention.SOURCE)
	private annotation class BottomNavState {

		companion object {

			const val SHOWN = "SHOWN"
			const val HIDDEN = "HIDDEN"
			const val DEFAULT = "DEFAULT"
		}
	}

	companion object {

		const val BOTTOM_NAV_TRANSLATION_DURATION = 300L
		const val DEFAULT_TABS_SIZE = 4
	}
}
