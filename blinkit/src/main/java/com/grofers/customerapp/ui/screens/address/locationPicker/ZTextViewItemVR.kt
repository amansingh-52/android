package com.grofers.customerapp.ui.screens.address.locationPicker

import android.view.LayoutInflater
import android.view.ViewGroup
import com.grofers.customerapp.R
import com.zomato.ui.atomiclib.utils.rv.helper.DataBindable
import com.zomato.ui.atomiclib.utils.rv.viewrenderer.base.DataBindableViewHolder
import com.zomato.ui.atomiclib.utils.rv.viewrenderer.base.ViewRendererImpl

class ZTextViewItemVR(var interaction: ZTextViewItemView.TextViewItemClickListener? = null) :
        ViewRendererImpl<ZTextViewItemRendererData, DataBindableViewHolder<ZTextViewItemRendererData>>(
                ZTextViewItemRendererData::class.java
        ) {

    override fun createViewHolder(parent: ViewGroup): DataBindableViewHolder<ZTextViewItemRendererData> {
        val itemView = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_res_text_generic, parent, false)
        val v = ZTextViewItemView(
                itemView,
                interaction
        )
        return DataBindableViewHolder<ZTextViewItemRendererData>(
                v.itemView,
                v as DataBindable<ZTextViewItemRendererData>
        )
    }
}
