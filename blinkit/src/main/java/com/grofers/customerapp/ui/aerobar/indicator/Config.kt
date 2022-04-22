package com.grofers.customerapp.ui.aerobar.indicator

import android.view.Gravity
import android.widget.LinearLayout
import androidx.annotation.AnimatorRes
import androidx.annotation.DrawableRes
import com.grofers.customerapp.R

class Config internal constructor() {
    @JvmField
    var width = -1

    @JvmField
    var height = -1

    @JvmField
    var margin = -1

    @JvmField
    var resize = false

    @JvmField
    @AnimatorRes
    var animatorResId = R.animator.scale_with_alpha

    @JvmField
    @AnimatorRes
    var animatorReverseResId = 0

    @JvmField
    @DrawableRes
    var backgroundResId = R.drawable.red_radius

    @JvmField
    @DrawableRes
    var unselectedBackgroundId = 0

    @JvmField
    var orientation = LinearLayout.HORIZONTAL

    @JvmField
    var gravity = Gravity.CENTER

    class Builder {
        private val mConfig = Config()

        fun width(width: Int) = mConfig.apply { this.width = width }

        fun height(height: Int) = mConfig.apply { this.height = height }

        fun margin(margin: Int) = mConfig.apply { this.margin = margin }

        fun animator(@AnimatorRes animatorResId: Int) =
            mConfig.apply { this.animatorResId = animatorResId }

        fun animatorReverse(@AnimatorRes animatorReverseResId: Int) =
            mConfig.apply { this.animatorReverseResId = animatorReverseResId }

        fun drawable(@DrawableRes backgroundResId: Int) =
            mConfig.apply { this.backgroundResId = backgroundResId }

        fun drawableUnselected(@DrawableRes unselectedBackgroundId: Int) =
            mConfig.apply { this.unselectedBackgroundId = unselectedBackgroundId }

        fun orientation(orientation: Int) = mConfig.apply { this.orientation = orientation }

        fun gravity(gravity: Int) = mConfig.apply { this.gravity = gravity }

        fun resize(resize: Boolean) = mConfig.apply { this.resize = resize }

        fun build() = mConfig
    }
}