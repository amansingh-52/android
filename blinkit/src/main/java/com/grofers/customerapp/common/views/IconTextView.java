package com.grofers.customerapp.common.views;

import android.content.Context;
import android.graphics.Typeface;
import androidx.appcompat.widget.AppCompatTextView;
import android.util.AttributeSet;

import com.grofers.customerapp.application.GrofersApplication;
import com.grofers.customerapp.log.Log;
import com.grofers.customerapp.utils.CommonLib;

/**
 * Created by satyamkrishna on 03/12/14.
 */
public class IconTextView extends AppCompatTextView {

    public IconTextView(Context context) {
        super(context);
        setCustomFont(context);
    }

    public IconTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setCustomFont(context);
    }

    public IconTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setCustomFont(context);
    }

    private void setCustomFont(Context context) {
        if (context != null && !isInEditMode()) {
            setTypeface(GrofersApplication.getTypefaceIconFont());
        } else if (context != null && isInEditMode()) {
            try {
                setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/custom.ttf"));
            } catch (Exception e) {
                Log.e(IconTextView.class.getSimpleName(), e, CommonLib.Priority.HIGH);
            }
        }
    }
}