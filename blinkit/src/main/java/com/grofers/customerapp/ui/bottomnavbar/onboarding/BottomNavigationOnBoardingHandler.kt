package com.grofers.customerapp.ui.bottomnavbar.onboarding

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.view.View
import androidx.core.view.isVisible
import com.blinkit.base.core.customviews.textview.BlinkitIconView
import com.blinkit.base.core.extensions.setIconData
import com.blinkit.base.utility.extensions.getNotEmpty
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants.SharedPrefsKeys
import com.blinkit.blinkitCommonsKit.ui.animation.common.CommonAnimationUtil
import com.blinkit.blinkitCommonsKit.ui.customviews.viewstub.image.ZLottieAnimationViewStub
import com.blinkit.blinkitCommonsKit.utils.ColorUtil
import com.grofers.customerapp.R
import com.grofers.customerapp.R.dimen
import com.grofers.customerapp.ui.bottomnavbar.BottomNavBar
import com.grofers.customerapp.ui.bottomnavbar.indicators.BottomNavBarIndicator
import com.grofers.quickdelivery.config.response.OnBoardingConfig
import com.grofers.quickdelivery.config.response.OnBoardingData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.helpers.getSafely
import com.zomato.ui.atomiclib.animation.ZLottieAnimationView
import com.zomato.ui.atomiclib.data.image.AnimationData
import com.zomato.ui.atomiclib.utils.clipTopView

private const val ONBOARDING_INDICATOR_SWITCH_ANIMATION_DURATION = 500L
private const val ONBOARDING_ENTRY_TRANSLATION = 1000F

