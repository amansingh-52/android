package com.grofers.customerapp.customclickhandlers.debouncedclicklistener

import android.view.View
import androidx.recyclerview.widget.RecyclerView

abstract class RecyclerItemClickListener(val holder: RecyclerView.ViewHolder?) : AbstractDebouncedOnClickListener(ClickEventType.PRE_CLICK, null) {


    override fun onDebouncedClick(view: View?) {
        view ?: return
        holder ?: return

        if (holder.adapterPosition != RecyclerView.NO_POSITION)
            onItemClick(view, holder.adapterPosition)
    }

    abstract fun onItemClick(view: View?, position: Int)
}
