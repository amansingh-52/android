package com.grofers.customerapp.ui.aerobar.v2

import android.animation.ObjectAnimator
import android.util.TypedValue
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.core.content.res.ResourcesCompat
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsConstants.EVENT_NAME
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsConstants.ID
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsEvent
import com.blinkit.blinkitCommonsKit.tracking.Constants.CLICK_SOURCE
import com.blinkit.blinkitCommonsKit.utils.extensions.visibleIf
import com.grofers.blinkitanalytics.InteractionAnalytics.trackClick
import com.grofers.customerapp.R
import com.grofers.customerapp.common.CommonLib.BundleConstants.RATING
import com.grofers.customerapp.common.EventConstants.Key.Global.ORDER_STATE
import com.grofers.customerapp.common.EventConstants.Value.BODY
import com.grofers.customerapp.common.EventConstants.Value.CTA1
import com.grofers.customerapp.common.EventConstants.Value.CTA2
import com.grofers.customerapp.ui.aerobar.v2.animation.AnimationUtil
import com.grofers.customerapp.ui.aerobar.v2.animation.AnimationUtil.canGlowAnimationBePlayed
import com.grofers.customerapp.ui.aerobar.v2.animation.AnimationUtil.isGlowAnimationPlaying
import com.grofers.customerapp.ui.aerobar.v2.animation.AnimationUtil.onGlowCtaTapped
import com.grofers.customerapp.ui.aerobar.v2.animation.AnimationUtil.shimmerAnimation
import com.grofers.customerapp.ui.aerobar.v2.helpers.Constants
import com.grofers.customerapp.ui.aerobar.v2.interfaces.AeroBarClickListener
import com.grofers.customerapp.ui.aerobar.v2.models.AeroBarData
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.animation.ZLottieAnimationView
import com.zomato.ui.atomiclib.annotations.StringPriority
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.atom.IconFont
import com.zomato.ui.atomiclib.atom.ZButton
import com.zomato.ui.atomiclib.atom.ZCircularImageView
import com.zomato.ui.atomiclib.atom.ZIconFontTextView
import com.zomato.ui.atomiclib.atom.ZTextView
import com.zomato.ui.atomiclib.atom.progress.progressView.ZProgressView
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.ZTextData.Companion.create
import com.zomato.ui.atomiclib.snippets.FeedbackRatingBar
import com.zomato.ui.atomiclib.snippets.FeedbackRatingBarData
import com.zomato.ui.atomiclib.utils.UNSET
import com.zomato.ui.atomiclib.utils.getColorFromAttr
import com.zomato.ui.atomiclib.utils.getColorFromData
import com.zomato.ui.atomiclib.utils.getResolvedPlaceHolderColor
import com.zomato.ui.atomiclib.utils.setIconData
import com.zomato.ui.atomiclib.utils.setMargin
import com.zomato.ui.atomiclib.utils.setTalkbackText
import com.zomato.ui.atomiclib.utils.setTextDataWithMarkdown
import com.zomato.ui.lib.utils.ViewModelBindings
import com.zomato.zimageloader.ZImageLoader
import payments.zomato.ui.android.utils.ViewUtils

class AeroBarItemViewHolderV2(private val root: View) {

	private var leftSolidActionContainer: View = root.findViewById(R.id.tv_left_action_aerobar_container)
	private var progressBar: ZProgressView = root.findViewById(R.id.pb_aerobar)
	private var title: ZTextView = root.findViewById(R.id.tv_title_aerobar)
	private var subtext: ZTextView = root.findViewById(R.id.tv_subtext_aerobar)
	private var actionContainer: View = root.findViewById(R.id.container_action_aerobar)
	private var imageView: ZCircularImageView = root.findViewById(R.id.iv_aerobar)
	private var leftIconAction: IconFont = root.findViewById(R.id.icon_left_action_aerobar)
	private var rightIconAction: ZIconFontTextView = root.findViewById(R.id.icon_right_action_aerobar)
	private var leftTextAction: ZButton = root.findViewById(R.id.tv_left_action_aerobar)
	private var rightTextAction: ZButton = root.findViewById(R.id.tv_right_action_aerobar)
	private var leftSolidAction: ZButton = root.findViewById(R.id.tv_left_action_aerobar_solid)
	private var animatedImage: ZLottieAnimationView = root.findViewById(R.id.animated_image)
	private var ratingBar: FeedbackRatingBar = root.findViewById(R.id.ratingBar)
	private var compoundButtonContainer: LinearLayout = root.findViewById(R.id.compound_action_container)
	private var compoundButtonTitle: ZTextView = root.findViewById(R.id.compound_action_title)
	private var compoundButtonSubtitle: ZTextView = root.findViewById(R.id.compound_action_subtitle)
	private var shine: View = root.findViewById(R.id.aeroShine)
	private var titleSuffixIcon: ZIconFontTextView = root.findViewById(R.id.title_suffix_icon)
	private var radiusContainer: FrameLayout = root.findViewById(R.id.imageRadiusContainer)
	private var glowAnimationTriggeredTimestamp: Long = 0
	private var animator: ObjectAnimator? = null
	private var currentData: AeroBarData? = null
	private var spacing0 = R.dimen.sushi_spacing_femto
	private var spacing2 = R.dimen.sushi_spacing_nano
	private var spacing12 = R.dimen.sushi_spacing_base
	private var spacing4 = R.dimen.sushi_spacing_micro
	private var spacing6 = R.dimen.sushi_spacing_mini

