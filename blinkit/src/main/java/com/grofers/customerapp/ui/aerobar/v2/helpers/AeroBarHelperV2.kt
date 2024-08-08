package com.grofers.customerapp.ui.aerobar.v2.helpers

import android.animation.Animator
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.view.View
import android.widget.FrameLayout
import androidx.core.view.isVisible
import com.blinkit.blinkitCommonsKit.utils.CommonUtils.checkIfActivityIsDestroyed
import com.grofers.customerapp.base.BaseActivity
import com.grofers.customerapp.ui.aerobar.common.AerobarLayoutListener
import com.grofers.customerapp.ui.aerobar.v2.AeroBarV2
import com.grofers.customerapp.ui.aerobar.v2.AeroBarViewHolderV2
import com.grofers.customerapp.ui.aerobar.v2.helpers.AeroBarCoolDownHelper.checkFoRemovalOfAerobarFromStack
import com.grofers.customerapp.ui.aerobar.v2.helpers.AeroBarCoolDownHelper.getValidAerobars
import com.grofers.customerapp.ui.aerobar.v2.helpers.AeroBarCoolDownHelper.putDataForTap
import com.grofers.customerapp.ui.aerobar.v2.interfaces.AeroBarClickListener
import com.grofers.customerapp.ui.aerobar.v2.models.AeroBarApiDataV2
import com.grofers.customerapp.ui.aerobar.v2.models.AeroBarData
import com.grofers.customerapp.ui.aerobar.v2.models.AerobarItem
import com.grofers.quickdelivery.base.action.ActionManager.performAction
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.lib.data.action.DeeplinkActionData

object AeroBarHelperV2 {

	private const val DEFAULT_DELAY = 150L
	private var isVisibilityForceUpdated = false
	var isNonDismissibleAeroBarVisible = false
		private set

	/**
	 * Need helper functions for deeplinks
	 */
	fun showAeroBar(
		activity: BaseActivity<*>, notified: Boolean = false, addDelayTransition: Boolean = true
	) {
		if (checkIfActivityIsDestroyed(activity)) {
			return
		}
		val rootView = getRootView(activity) ?: return
		var aerobarView: View? = findAeroBarFromRootView(activity, rootView)
		if (aerobarView != null && !isVisibilityForceUpdated) {
			aerobarView.visibility = View.VISIBLE
		}
		if (AeroBarV2.shouldShowAeroBar()) {
			if (aerobarView == null) {
				aerobarView = AeroBarV2.getAeroBarView(activity)
				aerobarView.tag = activity.hashCode()
				for (i in 0 until rootView.childCount) {
					if (i != 0) {
						rootView.removeViewAt(i)
					}
				}
				rootView.addView(aerobarView, 1)
			}
			val aeroBarViewHolder = AeroBarViewHolderV2(aerobarView)
			aeroBarViewHolder.bind(
				activity, activity.notShownYet, object: Animator.AnimatorListener {
					override fun onAnimationStart(animation: Animator) {
						fireAeroBarAboutToBeShownCallback(activity, DEFAULT_DELAY)
					}

					override fun onAnimationEnd(animation: Animator) {
						val view = rootView.getChildAt(0)
						if (view != null) {
							val layoutParams = view.layoutParams as FrameLayout.LayoutParams
							layoutParams.setMargins(0, 0, 0, AeroBarV2.aeroBarHeight)
							view.layoutParams = layoutParams
						}
						fireAeroBarCallback(activity, true, 50)
					}

					override fun onAnimationCancel(animation: Animator) {}
					override fun onAnimationRepeat(animation: Animator) {}
				}, notified, addDelayTransition
			)
			if (activity.notShownYet) {
				activity.notShownYet = false
			}
		} else {
			removeAeroBarView(rootView, aerobarView, activity)
			fixMarginForContainerView(rootView)
			fireAeroBarCallback(activity, false, 50)
		}
	}

	fun updateAeroBarVisibility(activity: BaseActivity<*>?, isAeroBarVisible: Boolean?) {
		if (!AeroBarV2.shouldShowAeroBar() || activity == null) {
			return
		}
		getRootView(activity)?.let { rootView ->
			findAeroBarFromRootView(activity, rootView)?.let {
				it.isVisible = isAeroBarVisible ?: true
				isVisibilityForceUpdated = true
			}
		}
	}

