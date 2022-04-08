package com.grofers.customerapp.base.toolbar

import android.content.ContextWrapper
import android.view.MenuItem
import com.grofers.customerapp.R
import com.grofers.customerapp.databinding.FragmentToolbarBaseBinding
import com.grofers.quickdelivery.base.ViewBindingActivity
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.setTextData

class ToolbarManager(
    private var fragmentToolbar: FragmentToolbar,
    private var container: FragmentToolbarBaseBinding
) {

    fun prepareToolbar() {
        if (fragmentToolbar.resId != FragmentToolbar.NO_TOOLBAR) {
            val fragmentToolbar = container.toolbar

            if (!this.fragmentToolbar.title.isNullOrEmpty()) {
                container.toolbarLayout.tvToolbarTitle.setTextData(
                    ZTextData.create(
                        textData = TextData(this.fragmentToolbar.title),
                        textViewType = ZTextViewType.SEMIBOLD_400,
                        textColorRes = R.color.sushi_black
                    )
                )
            }

            this.fragmentToolbar.menuId?.let {
                fragmentToolbar.inflateMenu(it)
            }

            if (this.fragmentToolbar.menuItems.isNotEmpty() && this.fragmentToolbar.menuClicks.isNotEmpty()) {
                val menu = fragmentToolbar.menu
                for ((index, menuItemId) in this.fragmentToolbar.menuItems.withIndex()) {
                    (menu.findItem(menuItemId) as MenuItem).setOnMenuItemClickListener(this.fragmentToolbar.menuClicks[index])
                }
            }

            if (this.fragmentToolbar.homeDefaultAction) {
                container.toolbarLayout.ivToolbarBack.setOnClickListener {
                    ((container.root.context as? ContextWrapper)?.baseContext as? ViewBindingActivity<*>)?.onBackPressed()
                }
            }
        }
    }

    fun setTitle(title: String) {
        fragmentToolbar.title = title
        if (!this.fragmentToolbar.title.isNullOrEmpty()) {
            container.toolbarLayout.tvToolbarTitle.setTextData(
                ZTextData.create(
                    textData = TextData(this.fragmentToolbar.title),
                    textViewType = ZTextViewType.SEMIBOLD_400,
                    textColorRes = R.color.sushi_black
                )
            )
        }
    }
}