	init {
		ViewModelBindings.clipView(
			radiusContainer,
			(ResourceUtils.getDimensionPixelOffset(R.dimen.aerobar_imageview_radius_dimentation) / 2).toFloat()
		)
		ratingBar.setData(
			FeedbackRatingBarData(
				0, R.dimen.size_21, spacing12, R.color.sushi_grey_600
			)
		)
	}

	fun bind(data: AeroBarData?) {
		data ?: return
		currentData = data
		root.contentDescription = data.contentDescription?.accessibilityTextToRead

		val baseClickListener = data.aeroBarClickListener
		if (data.isRatingSnippetVisible) {
			ratingBar.visibility = View.VISIBLE
			ratingBar.updateRating(0)
			ratingBar.setOnRatingChangeListener(object: FeedbackRatingBar.OnRatingChangeListener {
				override fun onRatingChanged(newRating: Int) {
					baseClickListener?.onAeroBarRatingClick(data, newRating)
					trackAerobarClicked(RATING)
				}
			})
		} else {
			ratingBar.visibility = View.GONE
		}
		if (data.compoundBtnActionTitleData?.text?.isNotEmpty() == true) {
			compoundButtonContainer.visibility = View.VISIBLE
			var minWidth = root.resources.getDimensionPixelOffset(R.dimen.aerobar_compound_button_min_width)
			var bgColor = ResourceUtils.getColorFromAttr(R.attr.themeColor500)
			if (data.compoundBtnActionBgColor != null) {
				val color = root.context.getColorFromData(data.compoundBtnActionBgColor)
				if (color != null) {
					bgColor = color
					minWidth = 0
				}
			}
			var borderColor = ResourceUtils.getColorFromAttr(R.attr.themeColor500)
			if (data.compoundBtnActionBorderColor != null) {
				root.context.getColorFromData(data.compoundBtnActionBorderColor)?.let {
					borderColor = it
					minWidth = 0
				}
			}
			compoundButtonContainer.minimumWidth = minWidth
			ViewUtils.setRoundedRectangleBackgroundDrawableWithStroke(
				compoundButtonContainer,
				bgColor,
				root.resources.getDimensionPixelOffset(spacing6).toFloat(),
				borderColor
			)
			setTextView(
				compoundButtonTitle, data.compoundBtnActionTitleData, ZTextViewType.SEMIBOLD_200
			)
			setTextView(
				compoundButtonSubtitle, data.compoundBtnActionSubtitleData, ZTextViewType.REGULAR_100
			)
			if (data.compoundBtnActionSubtitleData?.suffixIcon != null) compoundButtonSubtitle.setMargin(
				spacing2, spacing0, spacing0, spacing0
			) else compoundButtonSubtitle.setMargin(
				spacing0, spacing0, spacing0, spacing0
			)
			compoundButtonContainer.setOnClickListener {
				if (baseClickListener != null) {
					baseClickListener.onAeroBarCompoundActionClick(data)
					trackAerobarClicked(CTA1)
				}
			}
		} else {
			compoundButtonContainer.visibility = View.GONE
			compoundButtonContainer.setOnClickListener(null)
		}
		if (data.imageUrl?.isNotEmpty() == true) {
			imageView.visibility = View.VISIBLE
			ZImageLoader.displayImageWithPlaceHolder(
				imageView,
				null,
				data.imageUrl,
				ZImageLoader.OPTION_DEFAULT,
				getResolvedPlaceHolderColor(null, imageView, false)
			)
			if (data.type == AeroBarData.TYPE_STATIC_DATA) {
				imageView.background = ResourceUtils.getDrawable(R.drawable.qd_circular_yellow_bg)
			}
		} else if (data.imageResourceId != 0) {
			imageView.visibility = View.VISIBLE
			imageView.setImageResource(data.imageResourceId)
		} else {
			imageView.visibility = View.GONE
		}
		if (data.lottieUrl?.isNotEmpty() == true) {
			imageView.visibility = View.GONE
			animatedImage.visibility = View.VISIBLE
			animatedImage.setAnimationFromUrl(data.lottieUrl)
		} else {
			animatedImage.visibility = View.GONE
		}
		progressBar.visibility = View.VISIBLE
		if (data.titleTextData != null) {
			setTextView(title, data.titleTextData, ZTextViewType.EXTRABOLD_700)
		} else {
			title.setTextViewType(ZTextViewType.SEMIBOLD_300)
			title.text = data.title
		}
		if (data.subtitle?.isNotEmpty() == true || data.subtitleTextData?.text?.isNotEmpty() == true) {
			subtext.visibility = View.VISIBLE
			if (data.subtitleTextData != null) {
				setTextView(subtext, data.subtitleTextData, ZTextViewType.MEDIUM_100)
			} else {
				subtext.setTextViewType(ZTextViewType.REGULAR_200)
				subtext.setTextColor(root.context.getColorFromAttr(android.R.attr.textColorSecondary))
				subtext.text = data.subtitle
			}
		} else {
			subtext.visibility = View.GONE
		}
		if (data.leftActionText?.isNotEmpty() == true) {
			if (data.showLeftIconAction) {
				leftSolidActionContainer.visibility = View.GONE
				leftTextAction.visibility = View.GONE
				leftIconAction.visibility = View.VISIBLE
				leftIconAction.text = data.leftActionText
				leftIconAction.setOnClickListener {
					performLeftActionClick(
						baseClickListener, data
					)
				}
			} else {
				if (data.canShowGlowAnimation) {
					leftIconAction.visibility = View.GONE
					leftTextAction.visibility = View.GONE
					leftSolidActionContainer.visibility = View.VISIBLE
					leftSolidAction.text = data.leftActionText?.lowercase()
					leftSolidAction.minWidth = ResourceUtils.getDimensionPixelOffset(spacing0)
					leftSolidAction.typeface = ResourcesCompat.getFont(
						ResourceUtils.getContext(), R.font.okra
					)
					leftSolidAction.setTextSize(
						TypedValue.COMPLEX_UNIT_DIP, ResourceUtils.getDimension(R.dimen.size_5)
					)
					leftSolidAction.includeFontPadding = false
					leftSolidAction.cornerRadius = ResourceUtils.getDimensionPixelOffset(spacing6)
					if (isGlowAnimationPlaying(glowAnimationTriggeredTimestamp) && canGlowAnimationBePlayed(
							Constants.GLOWING_CHOICE_AEROBAR_VIEW
						)
					) {
						glowAnimationTriggeredTimestamp = System.currentTimeMillis()
						animator = shimmerAnimation(
							shine,
							AnimationUtil.glowRepeatCount,
							AnimationUtil.glowDelayTimer,
							Constants.GLOWING_CHOICE_AEROBAR_VIEW,
						)
					}
					leftSolidAction.setOnClickListener {
						if (glowAnimationTriggeredTimestamp != 0L && isGlowAnimationPlaying(
								glowAnimationTriggeredTimestamp
							)
						) {
							glowAnimationTriggeredTimestamp = 0
						}
						onGlowCtaTapped(animator, Constants.GLOWING_CHOICE_AEROBAR_VIEW)
						performLeftActionClick(baseClickListener, data)
					}
				} else {
					leftIconAction.visibility = View.GONE
					leftSolidActionContainer.visibility = View.GONE
					leftTextAction.visibility = View.VISIBLE
					leftTextAction.text = data.leftActionText
					leftTextAction.setOnClickListener {
						performLeftActionClick(
							baseClickListener, data
						)
					}
				}
			}
		} else {
			leftTextAction.visibility = View.GONE
			leftSolidActionContainer.visibility = View.GONE
			leftIconAction.visibility = View.GONE
		}
		if (data.isCanShowtimeSuffixIcon == true) {
			titleSuffixIcon.visibility = View.VISIBLE
		} else {
			titleSuffixIcon.visibility = View.GONE
		}
		rightIconAction.textSize = data.rightIconSize ?: ResourceUtils.getDimension(R.dimen.nitro_between_padding)

		rightIconAction.elevation = data.rightIconElevation ?: ResourceUtils.getDimension(R.dimen.elevation_small)

		if (data.rightActionText?.isNotEmpty() == true || data.rightActionTextData?.text?.isNotEmpty() == true) {
			if (data.showRightIconAction) {
				rightIconAction.visibility = View.VISIBLE
				rightIconAction.setTalkbackText(data.rightIconTalkBackText)
				rightTextAction.visibility = View.GONE
				rightIconAction.setIconData(IconData(_code = ResourceUtils.getString(R.string.qd_icon_cross)))
				rightIconAction.contentDescription = data.rightActionTalkBackText
				rightIconAction.setOnClickListener {
					performRightActionClick(
						baseClickListener, data, CTA2
					)
				}
			} else {
				rightIconAction.visibility = View.GONE
				rightTextAction.visibility = View.VISIBLE
				rightTextAction.contentDescription = data.rightActionTalkBackText
				if (data.rightActionText?.isNotEmpty() == true) {
					rightTextAction.text = data.rightActionText
					rightTextAction.isAllCaps = true
				} else {
					rightTextAction.isAllCaps = false
					rightTextAction.text = data.rightActionTextData?.text
				}
				rightTextAction.setOnClickListener {
					performRightActionClick(
						baseClickListener, data, CTA1
					)
				}
			}
		} else {
			rightTextAction.visibility = View.GONE
			rightIconAction.visibility = View.GONE
		}

		actionContainer.visibleIf(!(data.rightActionText.isNullOrEmpty() && !data.isRatingSnippetVisible && (data.rightActionTextData?.text.isNullOrEmpty()) && data.compoundBtnActionTitleData?.text.isNullOrEmpty()))

		root.setOnClickListener { _: View? ->
			if (data.isCompleteAeroBarTappable && baseClickListener != null) {
				baseClickListener.onAeroBarClick(data)
				trackAerobarClicked(BODY)
			}
		}
		if (data.isShowProgress) {
			progressBar.visibility = View.VISIBLE
		} else {
			progressBar.visibility = View.GONE
		}
		if (data.lottieUrl.isNullOrEmpty() && data.imageResourceId == 0 && data.imageUrl.isNullOrEmpty() && !data.isShowProgress) {
			radiusContainer.visibility = View.GONE
		} else {
			radiusContainer.visibility = View.VISIBLE
		}
		if (rightIconAction.visibility == View.GONE && rightTextAction.visibility == View.GONE && leftIconAction.visibility == View.GONE && leftSolidActionContainer.visibility == View.GONE && leftTextAction.visibility == View.GONE && ratingBar.visibility == View.GONE) compoundButtonContainer.setMargin(
			spacing0, spacing0, spacing12, spacing0
		) else compoundButtonContainer.setMargin(
			spacing0, spacing0, spacing4, spacing0
		)
	}

