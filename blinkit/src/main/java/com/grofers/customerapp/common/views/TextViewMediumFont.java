package com.grofers.customerapp.common.views;

//import android.content.Context;
//import androidx.appcompat.widget.AppCompatTextView;
//import android.util.AttributeSet;
//
//import com.grofers.customerapp.application.GrofersApplication;
//import com.grofers.customerapp.utils.CommonLib;
//
///**
// * Created by arjunajith on 01/06/16.
// */
//public class TextViewMediumFont extends AppCompatTextView {
//    public TextViewMediumFont(Context context) {
//        super(context);
//        setCustomFont(context);
//    }
//
//    public TextViewMediumFont(Context context, AttributeSet attrs) {
//        super(context, attrs);
//        setCustomFont(context);
//    }
//
//    public TextViewMediumFont(Context context, AttributeSet attrs, int defStyleAttr) {
//        super(context, attrs, defStyleAttr);
//        setCustomFont(context);
//    }
//
//    private void setCustomFont(Context context) {
//        if (context != null) {
//            if (!isInEditMode()) setTypeface(GrofersApplication.getTypeFaceMedium());
//            else setTypeface(CommonLib.getTypeFaceMedium(context));
//        }
//    }
//
//    @Override
//    public void setTextColor(int color) {
//        try {
//            super.setTextColor(color);
//        } catch (Exception e) {
//        }
//    }
//}
