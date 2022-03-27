package com.grofers.customerapp.common.views;

import android.content.Context;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatTextView;

/**
 * Created by satyamkrishna on 10/12/14.
 */
public class TextViewLightFont extends AppCompatTextView {
    public TextViewLightFont(Context context) {
        super(context);
        setCustomFont(context);
    }

    public TextViewLightFont(Context context, AttributeSet attrs) {
        super(context, attrs);
        setCustomFont(context);
    }

    public TextViewLightFont(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setCustomFont(context);
    }

    private void setCustomFont(Context context) {
        if (context != null) {
//            if (!isInEditMode()) setTypeface(GrofersApplication.getTypeFaceLight());
//            else setTypeface(CommonLib.getTypeFaceLight(context));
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
