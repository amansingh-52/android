package com.grofers.customerapp.ui.nitroerroroverlay.nocontentview

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.annotation.StyleRes
import com.grofers.customerapp.R
import com.grofers.customerapp.databinding.BlinkitNoContentViewBinding
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.models.NoContentViewData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener
import com.zomato.ui.atomiclib.utils.INVALID_INT
import com.zomato.ui.atomiclib.utils.rv.ItemViewModelInterface

/**
 * Created by Karan Gourisaria on 11/04/22
 * Copyright (c) 2022 Blinkit. All rights reserved.
 */
class NoContentView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    @StyleRes defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr), ItemViewModelInterface<NoContentViewData> {
    private val binding =
        BlinkitNoContentViewBinding.inflate(LayoutInflater.from(context), this, true)
    
    private var ncvData = NoContentViewData()
    
    init {
        getStuffFromXml(attrs)
        populateNoContentView()
    }
    
    private fun getStuffFromXml(attrs: AttributeSet?) {
        val styleAttrs = context.theme.obtainStyledAttributes(
            attrs, R.styleable.NoContentView,
            0, 0
        )
        
        ncvData.ncvType =
            styleAttrs.getInt(
                R.styleable.NoContentView_ncv_type,
                NoContentViewType.DEFAULT
            )
        
        ncvData.titleTextId = styleAttrs.getResourceId(R.styleable.NoContentView_title, INVALID_INT)
        
        ncvData.subtitleTextId =
            styleAttrs.getResourceId(R.styleable.NoContentView_subtitle, INVALID_INT)
        
        ncvData.buttonTextId =
            styleAttrs.getResourceId(R.styleable.NoContentView_button, INVALID_INT)
        
        ncvData.buttonVisibility =
            styleAttrs.getBoolean(R.styleable.NoContentView_button_visiblity, false)
        
        styleAttrs.recycle();
    }
    
    private fun populateNoContentView() {
        when (ncvData.ncvType) {
            NoContentViewType.TYPE_NO_INTERNET -> {
                binding.ncvImage.setImageResource(R.drawable.emp_no_internet)
                binding.ncvTitle.text = ResourceUtils.getString(R.string.emptycases_no_internet)
            }
            NoContentViewType.TYPE_NO_CONTENT -> {
                binding.ncvImage.setImageResource(R.drawable.emp_no_results)
                binding.ncvTitle.text = ResourceUtils.getString(R.string.nothing_here)
                binding.ncvButton.visibility = View.GONE
            }
            NoContentViewType.TYPE_SOMETHING_WRONG -> {
                binding.ncvImage.setImageResource(R.drawable.emp_server_error)
                binding.ncvTitle.text =
                    ResourceUtils.getString(R.string.something_went_wrong_try_again)
            }
            NoContentViewType.TYPE_NO_LOCATION -> {
                binding.ncvImage.setImageResource(R.drawable.emp_location_not_found)
                binding.ncvTitle.text = ResourceUtils.getString(R.string.location_not_found)
                binding.ncvButton.visibility = View.GONE
            }
            else -> {
                binding.ncvImage.setImageResource(R.drawable.emp_server_error)
                binding.ncvTitle.text =
                    ResourceUtils.getString(R.string.something_went_wrong_try_again)
            }
        }
        binding.ncvButton.setOnClickListener {  }
    }
    
    fun setButtonClickListener(onButtonClickListener: OnButtonClickListener?) {
        binding.ncvButton.setOnClickListener { onButtonClickListener?.onClick(it) }
    }
    
    override fun setItem(item_T: NoContentViewData) {
        ncvData = item_T
        populateNoContentView()
    }
}