	private fun fireAeroBarCallback(activity: BaseActivity<*>, shown: Boolean, delay: Long) {
		Handler(Looper.getMainLooper()).postDelayed({
			if (checkIfActivityIsDestroyed(activity)) return@postDelayed
			if (activity is AerobarLayoutListener) {
				val listener = activity as AerobarLayoutListener
				if (shown) {
					listener.onAeroBarShown()
				} else {
					listener.onAeroBarHidden()
				}
			}
		}, delay)
	}

	private fun fireAeroBarAboutToBeShownCallback(activity: BaseActivity<*>, delay: Long) {
		Handler(Looper.getMainLooper()).postDelayed(Runnable {
			if (checkIfActivityIsDestroyed(activity)) return@Runnable
			if (activity is AerobarLayoutListener) {
				val listener = activity as AerobarLayoutListener
				listener.onAeroBarAboutToBeShown()
			}
		}, delay)
	}

	fun hideAerobar(activity: BaseActivity<*>) {
		val rootView = getRootView(activity) ?: return
		val aerobarView = findAeroBarFromRootView(activity, rootView)
		if (aerobarView != null) {
			removeAeroBarView(rootView, aerobarView, activity)
			fixMarginForContainerView(rootView)
			fireAeroBarCallback(activity, false, 50)
		}
	}

	private fun findAeroBarFromRootView(activity: BaseActivity<*>, rootView: FrameLayout): View? {
		return rootView.findViewWithTag(activity.hashCode())
	}

	private fun getRootView(activity: BaseActivity<*>): FrameLayout? {
		return activity.findViewById(activity.getContainerIdForAeroBar())
	}

	private fun fixMarginForContainerView(rootView: FrameLayout) {
		val view = rootView.getChildAt(0)
		if (view != null) {
			val layoutParams = view.layoutParams as FrameLayout.LayoutParams
			if (layoutParams.bottomMargin != 0) {
				layoutParams.setMargins(0, 0, 0, 0)
				view.layoutParams = layoutParams
			}
		}
	}

	private fun removeAeroBarView(
		rootView: FrameLayout, aerobarView: View?, activity: BaseActivity<*>
	) {
		if (aerobarView != null) {
			rootView.removeView(aerobarView)
			activity.notShownYet = true
			isNonDismissibleAeroBarVisible = false
		}
	}

