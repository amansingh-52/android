package com.grofers.customerapp.ui.screens.profile.snippets.actionBar

import android.view.LayoutInflater
import android.view.ViewGroup
import com.grofers.customerapp.R

import com.zomato.ui.atomiclib.utils.rv.viewrenderer.base.ViewRenderer

class ActionItemsBarVR(val interaction: ActionItemsBarVH.Interaction?) :
    ViewRenderer<ActionItemsBarData, ActionItemsBarVH>(
        ActionItemsBarData::class.java) {

    override fun createViewHolder(parent: ViewGroup): ActionItemsBarVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.layout_profile_actions, parent, false)
        return ActionItemsBarVH(view, interaction)
    }

    override fun bindView(item: ActionItemsBarData, holder: ActionItemsBarVH?) {
        super.bindView(item, holder)
        holder?.bind(item)
    }
}