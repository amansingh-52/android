package com.grofers.customerapp.ui.aerobar

import android.view.View
import android.widget.FrameLayout
import com.grofers.customerapp.R
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.animation.ZLottieAnimationView
import com.zomato.ui.atomiclib.atom.ZButton
import com.zomato.ui.atomiclib.atom.ZCircularImageView
import com.zomato.ui.atomiclib.atom.ZIconFontTextView
import com.zomato.ui.atomiclib.atom.ZTextView
import com.zomato.ui.atomiclib.utils.setIconData
import com.zomato.ui.atomiclib.utils.setImageDataWithVisibility
import com.zomato.ui.atomiclib.utils.setTextData
import com.zomato.ui.lib.organisms.snippets.ratingBar.ZStarRatingBar
import com.zomato.ui.lib.utils.ViewModelBindings


class AeroBarItemViewHolder internal constructor(
    private val root: View,
    private val aeroBarClickListener: AeroBarClickListener? = null
) {
    private val textContainer: View
    private val title: ZTextView
    private val subtitle: ZTextView
    private val actionContainer: View
    private val imageView: ZCircularImageView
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
        val radiusContainer = root.findViewById<FrameLayout>(R.id.imageRadiusContainer)
        ViewModelBindings.clipView(radiusContainer, (ResourceUtils.getDimensionPixelOffset(R.dimen.size_36) / 2).toFloat())
    }

    init {
        root.setOnClickListener {

                aeroBarClickListener?.onAeroBarClick(currentData,null)

        }
        rightButton.setOnClickListener {
            currentData?.button?.clickAction?.let {
                aeroBarClickListener?.onAeroBarClick(currentData!!,it)
            } ?: kotlin.run {
                root.callOnClick()
            }
        }
        rightIcon.setOnClickListener {
//            currentData?.rightIcon?.clickAction?.let {
//                aeroBarClickListener?.onAeroBarClick(currentData!!,it)
//            }
            aeroBarClickListener?.onAeroBarRightIconClick(currentData,null)
        }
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