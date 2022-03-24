package com.grofers.customerapp.customclickhandlers.debouncedclicklistener;

import androidx.annotation.NonNull;
import android.view.View;

import com.grofers.customerapp.application.GrofersApplication;
import com.grofers.customerapp.interfaces.OnClickAnalyticsCallback;
import com.grofers.customerapp.utils.analytics.AnalyticsManager;

import javax.inject.Inject;

public abstract class AbstractDebouncedOnClickListener implements View.OnClickListener {

    protected final String LOG_TAG = "DebouncedOnClickListener";

    private final long DEFAULT_CLICK_THRESHOLD = 400;

    @Inject
    protected AnalyticsManager analyticsManager;

    private Debouncer<View> debouncer;

    public AbstractDebouncedOnClickListener(@NonNull final ClickEventType clickEventType, final OnClickAnalyticsCallback onClickAnalyticsCallback) {
        GrofersApplication.getApplicationComponent().inject(this);
        debouncer = new Debouncer<View>(DEFAULT_CLICK_THRESHOLD) {
            @Override
            public void onDebouncedEvent(View view) {
                performClick(clickEventType, onClickAnalyticsCallback, view);
            }
        };
    }

    public AbstractDebouncedOnClickListener(long threshold, @NonNull final ClickEventType clickEventType, final OnClickAnalyticsCallback onClickAnalyticsCallback) {
        GrofersApplication.getApplicationComponent().inject(this);
        debouncer = new Debouncer<View>(threshold) {
            @Override
            public void onDebouncedEvent(View view) {
                performClick(clickEventType, onClickAnalyticsCallback, view);
            }
        };
    }

    private void performClick(ClickEventType clickEventType, OnClickAnalyticsCallback onClickAnalyticsCallback, View view) {
        if (clickEventType == ClickEventType.PRE_CLICK) {
            sendAnalyticsClickEvent(view, onClickAnalyticsCallback);
        }

        //Perform Debounced Click
        onDebouncedClick(view);

        if (clickEventType == ClickEventType.POST_CLICK) {
            sendAnalyticsClickEvent(view, onClickAnalyticsCallback);
        }
    }

    private void sendAnalyticsClickEvent(View view, OnClickAnalyticsCallback onClickAnalyticsCallback) {
        if (onClickAnalyticsCallback != null) {
            onClickAnalyticsCallback.sendOnClickEvent();
        } else {
            //TODO: IMPLEMENT W/ ANALYTICS
//            analyticsManager.sendDefaultClickEvent(view);
        }
    }

    @Override
    public void onClick(View view) {
        debouncer.event(view);
    }

    public abstract void onDebouncedClick(View view);
}