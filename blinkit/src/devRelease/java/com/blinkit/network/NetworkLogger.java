package com.blinkit.network;

import android.content.Context;

import androidx.annotation.Keep;

import com.grofers.networkinterceptor.NetworkLoggingInterceptor;

import okhttp3.Interceptor;

@Keep
class NetworkLogger {
	public static Interceptor getNetworkLoggerInstance(Context context) {
		return NetworkLoggingInterceptor.initialise(context);
	}
}
