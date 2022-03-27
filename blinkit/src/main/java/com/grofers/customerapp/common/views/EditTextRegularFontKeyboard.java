package com.grofers.customerapp.common.views;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatEditText;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.MotionEvent;

import com.grofers.customerapp.application.GrofersApplication;

public class EditTextRegularFontKeyboard extends AppCompatEditText {

    private static final String TAG = "KeyboardEditText";

    private OnBackPressedInterface callback;

    public EditTextRegularFontKeyboard(Context context) {
        super(context);
        setCustomFont(context);
    }

    public EditTextRegularFontKeyboard(Context context, AttributeSet attrs) {
        super(context, attrs);
        setCustomFont(context);
    }

    public EditTextRegularFontKeyboard(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setCustomFont(context);
    }

    protected void setCustomFont(Context context) {
        if (context != null && !isInEditMode()) {
            setTypeface(GrofersApplication.getTypeFaceRegular());
        }
    }

    public void setOnBackPressedInterface(OnBackPressedInterface callback) {
        this.callback = callback;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) setCursorVisible(true);
        return super.onTouchEvent(event);
    }

    @Override
    public boolean dispatchKeyEventPreIme(@NonNull KeyEvent event) {
        // Check action too so that the callback only gets fired once
        if (event.getKeyCode() == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
            KeyEvent.DispatcherState state = getKeyDispatcherState();
            if (state != null) {
                if (callback != null) {
                    callback.backPressedEditText();
                    return true;
                } else {
                    setCursorVisible(false);
                    clearFocus();
                    return super.dispatchKeyEventPreIme(event);
                }
            }
        }

        return super.dispatchKeyEventPreIme(event);
    }

    public interface OnBackPressedInterface {
        void backPressedEditText();
    }
}
