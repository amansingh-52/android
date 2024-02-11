package com.grofers.customerapp.base.interfaces

import android.os.Bundle

interface ChangeFragment {
    /**
     * ** This function is used to load a particular [Fragment] from the
     * controlling [android.app.Activity] or [Fragment] **
     *
     * @param bundle     is the data to be passed to [Fragment]
     * @param fragmentId is the id that identifies, which [Fragment] is to be loaded
     * @param tag        is the tag that is attached to fragment which is to be loaded
     */
    fun loadFragment(bundle: Bundle?, fragmentId: Int, tag: String?)
}
