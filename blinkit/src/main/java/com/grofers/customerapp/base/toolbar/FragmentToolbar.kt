package com.grofers.customerapp.base.toolbar

import android.view.MenuItem
import androidx.annotation.IdRes
import androidx.annotation.MenuRes

/**
 * Class that holds the data to needed to initialise the Toolbar for Fragments
 * Note: send @param resId as {NO_TOOLBAR} to not add a toolbar to the fragment
 */

data class FragmentToolbar(
    @IdRes val resId: Int?,
    @MenuRes val menuId: Int? = null,
    val menuItems: MutableList<Int> = mutableListOf(),
    val menuClicks: MutableList<MenuItem.OnMenuItemClickListener?> = mutableListOf(),
    val homeDefaultAction: Boolean = false
) {
    var title: String? = null

    companion object {
        @JvmField
        val NO_TOOLBAR = -1
    }

}
