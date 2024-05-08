package com.grofers.customerapp.utils

import android.animation.Animator
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.view.View
import android.widget.ImageView.ScaleType
import androidx.annotation.StringDef
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.airbnb.lottie.LottieComposition
import com.airbnb.lottie.LottieCompositionFactory
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.tracking.Constants
import com.blinkit.blinkitCommonsKit.tracking.Utils
import com.blinkit.blinkitCommonsKit.utils.extensions.setConstraints
import com.blinkit.droiddex.DroidDex
import com.blinkit.droiddex.constants.PerformanceClass
import com.blinkit.droiddex.constants.PerformanceLevel
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.google.gson.reflect.TypeToken
import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.R
import com.grofers.customerapp.databinding.LayoutSplashBinding
import com.grofers.quickdelivery.base.PrefetchMediaHelper
import com.grofers.quickdelivery.config.response.SecondaryConfigResponse.SplashAdData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.dpToPX
import com.zomato.ui.atomiclib.utils.setLayoutSize
import com.zomato.ui.atomiclib.utils.setTextData
import com.zomato.zimageloader.GlideApp
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.File
import javax.inject.Inject

private const val SPLASH_IMAGE_THRESHOLD = 900L

private const val SPLASH_LOTTIE_SOFT_THRESHOLD = 1500L
private const val SPLASH_LOTTIE_HARD_THRESHOLD = 2500L

private const val SPLASH_ASSET_LOAD_WAITING_TIME = 100L

private const val SPLASH_ADS = "splash_ads"
private const val MAX_SPLASH_AD_COUNT = 5
private const val SPLASH_ADS_DIRECTORY_MAX_SIZE = 8 * 1024 * 1024L

class SplashUtils @Inject constructor(private val remoteConfigUtils: RemoteConfigUtils) {

	private var listener: Listener? = null

	private var isAnimationEnded: Boolean = false

	private var activeSplashAd: SplashAdData? = null

	private var preloadedBitmap: Bitmap? = null
	private var preloadedLottieComposition: LottieComposition? = null

	fun preloadActiveSplashAd(applicationContext: Context) {
		if (shouldDisableSplashAds()) return

		ProcessLifecycleOwner.get().lifecycleScope.launch(
			getCoroutineContext(AdErrorType.PRELOAD_FAILED, Dispatchers.Default)
		) {
			val splashAds = PreferencesManager.getObject(
				SPLASH_ADS, object: TypeToken<List<SplashAdData>?>() {}.type, emptyList<SplashAdData>()
			).filter() ?: return@launch

			val currentTimestamp = System.currentTimeMillis()
			val splashAd = splashAds.firstOrNull { ad ->
				(ad.startTimestamp?.let { it <= currentTimestamp }
					?: false) && (ad.endTimestamp?.let { it >= currentTimestamp } ?: false)
			} ?: return@launch
			activeSplashAd = splashAd

			splashAd.animation?.url?.also { url -> preloadLottie(applicationContext, url) }
				?: splashAd.image?.url?.also { url -> preloadImage(applicationContext, url) }
		}
	}

	fun startSplash(lifecycleScope: LifecycleCoroutineScope, binding: LayoutSplashBinding, listener: Listener) {
		this.listener = listener

		isAnimationEnded = false

		binding.root.visibility = View.VISIBLE

		lifecycleScope.launch {
			var isSplashShown = false
			var splashThreshold = SPLASH_IMAGE_THRESHOLD

			activeSplashAd?.also { splashAd ->
				logForLowCpuOrMemory(splashAd)

				when (splashAd.placement) {
					SplashAdData.Placement.FULLSCREEN -> {
						fun showSplashAd() = preloadedLottieComposition?.let {
							isSplashShown = true
							splashThreshold = SPLASH_LOTTIE_HARD_THRESHOLD
							showFullScreenSplashLottie(lifecycleScope, binding, splashAd, it)
						} ?: preloadedBitmap?.let {
							isSplashShown = true
							showFullScreenSplashImage(binding, splashAd, it)
						}

						showSplashAd() ?: run {
							logPreLoadWaiting(splashAd)
							delay(SPLASH_ASSET_LOAD_WAITING_TIME)

							showSplashAd() ?: logPreLoadFailed(splashAd)

							splashThreshold -= SPLASH_ASSET_LOAD_WAITING_TIME
						}
					}

					SplashAdData.Placement.BOTTOM -> {
						fun showSplashAd() = preloadedBitmap?.let {
							isSplashShown = true
							showBottomSplashAd(binding, splashAd, it)
						}

						showSplashAd() ?: run {
							logPreLoadWaiting(splashAd)
							delay(SPLASH_ASSET_LOAD_WAITING_TIME)

							showSplashAd() ?: logPreLoadFailed(splashAd)

							splashThreshold -= SPLASH_ASSET_LOAD_WAITING_TIME
						}
					}
					else -> trackSplashScreenError(
						AdErrorType.PLACEMENT_MISSING, Throwable("Placement Missing for Splash Ad: $splashAd")
					)
				}
			}
			if (isSplashShown.not()) showDefaultSplash(binding)

			delay(splashThreshold)

			endAnimation(lifecycleScope, binding)
		}
	}

