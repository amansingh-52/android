package com.blinkit.network;

import android.content.Context;

import com.grofers.networkinterceptor.NetworkLoggingInterceptor;

import okhttp3.Interceptor;

class NetworkLogger {
    public static Interceptor getNetworkLoggerInstance(Context context) {
        return NetworkLoggingInterceptor.initialise(context);
    }
}
