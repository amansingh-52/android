package com.grofers.customerapp.ui.aerobar.v2.animation

import android.animation.Animator
import android.animation.ObjectAnimator
import android.view.View
import android.view.animation.AccelerateInterpolator
import com.blinkit.blinkitCommonsKit.utils.ViewUtils.screenWidth
import com.grofers.customerapp.ui.aerobar.v2.helpers.Constants
import com.zomato.commons.helpers.BasePreferencesManager
import timber.log.Timber
import java.util.concurrent.TimeUnit

object AnimationUtil {

	private const val TRANSLATION_X = "translationX"
	private val listOfAnimationsPlaying: MutableList<String> = ArrayList()
	private const val GLOW_SHIMMER_ANIMATION_LEFT_TO_RIGHT_DURATION = 1800
	private const val GLOW_SHIMMER_TRANSLATING_FACTOR = 1.12f
	private var glowEnabled = BasePreferencesManager.getBoolean(Constants.GLOWING_CHOICES_ENABLED, false)
	private val shouldShowOnce = BasePreferencesManager.getBoolean(Constants.GLOWING_CHOICES_SHOW_ONLY_ONCE, false)
	private val glowCoolDown = BasePreferencesManager.getLong(Constants.GLOWING_CHOICES_COOLDOWN, 0)

	var glowRepeatCount = BasePreferencesManager.getInt(Constants.GLOWING_CHOICES_REPEAT_COUNT, 3)

	var glowDelayTimer = BasePreferencesManager.getLong(Constants.GLOWING_CHOICES_INACTIVE_DELAY, 5)

	fun canGlowAnimationBePlayed(cta: String?): Boolean {
		return try {
			val lastTimePlayed = BasePreferencesManager.getLong(cta, 0)
			if (glowEnabled) {
				if (shouldShowOnce) {
					lastTimePlayed == 0L
				} else TimeUnit.MILLISECONDS.toMinutes(System.currentTimeMillis() - lastTimePlayed) >= glowCoolDown
			} else false
		} catch (e: Exception) {
			false
		}
	}

	fun isGlowAnimationPlaying(triggeredTimestamp: Long): Boolean { // This is to see if user can visually see if the animation is playing or not
		return TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis() - triggeredTimestamp) >= glowDelayTimer
	}

	private fun removeFromPipeline(cta: String) {
		try {
			if (listOfAnimationsPlaying.contains(cta)) {
				listOfAnimationsPlaying.remove(cta)
			}
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	fun shimmerAnimation(
		v: View?, count: Int, delayTimer: Long, cta: String
	): ObjectAnimator? {
		return if (v == null || count <= 0 || delayTimer < 0) null else {
			try {
				val endPoint: Float = if (v.rootView.width == 0) {
					screenWidth.toFloat()
				} else {
					v.rootView.width * GLOW_SHIMMER_TRANSLATING_FACTOR
				}
				val translateR = ObjectAnimator.ofFloat(v, TRANSLATION_X, 0f, endPoint)
				translateR.duration = GLOW_SHIMMER_ANIMATION_LEFT_TO_RIGHT_DURATION.toLong()
				translateR.interpolator = AccelerateInterpolator()
				translateR.repeatCount = count - 1
				translateR.startDelay = TimeUnit.SECONDS.toMillis(delayTimer)
				if (!listOfAnimationsPlaying.contains(cta)) {
					listOfAnimationsPlaying.add(cta)
				}
				translateR.addListener(object: Animator.AnimatorListener {
					override fun onAnimationStart(animation: Animator) {
						v.visibility = View.VISIBLE
						translateR.startDelay = 0
						if (listOfAnimationsPlaying.contains(cta)) {
							listOfAnimationsPlaying.remove(cta)
							BasePreferencesManager.putLong(cta, System.currentTimeMillis())
						}
					}

					override fun onAnimationEnd(animation: Animator) {
						v.visibility = View.GONE
					}

					override fun onAnimationCancel(animation: Animator) {
						v.visibility = View.GONE
					}

					override fun onAnimationRepeat(animation: Animator) {}
				})
				translateR.start()
				translateR
			} catch (e: Exception) {
				null
			}
		}
	}

	fun onGlowCtaTapped(animator: ObjectAnimator?, cta: String) {
		try {
			BasePreferencesManager.putLong(
				cta, System.currentTimeMillis()
			)
			removeFromPipeline(cta)
			animator?.cancel()
		} catch (e: Exception) {
			Timber.e(e)
		}
	}
}