	fun stopSplash(lifecycleScope: LifecycleCoroutineScope, binding: LayoutSplashBinding, isFeedShown: Boolean) {
		if (isFeedShown.not()) endAnimation(lifecycleScope, binding)

		binding.root.visibility = View.GONE

		binding.lottie.cancelAnimation()
		if (binding.lottie.visibility != View.GONE) {
			binding.lottie.visibility = View.GONE
		}

		if (binding.image.visibility != View.GONE) {
			binding.image.visibility = View.GONE
		}
	}

	fun handleSplashAdsData(adsData: List<SplashAdData>? = null) {
		if (shouldDisableSplashAds()) return

		ProcessLifecycleOwner.get().lifecycleScope.launch(getCoroutineContext(AdErrorType.DOWNLOAD_FAILED)) {
			deleteSplashAdsDirectory()

			val newAdsList = adsData.orEmpty() + remoteConfigUtils.getDynamicSplashData().orEmpty()

			val splashAds = newAdsList.filter()?.let {
				if (it.size > MAX_SPLASH_AD_COUNT) it.subList(0, MAX_SPLASH_AD_COUNT) else it
			} ?: run {
				PreferencesManager.remove(SPLASH_ADS)
				return@launch
			}

			PreferencesManager.putObject(SPLASH_ADS, splashAds)

			val lottieUrls = mutableListOf<String>()
			val imageUrls = mutableListOf<String>()

			splashAds.forEach { ad ->
				ad.animation?.url?.also { lottieUrls.add(it) } ?: ad.image?.url?.also { imageUrls.add(it) }
			}

			PrefetchMediaHelper.cacheLottie(lottieUrls)

			imageUrls.forEach { url ->
				PrefetchMediaHelper.cacheImageToFile(url, url.hashCode().toString(), SPLASH_ADS, true) { e ->
					trackSplashScreenError(AdErrorType.DOWNLOAD_FAILED, e)
				}
			}
		}
	}

	private fun endAnimation(lifecycleScope: LifecycleCoroutineScope, binding: LayoutSplashBinding) {
		if (isAnimationEnded.not()) {
			lifecycleScope.launchWhenResumed {
				binding.lottie.removeAllAnimatorListeners()

				listener?.onSplashAnimationEnd()
				listener = null

				isAnimationEnded = true
			}
		}
	}

	private fun showDefaultSplash(binding: LayoutSplashBinding) {
		with(binding.image) {
			visibility = View.VISIBLE

			setConstraints { bottomToTopOf = binding.bottomImage.id }

			scaleType = ScaleType.CENTER_INSIDE
			setImageResource(R.drawable.blinkit_splash)
		}
		binding.lottie.visibility = View.GONE
	}

	private fun showFullScreenSplashImage(binding: LayoutSplashBinding, splashAd: SplashAdData, bitmap: Bitmap) {
		try {
			with(binding.image) {
				visibility = View.VISIBLE

				setConstraints { bottomToBottomOf = ConstraintLayout.LayoutParams.PARENT_ID }

				scaleType = ScaleType.CENTER_CROP

				setImageBitmap(bitmap)
			}
			binding.lottie.visibility = View.GONE

			ImpressionAnalytics.viewShown(splashAd.trackingData?.impressionMap)
		} catch (t: Throwable) {
			showDefaultSplash(binding)
			trackSplashScreenError(AdErrorType.IMAGE_LOAD_FAILED, t)
		}
	}

