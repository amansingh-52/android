package com.grofers.customerapp.di

import android.content.Context
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.net.PlacesClient
import com.grofers.customerapp.appupdate.InAppUpdateUtils
import com.grofers.customerapp.common.GrofersToast
import com.grofers.customerapp.common.deviceInfo.DeviceInfoRepo
import com.grofers.customerapp.ui.screens.address.map.MapUtil
import com.grofers.customerapp.ui.screens.home.HomeRepository
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.customerapp.utils.SplashUtils
import com.grofers.quickdelivery.ui.base.payments.PaymentRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Created by shubhamgupta on {28/03/22}
 */

@Module
@InstallIn(SingletonComponent::class)
object BlinkitModule {

	@Singleton
	@Provides
	fun providesRemoteConfigUtil(): RemoteConfigUtils {
		return RemoteConfigUtils()
	}

	@Singleton
	@Provides
	fun providesSplashUtils(remoteConfigUtils: RemoteConfigUtils): SplashUtils {
		return SplashUtils(remoteConfigUtils)
	}

	@Provides
	fun providesDeviceInfoRepo(): DeviceInfoRepo {
		return DeviceInfoRepo()
	}

	@Provides
	fun providerPaymentRepository(): PaymentRepository {
		return PaymentRepository()
	}

	@Provides
	fun providerHomeRepository(): HomeRepository {
		return HomeRepository()
	}

	@Provides
	@Singleton
	fun providesGrofersToast(@ApplicationContext context: Context?): GrofersToast {
		return GrofersToast(context)
	}

	@Provides
	@Singleton
	fun providesInAppUpdateUtils(@ApplicationContext context: Context): InAppUpdateUtils {
		return InAppUpdateUtils(context)
	}

	@Provides
	@Singleton
	fun providesPlacesClient(@ApplicationContext context: Context): PlacesClient {
		return Places.createClient(context)
	}

	@Provides
	fun providesMapUtil(): MapUtil {
		return MapUtil()
	}

}
