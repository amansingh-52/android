package com.grofers.customerapp.common.views;

import android.content.Context;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatTextView;

public class TextViewMediumFont extends AppCompatTextView {
    public TextViewMediumFont(Context context) {
        super(context);
        setCustomFont(context);
    }

    public TextViewMediumFont(Context context, AttributeSet attrs) {
        super(context, attrs);
        setCustomFont(context);
    }

    public TextViewMediumFont(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setCustomFont(context);
    }

    private void setCustomFont(Context context) {
        if (context != null) {
//            if (!isInEditMode()) setTypeface(BlinkitApplication.getTypeFaceMedium());
//            else setTypeface(CommonLib.getTypeFaceMedium(context));
        }
    }

    @Override
    public void setTextColor(int color) {
        try {
            super.setTextColor(color);
        } catch (Exception e) {
        }
    }
}
