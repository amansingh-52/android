package com.grofers.customerapp.common

import android.content.Context
import android.widget.Toast
import androidx.fragment.app.FragmentManager
import com.grofers.customerapp.base.BaseFragment

enum class FragmentStackMethod {
    ADD,
    REPLACE
}

fun FragmentManager.openFragment(
    fragment: BaseFragment,
    containerId: Int,
    fragmentStackMethod: FragmentStackMethod = FragmentStackMethod.ADD,
    addToBackStack: Boolean = false,
    tag: String? = null,
) {
    beginTransaction().apply {
        when (fragmentStackMethod.name) {
            FragmentStackMethod.REPLACE.name -> replace(containerId, fragment, tag)
            FragmentStackMethod.ADD.name -> add(containerId, fragment, tag)
        }

        if (addToBackStack) {
            addToBackStack(tag)
        }

        commit()
    }
}

fun Context?.showGrofersToast(message: String, duration:Int = Toast.LENGTH_SHORT, gravity: Int? = null) {
    this?.let { ctx ->
        GrofersToast(ctx).apply {
            gravity?.let {
                showToastMessage(message,duration,gravity)
            } ?: run {
                showToastMessage(message,duration)
            }
        }
    }
}