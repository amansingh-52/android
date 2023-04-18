package com.grofers.customerapp.utils

import android.animation.Animator
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.grofers.customerapp.R
import com.grofers.customerapp.databinding.ActivityHomeBinding
import com.grofers.quickdelivery.base.ViewBindingActivity
import com.zomato.commons.helpers.ResourceUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Created by shubhamgupta on 07/10/22
 */

class SplashUtils @Inject constructor() {

	@Inject
	lateinit var remoteConfigUtils: RemoteConfigUtils

	private val splashType by lazy {
		remoteConfigUtils.splashType
	}

	private var splashListener: SplashListener? = null
	private var isAnimationStarted: Boolean = false
	private var isAnimationEnded: Boolean = false

	fun setSplashListener(splashListener: SplashListener) {
		this.splashListener = splashListener
	}

	fun startSplash(binding: ActivityHomeBinding, activity: ViewBindingActivity<*>) {
		when (splashType) {
			SplashType.IMAGE.name -> {
				binding.clRootContainer.background = ResourceUtils.getDrawable(R.color.splash_color)
				binding.splashImage.visibility = View.VISIBLE
			}
			SplashType.LOTTIE.name -> {
				binding.lottieSplash.visibility = View.VISIBLE
				addLottieListener(binding, activity)
			}
		}
		activity.lifecycleScope.launch {
			delay(100)
			animationStarted()
			delay(getMaxAnimationDelay(splashType))
			animationEnded(activity, binding)
		}
	}

	private fun getMaxAnimationDelay(splashType: String): Long {
		return when (splashType) {
			SplashType.LOTTIE.name -> SPLASH_LOTTIE_DELAY
			else -> SPLASH_IMAGE_DELAY
		}
	}

	private fun addLottieListener(binding: ActivityHomeBinding, activity: ViewBindingActivity<*>) {
		binding.lottieSplash.addAnimatorListener(object: Animator.AnimatorListener {
			override fun onAnimationStart(p0: Animator) {
				animationStarted()
			}

			override fun onAnimationEnd(p0: Animator) {
				animationEnded(activity, binding)
			}

			override fun onAnimationCancel(p0: Animator) {
				animationEnded(activity, binding)
			}

			override fun onAnimationRepeat(p0: Animator) {
			}
		})
	}

	private fun animationStarted() {
		if (!isAnimationStarted) {
			splashListener?.onAnimationStart()
			isAnimationStarted = true
		}
	}

	private fun animationEnded(activity: ViewBindingActivity<*>, binding: ActivityHomeBinding) {
		if (!isAnimationEnded) {
			activity.lifecycleScope.launchWhenResumed {
				binding.lottieSplash.removeAllAnimatorListeners()
				splashListener?.onAnimationEnd()
				isAnimationEnded = true
			}
		}
	}

	fun stopSplash(binding: ActivityHomeBinding, isFeedShown: Boolean) {
		if (!isFeedShown && !isAnimationEnded) {
			splashListener?.onAnimationEnd()
			isAnimationEnded = true
		}
		when (splashType) {
			SplashType.LOTTIE.name -> {
				binding.lottieSplash.cancelAnimation()
				binding.lottieSplash.visibility = View.GONE
			}
			SplashType.IMAGE.name -> {
				binding.clRootContainer.background = ResourceUtils.getDrawable(R.color.white)
				binding.splashImage.visibility = View.GONE
			}
		}
	}

	companion object {

		const val SPLASH_IMAGE_DELAY = 900L
		const val SPLASH_LOTTIE_DELAY = 3500L
	}
}

enum class SplashType { IMAGE, LOTTIE
}

interface SplashListener {

	fun onAnimationStart()
	fun onAnimationEnd()
}