	fun getAeroBarDataFromApiData(
		aerobarList: ArrayList<AeroBarApiDataV2>?, serverTimestamp: Long
	): ArrayList<AeroBarData?> {
		val dataArrayList = ArrayList<AeroBarData?>()
		aerobarList?.let {
			val combinedValidAeroBarList = mutableListOf<AerobarItem>()
			for ((_, maxToShow, aerobarItems) in aerobarList) {
				val listAfterCheckingMaxShowCount = getValidAerobars(
					aerobarItems, maxToShow
				)
				combinedValidAeroBarList.addAll(listAfterCheckingMaxShowCount)
				for (apiData in listAfterCheckingMaxShowCount) {
					val aeroBarData = AeroBarData(AeroBarData.TYPE_API_DATA)
					aeroBarData.cloneFromAeroBarItemData(apiData)
					aeroBarData.timeStamp = serverTimestamp
					aeroBarData.aeroBarClickListener = object: AeroBarClickListener {
						override fun onAeroBarClick(aeroBarData: AeroBarData?) {
							if (aeroBarData != null) {
								handleAerobarClick(aeroBarData)
								handleAerobarTapCoolDown(aeroBarData)
							}
						}

						private fun handleAerobarTapCoolDown(aeroBarData: AeroBarData) {
							val ignoreMaxCount = aeroBarData.body?.ignoreMaxCount == true
							val ignoreCoolDown = aeroBarData.body?.ignoreOnCoolDown == true
							putDataForTap(
								aeroBarData, ignoreMaxCount, ignoreCoolDown
							)
							apiData.maxShowCount?.tap?.also {
								checkFoRemovalOfAerobarFromStack(
									aeroBarData.body, aeroBarData, it
								)
							} ?: run {
								checkFoRemovalOfAerobarFromStack(
									aeroBarData.body, aeroBarData, null
								)
							}
						}

						override fun onAeroBarRatingClick(aeroBarData: AeroBarData?, rating: Int) {
							aeroBarData?.deeplink?.let {
								fireDeeplinkFromAeroBar("$it&rating=$rating")
								handleAerobarTapCoolDown(aeroBarData)
							}
							aeroBarData?.clickAction?.let { clickAction ->
								aeroBarData.aerobarRatingData?.ratingActionMap?.get(rating)?.forEach { ratingAction ->
									performAction(AeroBarV2.foregroundActivityContext, ratingAction)
								}
								performAction(AeroBarV2.foregroundActivityContext, clickAction)
								handleAerobarTapCoolDown(aeroBarData)
							}
						}

						override fun onAeroBarLeftActionClick(aeroBarData: AeroBarData?) {
							val string = aeroBarData?.leftDeeplink
							if (!TextUtils.isEmpty(string)) {
								fireDeeplinkWithPostbackParams(aeroBarData)
							}
							val ignoreMaxCount = aeroBarData?.cta1?.ignoreMaxCount
							val ignoreCoolDown = aeroBarData?.cta1?.ignoreOnCoolDown
							putDataForTap(
								aeroBarData, ignoreMaxCount, ignoreCoolDown
							)
							apiData.maxShowCount?.tap?.also {
								checkFoRemovalOfAerobarFromStack(
									aeroBarData?.cta1, aeroBarData, it
								)
							} ?: run {
								checkFoRemovalOfAerobarFromStack(
									aeroBarData?.cta1, aeroBarData, null
								)
							}
						}

						override fun onAeroBarRightActionClick(aeroBarData: AeroBarData?) {
							val string = aeroBarData?.rightDeeplink
							val ignoreMaxCount = aeroBarData?.cta2?.ignoreMaxCount == true
							val ignoreCoolDown = aeroBarData?.cta2?.ignoreOnCoolDown == true
							if (!TextUtils.isEmpty(string)) {
								fireDeeplinkWithPostbackParams(aeroBarData)
							}
							putDataForTap(
								aeroBarData, ignoreMaxCount, ignoreCoolDown
							)
							apiData.maxShowCount?.tap?.also {
								checkFoRemovalOfAerobarFromStack(
									aeroBarData?.cta2, aeroBarData, apiData.maxShowCount.tap
								)
							} ?: run {
								checkFoRemovalOfAerobarFromStack(
									aeroBarData?.cta2, aeroBarData, null
								)
							}
						}

						override fun onAeroBarCompoundActionClick(aeroBarData: AeroBarData?) {
							onAeroBarClick(aeroBarData)
						}

						override fun onAeroBarInit(aeroBarData: AeroBarData?) {
							aeroBarData?.initActions?.forEach {
								performAction(AeroBarV2.foregroundActivityContext, it)
							}
						}
					}
					dataArrayList.add(aeroBarData)
				}
			}
			isNonDismissibleAeroBarVisible = combinedValidAeroBarList.any { aeroBarItem ->
				aeroBarItem.isRightIconAction().not()
			}
		}
		return dataArrayList
	}

	fun handleAerobarClick(aeroBarData: AeroBarData?) {
		fireDeeplinkWithPostbackParams(aeroBarData)
		aeroBarData?.clickAction?.let {
			performAction(AeroBarV2.foregroundActivityContext, it)
		}
	}

	fun fireDeeplinkFromAeroBar(deeplink: String?) {
		val activity = AeroBarV2.foregroundActivityContext
		if (!checkIfActivityIsDestroyed(activity)) {
			performAction(
				activity, ActionItemData(
					ActionItemData.TYPE_DEEPLINK,
					DeeplinkActionData(deeplink, null, null, null, null),
					Int.MIN_VALUE,
					null,
					null,
					Int.MAX_VALUE
				)
			)
		}
	}

	private fun fireDeeplinkWithPostbackParamsHelper(aeroBarData: AeroBarData?, deeplink: String?) {
		val activity = AeroBarV2.foregroundActivityContext
		if (!checkIfActivityIsDestroyed(activity)) {
			performAction(
				activity, ActionItemData(
					ActionItemData.TYPE_DEEPLINK, DeeplinkActionData(
						deeplink, aeroBarData?.deeplinkPostBackParams, null, null, null
					), Int.MIN_VALUE, null, null, Int.MAX_VALUE
				)
			)
		}
	}

	fun fireDeeplinkWithPostbackParams(aeroBarData: AeroBarData?) {
		aeroBarData?.deeplink?.let{
			fireDeeplinkWithPostbackParamsHelper(aeroBarData, it)
		}
	}
}
