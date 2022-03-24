package com.grofers.customerapp.customclickhandlers.debouncedclicklistener;


import androidx.annotation.NonNull;
import android.view.View;

import com.grofers.customerapp.interfaces.OnClickAnalyticsCallback;

public class GrofersClickListener extends AbstractDebouncedOnClickListener {

    public GrofersClickListener(@NonNull ClickEventType clickEventType, OnClickAnalyticsCallback onClickAnalyticsCallback) {
        super(clickEventType, onClickAnalyticsCallback);
    }

    public GrofersClickListener(long threshold, @NonNull ClickEventType clickEventType, OnClickAnalyticsCallback onClickAnalyticsCallback) {
        super(threshold, clickEventType, onClickAnalyticsCallback);
    }

    @Override
    public void onDebouncedClick(View view) {
        //Override it in Anonymous Inner Class
    }

    @Override
    public final void onClick(View view) {
        super.onClick(view);
    }
}
