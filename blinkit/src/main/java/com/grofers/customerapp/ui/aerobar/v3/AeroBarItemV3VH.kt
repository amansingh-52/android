package com.grofers.customerapp.ui.aerobar.v3

import android.view.View
import androidx.core.view.isVisible
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsConstants
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsEvent
import com.blinkit.blinkitCommonsKit.tracking.Constants
import com.blinkit.blinkitCommonsKit.ui.animation.AnimationType
import com.blinkit.blinkitCommonsKit.utils.extensions.getAnimationStateListenerV2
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

	init {
		binding.root.stateListAnimator = AnimationType.ALPHA_EFFECT.getAnimationStateListenerV2(rootView.context)
		binding.crossIcon.setIconData(IconData(_code = ResourceUtils.getString(R.string.qd_icon_cross)))
	}

	fun bind(data: AeroBarData?) {
		setMedia(data)
		setTitle(data)
		setSubtitle(data)
		setButton(data)
		setIcon(data)
		setRootClick(data)
	}

	private fun setRootClick(data: AeroBarData?) {
		binding.root.setOnClickListener {
			if (data?.isCompleteAeroBarTappable != false && data?.aeroBarClickListener != null) {
				data.aeroBarClickListener?.onAeroBarClick(data)
				trackAerobarClicked(data, Value.BODY)
			}
		}
	}

	private fun setIcon(data: AeroBarData?) {
		binding.crossIcon.isVisible = data?.showRightIconAction == true
		setRoundedRectangleBackgroundDrawableWithStroke(
			binding.crossIcon,
			ResourceUtils.getColor(R.color.sushi_white),
			ResourceUtils.getDimensionPixelOffset(R.dimen.sushi_spacing_loose).toFloat(),
			ResourceUtils.getColor(R.color.sushi_grey_200),
			ResourceUtils.getDimensionPixelSize(R.dimen.sushi_spacing_pico)
		)
		binding.crossIcon.setOnClickListener {
			data?.aeroBarClickListener?.onAeroBarRightActionClick(data)
			trackAerobarClicked(data, Value.CTA2)
		}
	}

	private fun setButton(data: AeroBarData?) {
		binding.rightButton.apply {
			(data?.leftActionText?.takeIf { it.isNotEmpty() }
				?: (data?.rightActionTextData?.text?.takeIf { it.isNotEmpty() }
					?: data?.rightActionText?.takeIf { it.isNotEmpty() })?.takeIf { data?.showRightIconAction != true })?.let {
				setTextViewType(ZTextViewType.MEDIUM_100)
				text = it
				isVisible = true
				stateListAnimator = AnimationType.ALPHA_EFFECT.getAnimationStateListenerV2(context)
				setRoundedRectangleBackgroundDrawableWithStroke(
					this,
					ResourceUtils.getColor(R.color.sushi_white),
					ResourceUtils.getDimensionPixelOffset(R.dimen.sushi_spacing_mini).toFloat(),
					ResourceUtils.getColor(R.color.sushi_grey_200),
					ResourceUtils.getDimensionPixelSize(R.dimen.sushi_spacing_pico)
				)
				setOnClickListener {
					data?.leftActionText?.takeIf { it.isNotEmpty() }?.let {
						data.aeroBarClickListener?.onAeroBarLeftActionClick(data)
					} ?: run {
						data?.aeroBarClickListener?.onAeroBarRightActionClick(data)
					}
					trackAerobarClicked(data, Value.CTA1)
				}
			} ?: run {
				isVisible = false
			}
		}
	}

	private fun setSubtitle(data: AeroBarData?) {
		binding.subtitle.setTextDataWithMarkdown(
			ZTextData.create(
				ZTextViewType.MEDIUM_100, data?.subtitleTextData, data?.subtitle, textColorRes = R.color.sushi_grey_700
			)
		)
	}

	private fun setTitle(data: AeroBarData?) {
		binding.title.setTextDataWithMarkdown(
			ZTextData.create(
				ZTextViewType.EXTRABOLD_200, data?.titleTextData, data?.title
			)
		)
	}

	private fun setMedia(data: AeroBarData?) {
		binding.leftMedia.setData(data?.lottieUrl?.let {
			Media(Media.MEDIA_TYPE_LOTTIE, AnimationData(it, heightRatio = 1f))
		} ?: data?.imageUrl?.let {
			Media(Media.MEDIA_TYPE_LOTTIE, ImageData(it, aspectRatio = 1f))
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
