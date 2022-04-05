package com.grofers.customerapp.ui.screens.address.searchAddress

import androidx.recyclerview.widget.DiffUtil
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface

class RecyclerViewDiffCallback(
    private var oldList: List<RecyclerViewDataInterface>,
    private var newList: List<RecyclerViewDataInterface>
) : DiffUtil.Callback() {

    override fun getOldListSize() = oldList.size

    override fun getNewListSize() = newList.size

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int) =
        oldList[oldItemPosition].type == newList[newItemPosition].type

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int) =
        oldList[oldItemPosition] == newList[newItemPosition]
}
