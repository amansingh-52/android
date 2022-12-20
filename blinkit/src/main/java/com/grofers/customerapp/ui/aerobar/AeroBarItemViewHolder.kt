package com.grofers.customerapp.ui.aerobar

import android.view.View
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsEvent
import com.blinkit.blinkitCommonsKit.tracking.Constants.CLICK_SOURCE
import com.blinkit.blinkitCommonsKit.tracking.Constants.POSITION
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.R
import com.grofers.customerapp.common.EventConstants.Key.Global.CART_ID
import com.grofers.customerapp.common.EventConstants.Key.Global.ORDER_STATE
import com.grofers.customerapp.common.EventConstants.Key.ORDER_ID
import com.grofers.customerapp.common.EventConstants.Value.BODY
import com.grofers.customerapp.common.EventConstants.Value.CTA1
import com.grofers.customerapp.common.EventConstants.Value.CTA2
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
import com.grofers.quickdelivery.base.tracking.Constants
import com.zomato.ui.atomiclib.animation.ZLottieAnimationView
import com.zomato.ui.atomiclib.atom.ZButton
import com.zomato.ui.atomiclib.atom.ZIconFontTextView
import com.zomato.ui.atomiclib.atom.ZRoundedImageView
import com.zomato.ui.atomiclib.atom.ZTextView
import com.zomato.ui.atomiclib.utils.setIconData
import com.zomato.ui.atomiclib.utils.setImageDataWithVisibility
import com.zomato.ui.atomiclib.utils.setTextData
import com.zomato.ui.lib.organisms.snippets.ratingBar.ZStarRatingBar


class AeroBarItemViewHolder internal constructor(
    private val root: View,
    private val aeroBarClickListener: AeroBarClickListener? = null
) {
    private val textContainer: View
    private val title: ZTextView
    private val subtitle: ZTextView
    private val actionContainer: View
    private val imageView: ZRoundedImageView
    private val rightButton: ZButton
    private val rightIcon: ZIconFontTextView

    private val animatedImage: ZLottieAnimationView
    private var currentData: AeroBarData? = null
    private val ratingBar: ZStarRatingBar

    init {
        title = root.findViewById(R.id.tv_title_aerobar)
        subtitle = root.findViewById(R.id.tv_subtext_aerobar)
        actionContainer = root.findViewById(R.id.container_action_aerobar)
        imageView = root.findViewById(R.id.iv_aerobar)
        rightIcon = root.findViewById(R.id.icon_right_action_aerobar)
        rightButton = root.findViewById(R.id.tv_right_action_aerobar)
        textContainer = root.findViewById(R.id.container_tv_aerobar)
        animatedImage = root.findViewById(R.id.animatedImage)
        ratingBar = root.findViewById(R.id.ratingBar)
    }

    init {
        root.setOnClickListener {
            aeroBarClickListener?.onAeroBarClick(currentData, null)
            trackAerobarClicked(BODY)
        }
        rightButton.setOnClickListener {
            trackAerobarClicked(CTA2)
            currentData?.button?.clickAction?.let {
                aeroBarClickListener?.onAeroBarClick(currentData!!, it)
            } ?: kotlin.run {
                root.callOnClick()
            }
        }
        rightIcon.setOnClickListener {
            trackAerobarClicked(CTA1)
            aeroBarClickListener?.onAeroBarRightIconClick(currentData, null)
        }
    }

    private fun trackAerobarClicked(clickSource: String? = null) {
        InteractionAnalytics.trackClick(
            hashMapOf(
                Pair(Constants.EVENT_NAME, AnalyticsEvent.AerobarClicked.event),
                Pair(CLICK_SOURCE, clickSource ?: AnalyticsDefaultValue.STRING.value),
                Pair(ORDER_ID, currentData?.orderId ?: AnalyticsDefaultValue.STRING.value),
                Pair(CART_ID, currentData?.cartId ?: AnalyticsDefaultValue.STRING.value),
                Pair(ORDER_STATE, currentData?.orderState ?: AnalyticsDefaultValue.STRING.value),
                Pair(POSITION, currentData?.position)
            )
        )
    }

    fun bind(data: AeroBarData) {
        currentData = data
        imageView.setImageDataWithVisibility(data.image)
        title.setTextData(data.title)
        subtitle.setTextData(data.subtitle)
        rightIcon.setIconData(data.rightIcon)
        rightButton.setButtonDataWithVisibility(data.button)
        if (data.isRatingSnippetVisible) {
            ratingBar.visibility = View.VISIBLE
            ratingBar.setOnRatingChangeListener(
                object : ZStarRatingBar.OnRatingChangeListener {
                    override fun onRatingChanged(rating: Int): Boolean {
                        aeroBarClickListener?.onAeroBarRightIconClick(data, rating)
                        return false
                    }
                }
            )
        } else {
            ratingBar.visibility = View.GONE
        }

        data.lottieUrl?.let {
            animatedImage.setAnimationFromUrl(it)
            animatedImage.playAnimation()
            animatedImage.visibility = View.VISIBLE
        } ?: kotlin.run {
            animatedImage.visibility = View.GONE
        }
    }
}