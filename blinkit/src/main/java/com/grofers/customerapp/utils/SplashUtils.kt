package com.grofers.customerapp.utils

import android.animation.Animator
import android.content.Context
import android.net.Uri
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.grofers.customerapp.databinding.ActivityHomeBinding
import com.grofers.quickdelivery.base.ViewBindingActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Created by shubhamgupta on 07/10/22
 */

class SplashUtils @Inject constructor() {

    private var splashListener: SplashListener? = null
    private var isAnimationStarted : Boolean = false
    private var isAnimationEnded : Boolean = false
    fun setSplashListener(splashListener: SplashListener) {
        this.splashListener = splashListener
    }

    fun startSplash(binding: ActivityHomeBinding, activity: ViewBindingActivity<*>) {
        binding.lottieSplash.visibility = View.VISIBLE
        addLottieListener(binding, activity)
        activity.lifecycleScope.launch {
            delay(100)
            animationStarted()
            delay(3500)
            animationEnded(activity, binding)
        }
    }

    private fun addLottieListener(binding: ActivityHomeBinding, activity: ViewBindingActivity<*>) {
        binding.lottieSplash.addAnimatorListener(object : Animator.AnimatorListener {
            override fun onAnimationStart(p0: Animator) {
                animationStarted()
            }

            override fun onAnimationEnd(p0: Animator) {
                animationEnded(activity,binding)
            }

            override fun onAnimationCancel(p0: Animator) {
                animationEnded(activity,binding)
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
        binding.lottieSplash.cancelAnimation()
        binding.lottieSplash.visibility = View.GONE
    }
}

interface SplashListener {
    fun onAnimationStart()
    fun onAnimationEnd()
}