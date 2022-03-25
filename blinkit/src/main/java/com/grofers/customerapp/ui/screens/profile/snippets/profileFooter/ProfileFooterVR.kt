package com.grofers.customerapp.ui.screens.profile.snippets.profileFooter

import android.view.ViewGroup
import com.zomato.ui.atomiclib.utils.rv.helper.DataBindable
import com.zomato.ui.atomiclib.utils.rv.viewrenderer.base.DataBindableViewHolder
import com.zomato.ui.atomiclib.utils.rv.viewrenderer.base.DataBindableViewRenderer

class ProfileFooterVR() : DataBindableViewRenderer<ProfileFooterData>(
    ProfileFooterData::class.java
) {

    override fun createViewHolder(parent: ViewGroup): DataBindableViewHolder<ProfileFooterData> {
        val view =
            ProfileFooterVH(parent.context)
        return DataBindableViewHolder(
            view,
            view as DataBindable<ProfileFooterData>
        )
    }

    override fun bindView(
        item: ProfileFooterData,
        holder: DataBindableViewHolder<ProfileFooterData>?
    ) {
        super.bindView(item, holder)
    }
}