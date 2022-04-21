package com.grofers.customerapp.ui.bottomnavbar.tabs

import android.animation.Animator
import android.content.Context
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.constraintlayout.widget.ConstraintLayout
import com.grofers.customerapp.R
import com.grofers.customerapp.databinding.BottomNavBarTabViewBinding
import com.grofers.customerapp.ui.bottomnavbar.models.BottomTabData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.setIconData
import com.zomato.ui.atomiclib.utils.setTextData

/**
 * Created by Karan Gourisaria on 05/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
class TabView constructor(
    context: Context,
    private val data: BottomTabData,
    private val shouldAnimate: Boolean = false,
) : ConstraintLayout(context) {
    
    private val binding: BottomNavBarTabViewBinding =
        BottomNavBarTabViewBinding.inflate(LayoutInflater.from(context), this)
    
    var tabClickedListener: OnClickListener? = null
    
    init {
        isClickable = true
        
        layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT).apply { weight = 1f }
        
        setData()
        
        setOnClickListener { tabClickedListener?.onClick(this) }
    }
    
    override fun setSelected(selected: Boolean) {
        super.setSelected(selected)
        setData()
    }
    
    private fun setData() {
        if (isSelected) {
            setSelectedData()
        } else {
            setUnSelectedData()
        }
    }
    
    private fun setSelectedData() {
        binding.lottie.visibility = View.GONE
        
        binding.ivIcon.visibility = View.VISIBLE
        binding.ivIcon.setImageDrawable(getDrawableForTab(data.title))
        
        if (shouldAnimate) {
            binding.lottie.visibility = View.VISIBLE
            binding.lottie.setAnimationFromUrl(data.animation?.url)
            binding.lottie.repeatCount = data.animation?.repeatCount ?: 0
            binding.lottie.addAnimatorListener(object : Animator.AnimatorListener {
                override fun onAnimationStart(animation: Animator?) {
                    /**
                     * Doing this instead of directly assigning in shouldAnimate as
                     * loading from url is slow sometimes and lottie is coming empty
                     * while lottie is downloading/loading
                     */
                    binding.ivIcon.visibility = View.GONE
                }
                
                override fun onAnimationEnd(animation: Animator?) {}
                override fun onAnimationCancel(animation: Animator?) {}
                override fun onAnimationRepeat(animation: Animator?) {}
            })
            binding.lottie.playAnimation()
        }
        
        data.title?.let { title ->
            binding.name.visibility = View.VISIBLE
            binding.name.setTextData(
                ZTextData.create(
                    ZTextViewType.MEDIUM_200,
                    TextData(
                        title,
                        color = data.activeColor ?: ColorData(
                            ColorName.AVACADO,
                            VariationType.VARIATION_700
                        )
                    )
                )
            )
        } ?: run {
            binding.name.visibility = View.GONE
        }
    }
    
    private fun setUnSelectedData() {
        binding.lottie.visibility = View.GONE
        
        binding.ivIcon.visibility = View.VISIBLE
        binding.ivIcon.setImageDrawable(
            getDrawableForTab(data.title)
        )
        
        data.title?.let { title ->
            binding.name.visibility = View.VISIBLE
            binding.name.setTextData(
                ZTextData.create(
                    ZTextViewType.MEDIUM_200,
                    TextData(
                        title,
                        color = data.inactiveColor ?: ColorData(
                            ColorName.GREY,
                            VariationType.VARIATION_500
                        )
                    )
                )
            )
        } ?: run {
            binding.name.visibility = View.GONE
        }
    }

    private fun getDrawableForTab(title: String?): Drawable {
        return when(title){
            TabConstants.home.name-> ResourceUtils.getDrawable(R.drawable.ic_home)
            TabConstants.offers.name-> ResourceUtils.getDrawable(R.drawable.ic_offer)
            TabConstants.search.name-> ResourceUtils.getDrawable(R.drawable.ic_search)
            TabConstants.account.name-> ResourceUtils.getDrawable(R.drawable.ic_user)
            TabConstants.categories.name-> ResourceUtils.getDrawable(R.drawable.ic_categories)
            else ->ResourceUtils.getDrawable(R.drawable.ic_home)
        }

    }
}