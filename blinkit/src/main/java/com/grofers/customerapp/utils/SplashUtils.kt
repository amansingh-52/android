package com.grofers.customerapp.utils

import android.animation.Animator
import android.content.Context
import android.graphics.Bitmap
import android.view.View
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.blinkit.blinkitCommonsCode.common.models.splash.SplashAdData
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.google.gson.reflect.TypeToken
import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.databinding.LayoutSplashBinding
import com.grofers.quickdelivery.base.PrefetchMediaHelper
import com.grofers.quickdelivery.base.ViewBindingActivity
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.dpToPX
import com.zomato.ui.atomiclib.utils.setLayoutSize
import com.zomato.ui.atomiclib.utils.setTextData
import com.zomato.ui.lib.R
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.File
import javax.inject.Inject

/**
 * Created by shubhamgupta on 07/10/22
 */

class SplashUtils @Inject constructor(private val remoteConfigUtils: RemoteConfigUtils) {

	private val splashType by lazy { remoteConfigUtils.splashType }

	private val exceptionHandler = CoroutineExceptionHandler { _, throwable -> Timber.e(throwable) }

	private var splashListener: SplashListener? = null
	private var isAnimationStarted: Boolean = false
	private var isAnimationEnded: Boolean = false

	private var activeSplashAd: SplashAdData? = null

	private var splashAdBitmap: Bitmap? = null

	fun prefetchActiveSplashAd(applicationContext: Context) {
		ProcessLifecycleOwner.get().lifecycleScope.launch(Dispatchers.IO + exceptionHandler) {
			val splashAds = PreferencesManager.getObject(
				SPLASH_ADS, object: TypeToken<List<SplashAdData>?>() {}.type, emptyList<SplashAdData>()
			).filter { it.image?.url.isNullOrEmpty().not() }

			if (splashAds.isEmpty()) return@launch

			val currentTimestamp = System.currentTimeMillis()
			activeSplashAd = splashAds.firstOrNull { ad ->
				(ad.startTimestamp?.let { it <= currentTimestamp }
					?: false) && (ad.endTimestamp?.let { it >= currentTimestamp } ?: false)
			} ?: return@launch

			val file =
				File("${applicationContext.filesDir}/${SPLASH_ADS}/${activeSplashAd?.image?.url.hashCode()}.webp")
			if (file.exists().not()) return@launch

			Glide.with(applicationContext).asBitmap().load(file).listener(object: RequestListener<Bitmap> {
				override fun onResourceReady(
					resource: Bitmap?,
					model: Any?,
					target: Target<Bitmap>?,
					dataSource: DataSource?,
					isFirstResource: Boolean
				): Boolean {
					splashAdBitmap = resource
					return false
				}

				override fun onLoadFailed(
					e: GlideException?, model: Any?, target: Target<Bitmap>?, isFirstResource: Boolean
				): Boolean {
					return false
				}
			}).submit().get()
		}
	}

	fun startSplash(activity: ViewBindingActivity<*>, binding: LayoutSplashBinding, listener: SplashListener) {
		this.splashListener = listener

		isAnimationStarted = false
		isAnimationEnded = false

		binding.root.visibility = View.VISIBLE
		when (splashType) {
			SplashType.LOTTIE.name -> {
				binding.lottieSplash.visibility = View.VISIBLE
				addLottieListener(binding, activity)
			}
			else -> {
				binding.blinkitSplashImage.visibility = View.VISIBLE
			}
		}

		showSplashAds(binding)

		activity.lifecycleScope.launch {
			delay(100)
			animationStarted()
			delay(getMaxAnimationDelay())
			animationEnded(activity, binding)
		}
	}

	fun stopSplash(binding: LayoutSplashBinding, isFeedShown: Boolean) {
		if (!isFeedShown && !isAnimationEnded) {
			splashListener?.onAnimationEnd()
			isAnimationEnded = true
		}
		binding.root.visibility = View.GONE
		when (splashType) {
			SplashType.LOTTIE.name -> {
				binding.lottieSplash.cancelAnimation()
				binding.lottieSplash.visibility = View.GONE
			}
			else -> {
				binding.blinkitSplashImage.visibility = View.GONE
			}
		}
	}

