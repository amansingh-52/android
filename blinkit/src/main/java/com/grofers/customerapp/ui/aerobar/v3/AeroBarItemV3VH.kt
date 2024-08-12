package com.grofers.customerapp.ui.aerobar.v3

import android.view.View
import androidx.core.view.isVisible
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsConstants
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsEvent
import com.blinkit.blinkitCommonsKit.tracking.Constants
import com.blinkit.blinkitCommonsKit.ui.animation.AnimationType
import com.blinkit.blinkitCommonsKit.ui.customviews.feedbackRatingBar.FeedbackRatingBar.OnRatingChangeListener
import com.blinkit.blinkitCommonsKit.ui.customviews.feedbackRatingBar.FeedbackRatingBarData
import com.blinkit.blinkitCommonsKit.utils.extensions.getAnimationStateListenerV2
import com.blinkit.blinkitCommonsKit.utils.extensions.getDimenRes
import com.blinkit.blinkitCommonsKit.utils.extensions.visibleIf
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants.Key.Global
import com.grofers.customerapp.R
import com.grofers.customerapp.common.EventConstants.Key
import com.grofers.customerapp.common.EventConstants.Value
import com.grofers.customerapp.databinding.LayoutAerobarItemV3Binding
import com.grofers.customerapp.ui.aerobar.v2.models.AeroBarData
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.image.AnimationData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.setIconData
import com.zomato.ui.atomiclib.utils.setRoundedRectangleBackgroundDrawableWithStroke
import com.zomato.ui.atomiclib.utils.setTextDataWithMarkdown
import com.zomato.ui.lib.data.media.Media

class AeroBarItemV3VH(rootView: View) {

	private val binding by lazy { LayoutAerobarItemV3Binding.bind(rootView) }
	private var currentData: AeroBarData? = null

	init {
		binding.root.stateListAnimator = AnimationType.ALPHA_EFFECT.getAnimationStateListenerV2(rootView.context)
		setupIcon()
		setupButton()
		setClickListeners()
	}

	private fun setupButton() = with(binding.button) {
		stateListAnimator = AnimationType.ALPHA_EFFECT.getAnimationStateListenerV2(context)
		setTextViewType(ZTextViewType.MEDIUM_100)
		setRoundedRectangleBackgroundDrawableWithStroke(
			this,
			ResourceUtils.getColor(R.color.sushi_white),
			ResourceUtils.getDimensionPixelOffset(R.dimen.sushi_spacing_mini).toFloat(),
			ResourceUtils.getColor(R.color.sushi_grey_200),
			ResourceUtils.getDimensionPixelSize(R.dimen.sushi_spacing_pico)
		)
	}

	private fun setClickListeners() {
		binding.root.setOnClickListener {
			if (currentData?.isCompleteAeroBarTappable != false && currentData?.aeroBarClickListener != null) {
				currentData?.aeroBarClickListener?.onAeroBarClick(currentData)
				trackAerobarClicked(currentData, Value.BODY)
			}
		}

		binding.button.setOnClickListener {
			currentData?.leftActionText?.takeIf { it.isNotEmpty() }?.let {
				currentData?.aeroBarClickListener?.onAeroBarLeftActionClick(currentData)
			} ?: run {
				currentData?.aeroBarClickListener?.onAeroBarRightActionClick(currentData)
			}
			trackAerobarClicked(currentData, Value.CTA1)
		}

		binding.crossIcon.setOnClickListener {
			currentData?.aeroBarClickListener?.onAeroBarRightActionClick(currentData)
			trackAerobarClicked(currentData, Value.CTA2)
		}

		binding.ratingBar.setOnRatingChangeListener(object: OnRatingChangeListener {
			override fun onRatingChanged(newRating: Int, x: Float, y: Float) {
				currentData?.aeroBarClickListener?.onAeroBarRatingClick(currentData, newRating)
				trackAerobarClicked(currentData, Value.RATING_BAR)
			}
		})
	}

