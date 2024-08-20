package com.grofers.customerapp.ui.nitroerroroverlay.nocontentview

import android.content.Context
import android.os.CountDownTimer
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.annotation.StyleRes
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.blinkit.analytics.Analytics
import com.blinkit.analytics.jumbo.tables.error.AppErrorEvent
import com.blinkit.base.core.extensions.setTextData
import com.blinkit.blinkitCommonsKit.utils.DateTimeUtil.getMinuteAndSecondsFromTime
import com.blinkit.blinkitCommonsKit.utils.extensions.prependZeroIfSingleDigit
import com.blinkit.blinkitCommonsKit.utils.helpers.ExponentialThrottleClickListener
import com.grofers.customerapp.R
import com.grofers.customerapp.databinding.BlinkitNoContentViewBinding
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.name
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.models.NoContentViewData
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.init.QuickDeliveryLib
import com.library.zomato.jumbo2.Jumbo
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.ButtonSize
import com.zomato.ui.atomiclib.annotations.ButtonType
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.init.AtomicUiKit
import com.zomato.ui.atomiclib.utils.INVALID_INT
import com.zomato.ui.atomiclib.utils.dpToPX
import com.zomato.ui.atomiclib.utils.rv.ItemViewModelInterface
import com.zomato.ui.atomiclib.utils.setImageData
import com.zomato.ui.atomiclib.utils.setLayoutSize
import com.zomato.ui.atomiclib.utils.setMargin
import com.zomato.ui.atomiclib.utils.setPaddingDimens
import com.zomato.ui.atomiclib.utils.setTextData
import com.zomato.ui.atomiclib.utils.setTextDataWithMarkdown
import timber.log.Timber

/**
 * Created by Karan Gourisaria on 11/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */

private const val NCV_TAG = "NCV"
private const val MIN_CLICK_COUNT_BEFORE_THROTTLE = 2
private const val DEFAULT_MAX_NETWORK_RETRY_THROTTLE = 15000L
private const val DEFAULT_RETRY_RETRY_TIME_MULTIPLIER = 600L

