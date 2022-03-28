package com.grofers.customerapp.ui.screens.profile.snippets.actionBar

import android.view.ViewGroup
import com.zomato.ui.atomiclib.utils.rv.helper.DataBindable
import com.zomato.ui.atomiclib.utils.rv.viewrenderer.base.DataBindableViewHolder
import com.zomato.ui.atomiclib.utils.rv.viewrenderer.base.DataBindableViewRenderer

class ActionItemsBarVR(private val interaction: ActionItemsBarVH.ActionItemBarInteraction?) :
    DataBindableViewRenderer<ActionItemsBarData>(
        ActionItemsBarData::class.java
    ) {

    override fun createViewHolder(parent: ViewGroup): DataBindableViewHolder<ActionItemsBarData> {
        val view =
            ActionItemsBarVH(parent.context, interaction = interaction)
        return DataBindableViewHolder(
            view,
            view as DataBindable<ActionItemsBarData>
        )
    }

    override fun bindView(
        item: ActionItemsBarData,
        holder: DataBindableViewHolder<ActionItemsBarData>?
    ) {
        super.bindView(item, holder)
    }
}