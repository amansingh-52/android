package com.grofers.customerapp.ui.screens.address.locationPicker

import android.view.LayoutInflater
import android.view.ViewGroup
import com.grofers.customerapp.R
import com.zomato.ui.atomiclib.utils.rv.helper.DataBindable
import com.zomato.ui.atomiclib.utils.rv.viewrenderer.base.DataBindableViewHolder
import com.zomato.ui.atomiclib.utils.rv.viewrenderer.base.ViewRendererImpl

class BLocationItemVR(var interaction: BLocationItemView.LocationItemClickListener? = null) :
        ViewRendererImpl<BLocationItemViewRendererData, DataBindableViewHolder<BLocationItemViewRendererData>>(
                BLocationItemViewRendererData::class.java
        ) {

    override fun createViewHolder(parent: ViewGroup): DataBindableViewHolder<BLocationItemViewRendererData> {
        val itemView = LayoutInflater.from(parent.context)
                .inflate(R.layout.location_item_res_generic, parent, false)
        val v = BLocationItemView(
                itemView,
                interaction
        )
        return DataBindableViewHolder<BLocationItemViewRendererData>(
                v.itemView,
                v as DataBindable<BLocationItemViewRendererData>
        )
    }
}