	private fun showFullScreenSplashLottie(
		lifecycleScope: LifecycleCoroutineScope,
		binding: LayoutSplashBinding,
		splashAd: SplashAdData,
		lottieComposition: LottieComposition
	) {
		try {
			with(binding.lottie) {
				visibility = View.VISIBLE

				addAnimatorListener(object: Animator.AnimatorListener {
					override fun onAnimationStart(animation: Animator) {
						if (duration > SPLASH_LOTTIE_SOFT_THRESHOLD) {
							trackSplashScreenError(
								AdErrorType.LOTTIE_DURATION_EXCEEDED,
								Throwable("Duration Exceeded for URL: ${splashAd.animation?.url}")
							)
						}
					}

					override fun onAnimationEnd(animation: Animator) {
						endAnimation(lifecycleScope, binding)
					}

					override fun onAnimationCancel(animation: Animator) {
						endAnimation(lifecycleScope, binding)
					}

					override fun onAnimationRepeat(animation: Animator) {
					}
				})

				setComposition(lottieComposition)
			}
			binding.image.visibility = View.GONE

			ImpressionAnalytics.viewShown(splashAd.trackingData?.impressionMap)
		} catch (t: Throwable) {
			showDefaultSplash(binding)
			trackSplashScreenError(AdErrorType.LOTTIE_LOAD_FAILED, t)
		}
	}

	private fun showBottomSplashAd(binding: LayoutSplashBinding, splashAd: SplashAdData, bitmap: Bitmap) {
		showDefaultSplash(binding)

		try {
			with(binding.bottomImage) {
				visibility = View.VISIBLE

				setImageBitmap(bitmap)

				val defaultSize = ResourceUtils.getDimensionPixelOffset(R.dimen.size_72)
				setLayoutSize(
					splashAd.image?.width?.dpToPX() ?: defaultSize, splashAd.image?.height?.dpToPX() ?: defaultSize
				)
			}

			binding.bottomTitle.setTextData(
				ZTextData.create(ZTextViewType.EXTRABOLD_500, splashAd.title, textColorRes = R.color.sushi_black)
			)

			binding.bottomSubtitle.setTextData(
				ZTextData.create(ZTextViewType.MEDIUM_200, splashAd.subtitle, textColorRes = R.color.sushi_grey_900)
			)

			ImpressionAnalytics.viewShown(splashAd.trackingData?.impressionMap)
		} catch (t: Throwable) {
			trackSplashScreenError(AdErrorType.BOTTOM_IMAGE_LOAD_FAILED, t)
		}
	}

	private fun List<SplashAdData?>?.filter() = this
		?.filter { it?.image?.url.isNullOrEmpty().not() || it?.animation?.url.isNullOrEmpty().not() }
		?.filterNotNull()
		?.takeIf { it.isNotEmpty() }

	private fun preloadLottie(context: Context, url: String) {
		try {
			preloadedLottieComposition = LottieCompositionFactory.fromUrlSync(context, url).value
		} catch (t: Throwable) {
			Timber.i("Splash Ad Lottie Failed: ${t.message}")
		}
	}

	private fun preloadImage(context: Context, url: String) {
		val file = File("${context.filesDir}/${SPLASH_ADS}/${url.hashCode()}.webp")
		if (file.exists().not()) {
			trackSplashScreenError(AdErrorType.IMAGE_FILE_NOT_PRESENT, Throwable("File not present for: $url"))
			return
		}

		GlideApp.with(context).asBitmap().load(file).listener(object: RequestListener<Bitmap> {
			override fun onResourceReady(
				resource: Bitmap, model: Any, target: Target<Bitmap>, dataSource: DataSource, isFirstResource: Boolean
			): Boolean {
				preloadedBitmap = resource
				return false
			}

			override fun onLoadFailed(
				e: GlideException?, model: Any?, target: Target<Bitmap>, isFirstResource: Boolean
			): Boolean = false
		}).submit().get()
	}

	private fun deleteSplashAdsDirectory() {
		try {
			val directory = File(BlinkitApplication.getApplicationContext().filesDir, SPLASH_ADS)
			if (directory.exists() && getDirectorySize(directory) > SPLASH_ADS_DIRECTORY_MAX_SIZE) {
				directory.deleteRecursively()
			}
		} catch (t: Throwable) {
			trackSplashScreenError(AdErrorType.DIRECTORY_DELETE_FAILED, t)
		}
	}

	private fun getDirectorySize(directory: File) = directory.walkTopDown().map { it.length() }.sum()