	private fun setupIcon() = with(binding.crossIcon) {
		setIconData(IconData(_code = ResourceUtils.getString(R.string.qd_icon_cross)))
		setRoundedRectangleBackgroundDrawableWithStroke(
			this,
			ResourceUtils.getColor(R.color.sushi_white),
			ResourceUtils.getDimensionPixelOffset(R.dimen.sushi_spacing_loose).toFloat(),
			ResourceUtils.getColor(R.color.sushi_grey_200),
			ResourceUtils.getDimensionPixelSize(R.dimen.sushi_spacing_pico)
		)
	}

	fun bind(data: AeroBarData?) {
		currentData = data ?: run {
			binding.root.isVisible = false
			return
		}
		setMedia()
		setTitle()
		setSubtitle()
		setButtonTextAndVisibility()
		setIconVisibility()
		setRatingBarData()
		handleInitActions()
	}

	private fun handleInitActions() {
		currentData?.aeroBarClickListener?.onAeroBarInit(currentData)
	}

	private fun setRatingBarData() {

		binding.ratingBar.visibleIf(currentData?.aerobarRatingData != null)
		binding.ratingBar.setData(FeedbackRatingBarData(
			0,
			currentData?.aerobarRatingData?.ratingBarSize?.getDimenRes() ?: R.dimen.dimen_0,
			currentData?.aerobarRatingData?.starSpacing?.getDimenRes() ?: R.dimen.dimen_0
		).apply {
			starsFilledDrawable =
				ResourceUtils.getDrawable(com.blinkit.blinkitCommonsKit.R.drawable.feedback_rating_star)
			starsBorderDrawable =
				ResourceUtils.getDrawable(com.blinkit.blinkitCommonsKit.R.drawable.feedback_rating_star_outline)
		})
		binding.ratingBar.setVerticalPaddingOnStars(ResourceUtils.getDimensionPixelSize(R.dimen.sushi_spacing_page_side),
			ResourceUtils.getDimensionPixelSize(R.dimen.sushi_spacing_page_side))
	}

	private fun setIconVisibility() {
		binding.crossIcon.isVisible = currentData?.showRightIconAction == true
	}

	private fun setButtonTextAndVisibility() {
		getActiveButtonText().let {
			binding.button.text = it
			binding.button.visibleIf(it.isNullOrBlank().not())
		}
	}

	private fun getActiveButtonText(): String? {
		val leftActionText = currentData?.leftActionText?.takeIf { it.isNotEmpty() }

		val rightActionText = currentData?.rightActionTextData?.text?.takeIf { it.isNotEmpty() }
			?: currentData?.rightActionText?.takeIf { it.isNotEmpty() }

		return leftActionText ?: rightActionText.takeIf { currentData?.showRightIconAction != true }
	}

	private fun setSubtitle() {
		binding.subtitle.setTextDataWithMarkdown(
			ZTextData.create(
				ZTextViewType.MEDIUM_100,
				currentData?.subtitleTextData,
				currentData?.subtitle,
				textColorRes = R.color.sushi_grey_700
			)
		)
	}

	private fun setTitle() {
		binding.title.setTextDataWithMarkdown(
			ZTextData.create(
				ZTextViewType.EXTRABOLD_200, currentData?.titleTextData, currentData?.title
			)
		)
	}

	private fun setMedia() {
		val imageData = currentData?.imageData ?: run { currentData?.imageUrl?.let { ImageData(it, aspectRatio = 1f) } }
		binding.leftMedia.setData(currentData?.lottieUrl?.let {
			Media(Media.MEDIA_TYPE_LOTTIE, AnimationData(it, heightRatio = 1f))
		} ?: imageData?.let {
			Media(Media.MEDIA_TYPE_LOTTIE, imageData)
		})
	}

	private fun trackAerobarClicked(data: AeroBarData?, clickSource: String?) {
		val eventProperties = HashMap<String, Any?>()
		eventProperties[AnalyticsConstants.EVENT_NAME] = AnalyticsEvent.AerobarClicked.event
		eventProperties[Global.AEROBAR_ID] = data?.id ?: AnalyticsDefaultValue.STRING.value
		eventProperties[Constants.CLICK_SOURCE] = clickSource ?: AnalyticsDefaultValue.STRING.value
		eventProperties[Key.Global.ORDER_STATE] = data?.title ?: AnalyticsDefaultValue.STRING.value
		InteractionAnalytics.trackClick(eventProperties)
	}
}