class NoContentView @JvmOverloads constructor(
	context: Context, attrs: AttributeSet? = null, @StyleRes defStyleAttr: Int = 0
): LinearLayout(context, attrs, defStyleAttr), ItemViewModelInterface<NoContentViewData> {

	private val binding = BlinkitNoContentViewBinding.inflate(LayoutInflater.from(context), this, true)

	private var ncvData = NoContentViewData()
	private var previousNcvType: Int? = null
	private val exponentialThrottleClickListener by lazy {
		ExponentialThrottleClickListener(
			minClickCountBeforeThrottle = MIN_CLICK_COUNT_BEFORE_THROTTLE,
			maxThrottleDelay = QuickDeliveryLib.quickDeliverySDKCallback.getRemoteConfigLongValue(RemoteConfigUtils.MAX_NETWORK_RETRY_THROTTLE_DELAY)
				?: DEFAULT_MAX_NETWORK_RETRY_THROTTLE,
			throttleTimeMultiplierFactor = QuickDeliveryLib.quickDeliverySDKCallback.getRemoteConfigLongValue(
				RemoteConfigUtils.NETWORK_RETRY_THROTTLE_TIME_MULTIPLIER
			) ?: DEFAULT_RETRY_RETRY_TIME_MULTIPLIER
		) {}
	}

	init {
		getStuffFromXml(attrs)
	}

	override fun setItem(item_T: NoContentViewData) {
		previousNcvType = ncvData.ncvType
		ncvData = item_T
		populateNoContentViewData()
	}

	fun setSolidButtonClickListener(onButtonClickListener: OnButtonClickListener?) {
		binding.ncvSolidButton.setOnClickListener {
			if (NetworkUtils.isNetworkAvailable(context)) {
				onButtonClickListener?.onClick(it)
			}
		}
	}

	fun setTextButtonClickListener(
		onButtonClickListener: OnButtonClickListener?, ncvType: Int
	) {
		if (ncvType == NoContentViewType.TYPE_SOMETHING_WRONG) {
			exponentialThrottleClickListener.updateProperties {
				if (NetworkUtils.isNetworkAvailable(context)) {
					onButtonClickListener?.onClick(it)
				}
			}
			binding.ncvTextButton.setOnClickListener(exponentialThrottleClickListener)
			exponentialThrottleClickListener.remainingTimeForThrottleCoolDown?.let {
				binding.ncvTextButton.visibility = View.GONE
				getThrottleCoolDownTimer(it).start()
			}
		} else {
			binding.ncvTextButton.setOnClickListener {
				if (NetworkUtils.isNetworkAvailable(context)) {
					onButtonClickListener?.onClick(it)
				}
			}
		}
	}

	fun freeMemory() {
		binding.ncvImage.setImageBitmap(null)
	}

	private fun getStuffFromXml(attrs: AttributeSet?) {
		val styleAttrs = context.theme.obtainStyledAttributes(
			attrs, R.styleable.NoContentView, 0, 0
		)

		ncvData.ncvType = styleAttrs.getInt(
			R.styleable.NoContentView_ncv_type, NoContentViewType.DEFAULT
		)

		ncvData.titleTextId = styleAttrs.getResourceId(R.styleable.NoContentView_title, INVALID_INT)

		ncvData.subtitleTextId = styleAttrs.getResourceId(R.styleable.NoContentView_subtitle, INVALID_INT)

		ncvData.solidButtonTextId = styleAttrs.getResourceId(R.styleable.NoContentView_solid_button, INVALID_INT)

		ncvData.textButtonTextId = styleAttrs.getResourceId(R.styleable.NoContentView_text_button, INVALID_INT)

		styleAttrs.recycle()
	}

	private fun populateNoContentViewData() {

		trackNcvImpression()

		when (ncvData.ncvType) {
			NoContentViewType.TYPE_NO_INTERNET -> {
				ncvData.imageDrawableId = R.drawable.no_internet
				ncvData.titleTextId = R.string.no_internet
				ncvData.subtitleTextId = R.string.emptycases_no_internet
				ncvData.textButtonData = getTextButtonData()
				ncvData.showDebugInfo = true
			}
			NoContentViewType.TYPE_SOMETHING_WRONG -> {
				ncvData.imageDrawableId = R.drawable.server_error
				ncvData.titleTextId = R.string.something_went_wrong
				ncvData.subtitleTextId =
					if (ncvData.ncvType == previousNcvType) R.string.something_went_wrong_retry_subtitle else R.string.something_went_wrong_subtitle
				ncvData.textButtonData = getTextButtonData()
				ncvData.showDebugInfo = true
			}
			NoContentViewType.TYPE_EMPTY_CONTENT -> {
				ncvData.imageDrawableId = R.drawable.empty_not_found
				ncvData.titleTextId = R.string.nothing_here
			}
			NoContentViewType.TYPE_NO_LOCATION -> {
				ncvData.imageDrawableId = R.drawable.emp_location_not_found
				ncvData.titleTextId = R.string.location_not_found
			}
			NoContentViewType.TYPE_NON_SERVICEABLE -> {
				ncvData.imageDrawableId = R.drawable.emp_non_serviceable
				ncvData.titleTextId = R.string.location_not_found
			}
			NoContentViewType.TYPE_EMPTY_ADDRESS -> {
				ncvData.imageDrawableId = R.drawable.no_location_found
				ncvData.titleTextId = R.string.nothing_here
				ncvData.subtitleTextId = R.string.ask_address
				ncvData.solidButtonTextId = R.string.select_loaction
			}
			NoContentViewType.TYPE_EMPTY_FILTER -> {
				ncvData.imageDrawableId = R.drawable.empty_not_found
				ncvData.titleTextId = R.string.no_results_found
				ncvData.subtitleTextId = R.string.try_with_fewer_filters
			}
			NoContentViewType.TYPE_EMPTY_WALLET -> {
				ncvData.imageDrawableId = R.drawable.no_balance
				ncvData.titleTextId = R.string.no_balance
			}
			NoContentViewType.TYPE_NO_IMPORT_ADDRESS -> {
				ncvData.imageDrawableId = R.drawable.no_address_to_import
				ncvData.titleTextId = R.string.youre_set
				ncvData.subtitleTextId = R.string.no_new_address_action_text
			}
			NoContentViewType.TYPE_CUSTOM -> {
				ncvData.imageData ?: run {
					ncvData.imageDrawableId = R.drawable.empty_not_found
				}

				ncvData.titleText ?: run {
					ncvData.titleTextId = R.string.nothing_here
				}
			}
			else -> {
			}
		}

		populateNoContentView()
	}

	private fun populateNoContentView() {
		try {
			ncvData.imageDrawableId?.let {
				binding.ncvImage.apply {
					visibility = VISIBLE
					setImageResource(it)
					setLayoutSize(getImageSize(ncvData.ncvType, ncvData.overlaySizeType))
				}
			} ?: ncvData.imageData?.let {
				binding.ncvImage.apply {
					visibility = VISIBLE
					this.setLayoutSize(
						it.width?.dpToPX() ?: ViewGroup.LayoutParams.WRAP_CONTENT,
						it.height?.dpToPX() ?: ViewGroup.LayoutParams.WRAP_CONTENT
					)
					setImageData(it)
				}
			} ?: run {
				this.setLayoutSize(
					ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
				)
				binding.ncvImage.visibility = GONE
			}

			ncvData.bgColor.let {
				binding.ncvLlContainer.setBackgroundColor(
					it ?: ResourceUtils.getColor(com.zomato.ui.lib.R.color.sushi_white)
				)
			}

			ncvData.titleText?.let {
				binding.ncvTitle.apply {
					visibility = VISIBLE
					setTextData(ZTextData.create(ZTextViewType.SEMIBOLD_500, it))
				}
			} ?: run { binding.ncvTitle.visibility = GONE }

			ncvData.subtitleText?.let {
				binding.ncvSubtitle.apply {
					visibility = VISIBLE
					setTextData(ZTextData.create(ZTextViewType.REGULAR_300, it))
				}
			} ?: run { binding.ncvSubtitle.visibility = GONE }

			ncvData.solidButtonText?.let {
				binding.ncvSolidButton.apply {
					visibility = VISIBLE
					setButtonData(ButtonData().apply {
						text = it
						type = ButtonType.SOLID
						size = ButtonSize.LARGE
						bgColor = ColorData(ColorName.GREEN, VariationType.VARIATION_700)
					})
				}
			} ?: run { binding.ncvSolidButton.visibility = GONE }

			ncvData.textButtonData?.let {
				binding.ncvTextButton.setButtonDataWithVisibility(it)
				binding.ncvTextButton.setPadding(
					ResourceUtils.getDimensionAsInt(R.dimen.dimen_10),
					binding.ncvTextButton.paddingTop,
					ResourceUtils.getDimensionAsInt(R.dimen.dimen_10),
					binding.ncvTextButton.paddingBottom
				)
			} ?: run {
				ncvData.textButtonText?.let {
					binding.ncvTextButton.apply {
						visibility = VISIBLE
						setButtonData(ButtonData().apply {
							text = it
							type = ButtonType.TEXT
							size = ButtonSize.LARGE
							color = ColorData(ColorName.GREEN, VariationType.VARIATION_700)
						})
					}
				} ?: run { binding.ncvTextButton.visibility = GONE }
			}

			setItemSpacing(ncvData.overlaySizeType)
			ncvData.showDebugInfo.takeIf { it }?.let {
				binding.ncvExtraInfo.setTextData(
					ZTextData.create(
						ZTextViewType.SEMIBOLD_500, TextData(
							text = Jumbo.getSessionIdFromPref(),
							font = TextSizeData(FontName.REGULAR, VariationType.VARIATION_50),
							color = ColorData(ColorName.GREY, VariationType.VARIATION_500)
						)
					)
				)
			} ?: run {
				binding.ncvExtraInfo.visibility = View.GONE
			}

		} catch (e: Throwable) {
			Timber.tag(NCV_TAG).e(Throwable("$ncvData", e))
		}
	}

	private fun getTextButtonData() = ButtonData().apply {
		text = AtomicUiKit.getString(R.string.try_again)
		type = ButtonType.OUTLINE
		size = ButtonSize.MEDIUM
		color = ColorData(ColorName.GREEN, VariationType.VARIATION_700)
	}

	private fun getImageSize(ncvType: Int, @OverlaySizeType overlaySizeType: Int?) =
		if ((ncvType == NoContentViewType.TYPE_NO_INTERNET || ncvType == NoContentViewType.TYPE_SOMETHING_WRONG) && overlaySizeType == OverlaySizeType.RECYCLER_VIEW_ITEM) {
			ResourceUtils.getDimensionPixelOffset(R.dimen.size_150)
		} else {
			ResourceUtils.getDimensionPixelOffset(R.dimen.size_244)
		}

	private fun setItemSpacing(@OverlaySizeType overlaySizeType: Int?) {
		if (overlaySizeType == OverlaySizeType.RECYCLER_VIEW_ITEM) {
			binding.ncvTitle.setMargin(marginTop = R.dimen.sushi_spacing_macro)
			binding.ncvLlContainer.setPaddingDimens(
				paddingTopDimen = R.dimen.sushi_spacing_extra, paddingBottomDimen = R.dimen.sushi_spacing_extra
			)
		} else {
			binding.ncvTitle.setMargin(marginTop = R.dimen.qd_margin_20)
			binding.ncvLlContainer.setPaddingDimens(
				paddingTopDimen = R.dimen.sushi_spacing_femto, paddingBottomDimen = R.dimen.sushi_spacing_femto
			)
		}
	}

	private fun trackNcvImpression() {
		if (ncvData.ncvType == NoContentViewType.TYPE_CUSTOM) return

		Analytics.JUMBO.trackEvent {
			AppErrorEvent
				.newBuilder(AppErrorEvent.EventName.NO_CONTENT_VIEWED)
				.setErrorType(ncvData.ncvType.name())
				.setErrorMessage(ncvData.screenType?.errorMessage)
				.setErrorContext(ncvData.screenType?.stackTrace)
				.setPageName(ncvData.screenType?.pageName?.uppercase())
				.setEntityId(ncvData.screenType?.url)
				.build()
		}
	}

	private fun getThrottleCoolDownTimer(counterTime: Long) = object: CountDownTimer(counterTime, 1000L) {
		override fun onTick(millisUntilFinished: Long) {
			binding.root.findViewTreeLifecycleOwner()?.lifecycleScope?.launchWhenStarted {
				val (minutes, seconds) = getMinuteAndSecondsFromTime(millisUntilFinished)
				binding.ncvRetryLaterText.setTextDataWithMarkdown(
					ZTextData.create(
						textData = TextData(
							ResourceUtils.getString(
								R.string.something_went_wrong_retry_cool_down,
								minutes.prependZeroIfSingleDigit(),
								seconds.prependZeroIfSingleDigit()
							),
							font = TextSizeData(FontName.MEDIUM, VariationType.VARIATION_300),
							color = ColorData(ColorName.GREY, VariationType.VARIATION_500),
							isMarkdown = 1
						),
						textViewType = ZTextViewType.SEMIBOLD_400,
						textColorRes = com.blinkit.commonWidgetizedUiKit.R.color.sushi_black
					)
				)
			}
		}

		override fun onFinish() {
			binding.root.findViewTreeLifecycleOwner()?.lifecycleScope?.launchWhenStarted {
				binding.ncvRetryLaterText.visibility = View.GONE
				binding.ncvTextButton.visibility = View.VISIBLE
			}
		}
	}
}