	private fun trackSplashScreenError(@AdErrorType error: String, throwable: Throwable) {
		Timber.tag(error).e(throwable)
		Utils.trackError(
			eventName = EventConstants.Name.SPLASH_SCREEN_ERROR, map = hashMapOf(
				Constants.ERROR_TYPE to error,
				Constants.ERROR_MESSAGE to throwable.message,
				Constants.ERROR_CONTEXT to throwable.stackTraceToString(),
			)
		)
	}

	private fun getCoroutineContext(
		@AdErrorType error: String, dispatcher: CoroutineDispatcher = Dispatchers.IO
	) = dispatcher + CoroutineExceptionHandler { _, e -> trackSplashScreenError(error, e) }

	private fun shouldDisableSplashAds() = Build.VERSION.SDK_INT < Build.VERSION_CODES.P

	private fun logForLowCpuOrMemory(splashAd: SplashAdData) {
		if (DroidDex.getPerformanceLevel(PerformanceClass.CPU) == PerformanceLevel.LOW) {
			trackSplashScreenError(
				AdErrorType.MEMORY_OR_CPU_LOW,
				Throwable("CPU Level LOW for ${splashAd.animation?.url ?: splashAd.image?.url}")
			)
		} else if (DroidDex.getPerformanceLevel(PerformanceClass.MEMORY) == PerformanceLevel.LOW) {
			trackSplashScreenError(
				AdErrorType.MEMORY_OR_CPU_LOW,
				Throwable("MEMORY Level LOW for ${splashAd.animation?.url ?: splashAd.image?.url}")
			)
		}
	}

	private fun logPreLoadWaiting(splashAd: SplashAdData) {
		trackSplashScreenError(
			AdErrorType.PRELOAD_WAITING,
			Throwable("PreLoad Waiting for: ${splashAd.animation?.url ?: splashAd.image?.url}")
		)
	}

	private fun logPreLoadFailed(splashAd: SplashAdData) {
		trackSplashScreenError(
			AdErrorType.PRELOAD_NOT_COMPLETED,
			Throwable("PreLoad not completed for: ${splashAd.animation?.url ?: splashAd.image?.url}")
		)
	}

	interface Listener {

		fun onSplashAnimationEnd()
	}

	@StringDef(
		AdErrorType.IMAGE_FILE_NOT_PRESENT,
		AdErrorType.PLACEMENT_MISSING,

		AdErrorType.PRELOAD_FAILED,
		AdErrorType.IMAGE_LOAD_FAILED,
		AdErrorType.LOTTIE_LOAD_FAILED,
		AdErrorType.BOTTOM_IMAGE_LOAD_FAILED,

		AdErrorType.MEMORY_OR_CPU_LOW,
		AdErrorType.PRELOAD_WAITING,
		AdErrorType.PRELOAD_NOT_COMPLETED,

		AdErrorType.LOTTIE_DURATION_EXCEEDED,

		AdErrorType.DIRECTORY_DELETE_FAILED,
		AdErrorType.DOWNLOAD_FAILED,
	)
	private annotation class AdErrorType {

		companion object {

			const val IMAGE_FILE_NOT_PRESENT = "AD_IMAGE_FILE_NOT_PRESENT"
			const val PLACEMENT_MISSING = "AD_PLACEMENT_MISSING"

			const val PRELOAD_FAILED = "AD_PRELOAD_FAILED"
			const val IMAGE_LOAD_FAILED = "AD_IMAGE_LOAD_FAILED"
			const val LOTTIE_LOAD_FAILED = "AD_LOTTIE_LOAD_FAILED"
			const val BOTTOM_IMAGE_LOAD_FAILED = "AD_BOTTOM_IMAGE_LOAD_FAILED"

			const val MEMORY_OR_CPU_LOW = "AD_MEMORY_OR_CPU_LOW"
			const val PRELOAD_WAITING = "AD_PRELOAD_WAITING"
			const val PRELOAD_NOT_COMPLETED = "AD_PRELOAD_NOT_COMPLETED"

			const val LOTTIE_DURATION_EXCEEDED = "AD_LOTTIE_DURATION_EXCEEDED"

			const val DIRECTORY_DELETE_FAILED = "AD_DIRECTORY_DELETE_FAILED"
			const val DOWNLOAD_FAILED = "AD_DOWNLOAD_FAILED"
		}
	}
}
