package com.grofers.customerapp.common.views;

import android.content.Context;
import androidx.appcompat.widget.AppCompatTextView;
import android.util.AttributeSet;

import com.grofers.customerapp.application.GrofersApplication;
import com.grofers.customerapp.utils.CommonLib;

/**
 * Created by satyamkrishna on 10/12/14.
 */
public class TextViewRegularFont extends AppCompatTextView {
    public TextViewRegularFont(Context context) {
        super(context);
        setCustomFont(context);
    }

    public TextViewRegularFont(Context context, AttributeSet attrs) {
        super(context, attrs);
        setCustomFont(context);
    }

    public TextViewRegularFont(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setCustomFont(context);
    }

    private void setCustomFont(Context context) {
        if (context != null) {
            if (!isInEditMode()) setTypeface(GrofersApplication.getTypeFaceRegular());
            else setTypeface(CommonLib.getTypeFaceRegular(context));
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
