package com.grofers.customerapp.utils

import android.animation.Animator
import android.content.Context
import android.graphics.Bitmap
import android.view.View
import android.widget.ImageView.ScaleType
import androidx.annotation.StringDef
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.airbnb.lottie.LottieAnimationView
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.tracking.Constants
import com.blinkit.blinkitCommonsKit.tracking.Utils
import com.blinkit.blinkitCommonsKit.utils.extensions.hideStatusAndNavigationBars
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.blinkit.blinkitCommonsKit.utils.extensions.setConstraints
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
import com.grofers.quickdelivery.base.ViewBindingActivity
import com.grofers.quickdelivery.config.response.SecondaryConfigResponse.SplashAdData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.dpToPX
import com.zomato.ui.atomiclib.utils.setLayoutSize
import com.zomato.ui.atomiclib.utils.setTextData
import com.zomato.zimageloader.GlideApp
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

	private var splashListener: SplashListener? = null
	private var isAnimationStarted: Boolean = false
	private var isAnimationEnded: Boolean = false

	private var activeSplashAd: SplashAdData? = null

	private var splashAdBitmap: Bitmap? = null

	fun prefetchActiveSplashAd(applicationContext: Context) {
		ProcessLifecycleOwner.get().lifecycleScope.launch(getCoroutineContext(SplashAdErrorType.LOAD_FAILED)) {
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
			if (file.exists().not()) {
				trackSplashScreenError(SplashAdErrorType.FILE_NOT_PRESENT)
				return@launch
			}

			GlideApp.with(applicationContext).asBitmap().load(file).listener(object: RequestListener<Bitmap> {
				override fun onResourceReady(
					resource: Bitmap,
					model: Any,
					target: Target<Bitmap>,
					dataSource: DataSource,
					isFirstResource: Boolean
				): Boolean {
					splashAdBitmap = resource
					return false
				}

				override fun onLoadFailed(
					e: GlideException?, model: Any?, target: Target<Bitmap>, isFirstResource: Boolean
				): Boolean {
					trackSplashScreenError(SplashAdErrorType.BITMAP_LOAD_ERROR, e)
					return false
				}
			}).submit().get()
		}
	}

	fun startSplash(activity: ViewBindingActivity<*>, binding: LayoutSplashBinding, listener: SplashListener) {
		activity.hideStatusAndNavigationBars()

		this.splashListener = listener

		isAnimationStarted = false
		isAnimationEnded = false

		binding.root.visibility = View.VISIBLE
		safeLet(activeSplashAd, splashAdBitmap) { splashAd, bitmap ->
			when (splashAd.placement) {
				SplashAdData.ImagePlacement.FULLSCREEN -> showFullScreenSplashAd(activity, binding, splashAd, bitmap)
				SplashAdData.ImagePlacement.BOTTOM -> showBottomSplashAd(activity, binding, splashAd, bitmap)
				else -> {
					showDefaultSplash(activity, binding)
					trackSplashScreenError(SplashAdErrorType.IMAGE_PLACEMENT_MISSING)
				}
			}
		} ?: run { showDefaultSplash(activity, binding) }

		activity.lifecycleScope.launch {
			delay(100)
			animationStarted()
			delay(getMaxAnimationDelay())
			animationEnded(activity, binding.lottieSplash)
		}
	}

	fun stopSplash(binding: LayoutSplashBinding, isFeedShown: Boolean) {
		if (!isFeedShown && !isAnimationEnded) {
			splashListener?.onAnimationEnd()
			isAnimationEnded = true
			this.splashListener = null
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
		GlobalScope.launch(getCoroutineContext(SplashAdErrorType.DOWNLOAD_FAILED)) {
			val splashAds = (ads?.filter { it.image?.url.isNullOrEmpty().not() } ?: emptyList()).let {
				if (it.size > MAX_SPLASH_AD_COUNT) it.subList(0, MAX_SPLASH_AD_COUNT) else it
			}

			deleteSplashAdsDirectory()

			if (splashAds.isNotEmpty()) {
				PreferencesManager.putObject(SPLASH_ADS, splashAds)

				splashAds.forEach { ad ->
					ad.image?.url?.let { url ->
						PrefetchMediaHelper.cacheImageToFile(url, url.hashCode().toString(), SPLASH_ADS, true) { e ->
							trackSplashScreenError(SplashAdErrorType.DOWNLOAD_FAILED, e)
						}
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

	private fun addLottieListener(activity: ViewBindingActivity<*>, lottie: LottieAnimationView) {
		lottie.addAnimatorListener(object: Animator.AnimatorListener {
			override fun onAnimationStart(p0: Animator) {
				animationStarted()
			}

			override fun onAnimationEnd(p0: Animator) {
				animationEnded(activity, lottie)
			}

			override fun onAnimationCancel(p0: Animator) {
				animationEnded(activity, lottie)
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

	private fun animationEnded(activity: ViewBindingActivity<*>, lottie: LottieAnimationView) {
		if (!isAnimationEnded) {
			activity.lifecycleScope.launchWhenResumed {
				lottie.removeAllAnimatorListeners()
				splashListener?.onAnimationEnd()
				isAnimationEnded = true
			}
		}
	}

	private fun showDefaultSplash(activity: ViewBindingActivity<*>, binding: LayoutSplashBinding) {
		when (splashType) {
			SplashType.LOTTIE.name -> {
				with(binding.lottieSplash) {
					visibility = View.VISIBLE

					setConstraints { bottomToTopOf = binding.splashBottomImage.id }

					addLottieListener(activity, this)
				}
				binding.blinkitSplashImage.visibility = View.GONE
			}
			else -> {
				with(binding.blinkitSplashImage) {
					visibility = View.VISIBLE

					setConstraints { bottomToTopOf = binding.splashBottomImage.id }

					scaleType = ScaleType.CENTER_INSIDE
					setImageResource(R.drawable.blinkit_splash)
				}
				binding.lottieSplash.visibility = View.GONE
			}
		}
	}

	private fun showFullScreenSplashAd(
		activity: ViewBindingActivity<*>, binding: LayoutSplashBinding, splashAd: SplashAdData, bitmap: Bitmap
	) {
		try {
			with(binding.blinkitSplashImage) {
				visibility = View.VISIBLE

				setConstraints { bottomToBottomOf = ConstraintLayout.LayoutParams.PARENT_ID }

				scaleType = ScaleType.CENTER_CROP
				setImageBitmap(bitmap)
			}

			ImpressionAnalytics.viewShown(splashAd.trackingData?.impressionMap)
		} catch (e: Exception) {
			showDefaultSplash(activity, binding)
			trackSplashScreenError(SplashAdErrorType.LOAD_FAILED, e)
		}
	}

	private fun showBottomSplashAd(
		activity: ViewBindingActivity<*>, binding: LayoutSplashBinding, splashAd: SplashAdData, bitmap: Bitmap
	) {
		showDefaultSplash(activity, binding)

		try {
			with(binding.splashBottomImage) {
				visibility = View.VISIBLE

				setImageBitmap(bitmap)

				val defaultSize = ResourceUtils.getDimensionPixelOffset(R.dimen.size_72)
				setLayoutSize(
					splashAd.image?.width?.dpToPX() ?: defaultSize, splashAd.image?.height?.dpToPX() ?: defaultSize
				)
			}

			binding.splashBottomTitle.setTextData(
				ZTextData.create(ZTextViewType.EXTRABOLD_500, splashAd.title, textColorRes = R.color.sushi_black)
			)

			binding.splashBottomSubtitle.setTextData(
				ZTextData.create(ZTextViewType.MEDIUM_200, splashAd.subtitle, textColorRes = R.color.sushi_grey_900)
			)

			ImpressionAnalytics.viewShown(splashAd.trackingData?.impressionMap)
		} catch (e: Exception) {
			trackSplashScreenError(SplashAdErrorType.LOAD_FAILED, e)
		}
	}

	private fun deleteSplashAdsDirectory() {
		try {
			val directory = File(BlinkitApplication.getApplicationContext().filesDir, SPLASH_ADS)
			if (directory.exists() && getDirectorySize(directory) > SPLASH_ADS_DIRECTORY_MAX_SIZE) {
				directory.deleteRecursively()
			}
		} catch (e: Exception) {
			trackSplashScreenError(SplashAdErrorType.DIRECTORY_DELETE_FAILED, e)
		}
	}

	private fun getDirectorySize(directory: File) = directory.walkTopDown().map { it.length() }.sum()

	private fun trackSplashScreenError(@SplashAdErrorType error: String, throwable: Throwable? = null) {
		Timber.tag(error).e(throwable)
		Utils.trackError(
			eventName = EventConstants.Name.SPLASH_SCREEN_ERROR, map = hashMapOf(
				Constants.ERROR_TYPE to error,
				Constants.ERROR_MESSAGE to throwable?.message,
				Constants.ERROR_CONTEXT to throwable?.stackTraceToString(),
			)
		)
	}

	private fun getCoroutineContext(@SplashAdErrorType error: String) =
		Dispatchers.IO + CoroutineExceptionHandler { _, e -> trackSplashScreenError(error, e) }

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

@StringDef(
	SplashAdErrorType.FILE_NOT_PRESENT,
	SplashAdErrorType.BITMAP_LOAD_ERROR,
	SplashAdErrorType.IMAGE_PLACEMENT_MISSING,
	SplashAdErrorType.LOAD_FAILED,
	SplashAdErrorType.DOWNLOAD_FAILED,
	SplashAdErrorType.DIRECTORY_DELETE_FAILED
)
private annotation class SplashAdErrorType {

	companion object {

		const val FILE_NOT_PRESENT = "AD_FILE_NOT_PRESENT"
		const val BITMAP_LOAD_ERROR = "AD_BITMAP_LOAD_ERROR"
		const val IMAGE_PLACEMENT_MISSING = "AD_IMAGE_PLACEMENT_MISSING"
		const val LOAD_FAILED = "AD_LOAD_FAILED"
		const val DOWNLOAD_FAILED = "AD_DOWNLOAD_FAILED"
		const val DIRECTORY_DELETE_FAILED = "AD_DIRECTORY_DELETE_FAILED"
	}
}
