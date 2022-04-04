package com.grofers.customerapp.common

import android.content.Context
import androidx.recyclerview.widget.LinearLayoutManager

class DisabledAnimationLinearLayoutManager(context: Context?) : LinearLayoutManager(context) {
    override fun supportsPredictiveItemAnimations(): Boolean = false
}