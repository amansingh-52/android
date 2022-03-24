package com.grofers.customerapp.customclickhandlers.debouncedclicklistener;

import android.os.SystemClock;

public abstract class Debouncer<T> {
    private final long threshold;
    private long lastEvent;

    public Debouncer(long threshold) {
        this.threshold = threshold;
    }

    public final void event(T object) {
        long now = SystemClock.elapsedRealtime();
        if (now - lastEvent > threshold) {
            lastEvent = now;
            onDebouncedEvent(object);
        }
    }

    public abstract void onDebouncedEvent(T object);
}