package com.grofers.customerapp.utils

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.core.content.res.ResourcesCompat

object UiUtils {
    fun getDrawable(context: Context, @DrawableRes drawableResId: Int): Drawable? {
        return ResourcesCompat.getDrawable(context.resources, drawableResId, null)
    }
}