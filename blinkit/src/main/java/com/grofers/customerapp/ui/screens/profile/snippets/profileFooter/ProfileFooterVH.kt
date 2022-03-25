package com.grofers.customerapp.ui.screens.profile.snippets.profileFooter

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import com.grofers.customerapp.databinding.LayoutProfileFooterBinding
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.helper.DataBindable
import com.zomato.ui.atomiclib.utils.setTextData
import com.zomato.ui.lib.R

class ProfileFooterVH @JvmOverloads constructor(
    ctx: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) :
    LinearLayout(ctx, attrs, defStyleAttr), DataBindable<ProfileFooterData> {

    private val binding: LayoutProfileFooterBinding =
        LayoutProfileFooterBinding.inflate(
            LayoutInflater.from(ctx),
            this,
            true
        )

    private var currentData: ProfileFooterData? = null

    override fun setData(t: ProfileFooterData?) {

        t ?: return
        currentData = t
        binding.tvVersion.setTextData(
            ZTextData.create(
                ZTextViewType.MEDIUM_200,
                currentData?.nameData,
                textColorRes = R.color.sushi_grey_400,
            )
        )
    }
}