	private fun performRightActionClick(
		baseClickListener: AeroBarClickListener?, data: AeroBarData?, clickSource: String?
	) {
		if (baseClickListener != null) {
			baseClickListener.onAeroBarRightActionClick(data)
			trackAerobarClicked(clickSource)
		}
	}

	private fun performLeftActionClick(baseClickListener: AeroBarClickListener?, data: AeroBarData?) {
		if (baseClickListener != null) {
			baseClickListener.onAeroBarLeftActionClick(data)
			trackAerobarClicked(CTA1)
		}
	}

	private fun setTextView(view: ZTextView, data: TextData?, @ZTextViewType textViewType: Int) {
		view.setTextDataWithMarkdown(
			create(
				textViewType,
				data,
				null,
				null,
				null,
				null,
				null,
				UNSET,
				UNSET,
				"",
				UNSET,
				UNSET,
				null,
				"",
				UNSET,
				UNSET,
				UNSET,
				null,
				StringPriority.TEXT_DATA,
				UNSET,
				null
			), View.GONE, false, 1, null
		)
	}

	private fun trackAerobarClicked(clickSource: String?) {
		val eventProperties = HashMap<String, Any?>()
		eventProperties[EVENT_NAME] = AnalyticsEvent.AerobarClicked.event
		eventProperties[CLICK_SOURCE] = clickSource ?: AnalyticsDefaultValue.STRING.value
		eventProperties[ORDER_STATE] = currentData?.title ?: AnalyticsDefaultValue.STRING.value
		eventProperties[ID] = currentData?.id ?: AnalyticsDefaultValue.STRING.value
		trackClick(eventProperties)
	}
}
