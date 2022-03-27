package com.grofers.customerapp.common.views;

import android.content.Context;
import android.util.AttributeSet;

/**
 * Created by satyamkrishna on 15/12/14.
 */
public class EditTextBoldFont extends EditTextRegularFontKeyboard {
	public EditTextBoldFont(Context context) {
		super(context);
	}
	
	public EditTextBoldFont(Context context, AttributeSet attrs) {
		super(context, attrs);
	}
	
	public EditTextBoldFont(Context context, AttributeSet attrs, int defStyleAttr) {
		super(context, attrs, defStyleAttr);
	}
	
	@Override
	protected void setCustomFont(Context context) {
		if (context != null) {
			if (!isInEditMode()) {
//				setTypeface(GrofersApplication.getTypefaceBold());
			} else {
//				setTypeface(CommonLib.getTypeFaceBold(context));
			}
		}
	}
}
