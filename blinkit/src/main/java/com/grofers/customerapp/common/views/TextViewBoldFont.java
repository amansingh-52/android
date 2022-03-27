package com.grofers.customerapp.common.views;

import android.content.Context;
import androidx.appcompat.widget.AppCompatTextView;
import android.util.AttributeSet;

import com.grofers.customerapp.application.GrofersApplication;
import com.grofers.customerapp.log.Log;
import com.grofers.customerapp.utils.CommonLib;

public class TextViewBoldFont extends AppCompatTextView {

    private final String LOG_TAG = this.getClass().getSimpleName();

    public TextViewBoldFont(Context context) {
        super(context);
        setCustomFont(context);
    }

    public TextViewBoldFont(Context context, AttributeSet attrs) {
        super(context, attrs);
        setCustomFont(context);
    }

    public TextViewBoldFont(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setCustomFont(context);
    }

    private void setCustomFont(Context context) {
        if (context != null) {
            if (!isInEditMode()) {
                setTypeface(GrofersApplication.getTypefaceBold());
            } else {
                setTypeface(CommonLib.getTypeFaceBold(context));
            }
        }
    }

    @Override
    public void setTextColor(int color) {
        try {
            super.setTextColor(color);
        } catch (Exception e) {
            Log.e(LOG_TAG, e, CommonLib.Priority.HIGH);
        }
    }
}