	fun handleSplashAdsData(ads: List<SplashAdData>? = null) {
		GlobalScope.launch(Dispatchers.IO + exceptionHandler) {
			val splashAds = (ads?.filter { it.image?.url.isNullOrEmpty().not() } ?: emptyList()).let {
				if (it.size > MAX_SPLASH_AD_COUNT) it.subList(0, MAX_SPLASH_AD_COUNT) else it
			}

			deleteSplashAdsDirectory()

			if (splashAds.isNotEmpty()) {
				PreferencesManager.putObject(SPLASH_ADS, splashAds)

				splashAds.forEach { ad ->
					ad.image?.url?.let { url ->
						PrefetchMediaHelper.cacheImageToFile(url, url.hashCode().toString(), SPLASH_ADS, true)
					}
				}
			} else {
				PreferencesManager.remove(SPLASH_ADS)
			}
		}
	}

	private fun getMaxAnimationDelay(): Long = when (splashType) {
		SplashType.LOTTIE.name -> SPLASH_LOTTIE_DELAY
		else -> SPLASH_IMAGE_DELAY
	}

	private fun addLottieListener(binding: LayoutSplashBinding, activity: ViewBindingActivity<*>) {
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

	private fun animationEnded(activity: ViewBindingActivity<*>, binding: LayoutSplashBinding) {
		if (!isAnimationEnded) {
			activity.lifecycleScope.launchWhenResumed {
				binding.lottieSplash.removeAllAnimatorListeners()
				splashListener?.onAnimationEnd()
				isAnimationEnded = true
			}
		}
	}

	private fun showSplashAds(binding: LayoutSplashBinding) {
		if (isAnimationEnded || activeSplashAd == null || splashAdBitmap == null) return

		try {
			binding.splashBottomGroup.visibility = View.VISIBLE

			binding.splashBottomImage.setImageBitmap(splashAdBitmap)
			val defaultSize = ResourceUtils.getDimensionPixelOffset(R.dimen.size_72)
			binding.splashBottomImage.setLayoutSize(
				activeSplashAd?.image?.width?.dpToPX() ?: defaultSize,
				activeSplashAd?.image?.height?.dpToPX() ?: defaultSize
			)

			binding.splashBottomTitle.setTextData(
				ZTextData.create(
					ZTextViewType.EXTRABOLD_500,
					activeSplashAd?.title,
					textColorRes = R.color.sushi_black,
				)
			)
			binding.splashBottomSubtitle.setTextData(
				ZTextData.create(
					ZTextViewType.MEDIUM_200,
					activeSplashAd?.subtitle,
					textColorRes = R.color.sushi_grey_900,
				)
			)

			ImpressionAnalytics.viewShown(activeSplashAd?.trackingData?.impressionMap)
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	private fun deleteSplashAdsDirectory() {
		try {
			BlinkitApplication.applicationContext()?.let { context ->
				val directory = File(context.filesDir, SPLASH_ADS)
				if (directory.exists() && getDirectorySize(directory) > SPLASH_ADS_DIRECTORY_MAX_SIZE) {
					directory.deleteRecursively()
				}
			}
		} catch (e: Exception) {
			Timber.e(e)
		}
	}

	private fun getDirectorySize(directory: File) = directory.walkTopDown().map { it.length() }.sum()

	companion object {

		const val SPLASH_IMAGE_DELAY = 900L
		const val SPLASH_LOTTIE_DELAY = 3500L

		const val SPLASH_ADS = "splash_ads"
		const val MAX_SPLASH_AD_COUNT = 5
		const val SPLASH_ADS_DIRECTORY_MAX_SIZE = 8 * 1024 * 1024L
	}
}

enum class SplashType { IMAGE, LOTTIE
}

interface SplashListener {

	fun onAnimationStart()
	fun onAnimationEnd()
}