class BottomNavigationOnBoardingHandler(
	private val onBoardingElements: BottomNavigationOnBoardingElements, private val callback: OnBoardingCallback
) {

	private val onboardingIndicatorConfig
		get() = onBoardingElements.onBoardingConfig?.indicatorConfig

	private val firstOnboardingData
		get() = onBoardingElements.onBoardingConfig?.entryData ?: onBoardingElements.itemsOnBoardingList.getSafely(0)

	private val exitOnboardingData
		get() = onBoardingElements.onBoardingConfig?.exitData

	private var shouldPlayOnBoarding = true

	private var activeOnBoardingData: OnBoardingData? = null
	private var onBoardingIterator: ListIterator<OnBoardingData>? = null

	fun init() {
		shouldPlayOnBoarding = true
		activeOnBoardingData = firstOnboardingData

		val viewedTabs =
			PreferencesManager.getStringSet(SharedPrefsKeys.SHOWN_BOTTOM_NAVIGATION_ONBOARDING_LIST, null) ?: emptySet()
		onBoardingIterator = onBoardingElements.itemsOnBoardingList
			?.filter { item -> viewedTabs.contains(item.id).not() }
			?.getNotEmpty()
			?.listIterator()

		onBoardingIterator?.let {
			callback.onStart()
			setOnBoardingData(firstOnboardingData)
		} ?: callback.onComplete()
	}

	fun setup() {
		onBoardingElements.backdropView?.setOnClickListener { interactionBasedExit() }
		onBoardingElements.crossIconView?.setOnClickListener { interactionBasedExit() }
		onBoardingElements.navigationBar?.context?.let { ctx ->
			onBoardingElements.indicator?.onboardingIndicatorColor = ColorUtil.getColorFromHexOrColorData(
				ctx, onboardingIndicatorConfig?.colorHex, onboardingIndicatorConfig?.color, R.color.splash_color
			)
		}
		onBoardingElements.onBoardingView?.doOnInit { lv ->
			lv.translationY = ONBOARDING_ENTRY_TRANSLATION
			lv.isVisible = false
			clipTopView(lv, ResourceUtils.getDimension(dimen.sushi_spacing_extra), 0)
			lv.progress = 0f
			lv.addLottieOnCompositionLoadedListener {
				if (activeOnBoardingData == firstOnboardingData) {
					openBottomSheet()
				} else {
					playLottieAnimation(lv) {
						if (activeOnBoardingData == exitOnboardingData) hideBottomSheet()
						else onBoardingAnimationStack()
					}
				}
			}
		}
		onBoardingElements.crossIconView?.translationY = ONBOARDING_ENTRY_TRANSLATION
		onBoardingElements.crossIconView?.isVisible = false
		onBoardingElements.backdropView?.isVisible = false
	}

	private fun exit() {
		val newlyShownTabs = mutableSetOf<String>()
		val viewedTabs = (PreferencesManager.getStringSet(SharedPrefsKeys.SHOWN_BOTTOM_NAVIGATION_ONBOARDING_LIST, null)
			?: emptySet()).filterNotNull()
		viewedTabs.let { newlyShownTabs.addAll(it) }
		onBoardingElements.itemsOnBoardingList?.map { it.id }?.let { newlyShownTabs.addAll(it) }
		PreferencesManager.putStringSet(SharedPrefsKeys.SHOWN_BOTTOM_NAVIGATION_ONBOARDING_LIST, newlyShownTabs)
		exitOnboardingData?.let {
			activeOnBoardingData = it
			setOnBoardingData(it)
		} ?: hideBottomSheet()
	}

	private fun interactionBasedExit() {
		if (shouldPlayOnBoarding) {
			exit()
			shouldPlayOnBoarding = false
		}
	}

	private fun openBottomSheet() {
		val listOfEntryAnimations = listOf(getShadowEntryAnimation(), getBackgroundIvEntryAnimation())
		onBoardingElements.navigationBar?.isOnBoardingActive = true
		onBoardingElements.navigationBar?.removeOnBoardingSelection()
		onBoardingElements.indicator?.isOnBoardingActive = true

		CommonAnimationUtil.playTogether(listOfEntryAnimations).apply {
			addListener(object: AnimatorListenerAdapter() {
				override fun onAnimationEnd(animation: Animator) {
					onBoardingElements.onBoardingView?.inflatedView?.let {
						playLottieAnimation(it) {
							onBoardingElements.indicator?.showOnBoardingIndicator()?.start()
							onBoardingAnimationStack()
						}
					}
				}
			})
			start()
		}
	}

	private fun hideBottomSheet() {
		val listOfEntryAnimations = listOfNotNull(
			getBackgroundIvExitAnimation(),
			getShadowExitAnimation(),
			onBoardingElements.indicator?.hideOnBoardingIndicator()
		)
		CommonAnimationUtil.playTogether(listOfEntryAnimations).apply {
			addListener(object: AnimatorListenerAdapter() {
				override fun onAnimationEnd(animation: Animator) {
					shouldPlayOnBoarding = false
					onBoardingElements.navigationBar?.isOnBoardingActive = false
					onBoardingElements.indicator?.isOnBoardingActive = false
					onBoardingIterator = null
					activeOnBoardingData = null
					callback.onComplete()
					callback.selectOnBoardingTab(null)
				}
			})
			start()
		}
	}

	private fun setOnBoardingData(data: OnBoardingData?) {
		this.onBoardingElements.crossIconView?.setIconData(data?.crossIcon)
		this.onBoardingElements.onBoardingView?.setData { lv ->
			setHandlerLottieData(lv, data?.image?.animationData)
		}
	}

	private fun setHandlerLottieData(lottieView: ZLottieAnimationView?, data: AnimationData?) {
		lottieView ?: return
		lottieView.isVisible = true
		when {
			data?.url != null -> lottieView.setAnimationFromUrl(data.url)
			else -> {
				lottieView.visibility = View.GONE
				return
			}
		}
		if (data.heightRatio != 1f) {
			lottieView.post {
				val width = lottieView.measuredWidth
				val height = width / data.heightRatio
				lottieView.layoutParams = lottieView.layoutParams.apply {
					this.height = height.toInt()
				}
			}
		}
	}

	private fun playLottieAnimation(
		lottieView: ZLottieAnimationView?, onComplete: () -> Unit
	) {
		lottieView ?: return
		lottieView.apply {
			if (progress != 1f) {
				cancelAnimation()
			}
			progress = 0f
			removeAllAnimatorListeners()
			addAnimatorListener(object: AnimatorListenerAdapter() {
				override fun onAnimationEnd(animation: Animator) {
					onComplete()
				}
			})
			playAnimation()
		}
	}

	private fun getShadowEntryAnimation(): Animator = ValueAnimator.ofFloat(0f, 1f).apply {
		addUpdateListener {
			val newAlpha = it.animatedValue as Float
			onBoardingElements.backdropView?.alpha = newAlpha
		}
		addListener(object: AnimatorListenerAdapter() {
			override fun onAnimationStart(animation: Animator) {
				super.onAnimationStart(animation)
				onBoardingElements.backdropView?.alpha = 0f
				onBoardingElements.backdropView?.isVisible = true
			}
		})
		duration = ONBOARDING_INDICATOR_SWITCH_ANIMATION_DURATION
	}

	private fun getBackgroundIvEntryAnimation(): Animator = ValueAnimator.ofFloat(1000f, 0f).apply {
		addListener(object: AnimatorListenerAdapter() {
			override fun onAnimationStart(animation: Animator) {
				super.onAnimationStart(animation)
				onBoardingElements.onBoardingView?.isVisible = true
				onBoardingElements.crossIconView?.isVisible = true
				onBoardingElements.onBoardingView?.inflatedView?.translationY = ONBOARDING_ENTRY_TRANSLATION
				onBoardingElements.crossIconView?.translationY = ONBOARDING_ENTRY_TRANSLATION
			}
		})
		addUpdateListener {
			val translation = it.animatedValue as Float
			onBoardingElements.onBoardingView?.inflatedView?.translationY = translation
			onBoardingElements.crossIconView?.translationY = translation
		}
		duration = ONBOARDING_INDICATOR_SWITCH_ANIMATION_DURATION
	}

	private fun getBackgroundIvExitAnimation(): Animator = ValueAnimator.ofFloat(0f, 1000f).apply {
		addListener(object: AnimatorListenerAdapter() {
			override fun onAnimationEnd(animation: Animator) {
				onBoardingElements.onBoardingView?.inflatedView?.translationY = 1000f
				onBoardingElements.crossIconView?.translationY = 1000f
				onBoardingElements.onBoardingView?.isVisible = false
				onBoardingElements.crossIconView?.isVisible = false
			}
		})
		addUpdateListener {
			val translation = it.animatedValue as Float
			onBoardingElements.onBoardingView?.inflatedView?.translationY = translation
			onBoardingElements.crossIconView?.translationY = translation
		}
		duration = ONBOARDING_INDICATOR_SWITCH_ANIMATION_DURATION
	}

	private fun getShadowExitAnimation(): Animator = ValueAnimator.ofFloat(1f, 0f).apply {
		addListener(object: AnimatorListenerAdapter() {
			override fun onAnimationEnd(animation: Animator) {
				onBoardingElements.backdropView?.isVisible = false
			}
		})
		addUpdateListener {
			val newAlpha = it.animatedValue as Float
			onBoardingElements.backdropView?.alpha = newAlpha
		}
		duration = ONBOARDING_INDICATOR_SWITCH_ANIMATION_DURATION
	}

	private fun onBoardingAnimationStack() {
		onBoardingIterator?.let {
			if (shouldPlayOnBoarding) {
				if (it.hasNext()) {
					activeOnBoardingData = it.next()
					activeOnBoardingData?.let { data ->
						callback.selectOnBoardingTab(data.id)
						this.onBoardingElements.crossIconView?.setIconData(data.crossIcon)
						setOnBoardingData(activeOnBoardingData)
					}
				} else {
					exit()
				}
			}
		}
	}

	interface BottomNavigationOnBoardingElements {

		val crossIconView: BlinkitIconView?
		val onBoardingView: ZLottieAnimationViewStub?
		val backdropView: View?
		val onBoardingConfig: OnBoardingConfig?
		val itemsOnBoardingList: List<OnBoardingData>?

		val indicator: BottomNavBarIndicator?

		val navigationBar: BottomNavBar?
	}

	interface OnBoardingCallback {

		fun onStart()

		fun onComplete()

		fun selectOnBoardingTab(tabId: String?)
	}
}

