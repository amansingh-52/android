package com.grofers.customerapp.di

import com.grofers.customerapp.common.deviceInfo.DeviceInfoRepo
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.ui.base.payments.PaymentRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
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

    @Provides
    fun providesDeviceInfoRepo() : DeviceInfoRepo {
        return DeviceInfoRepo()
    }

    @Provides
    fun providerPaymentRepository() : PaymentRepository {
        return PaymentRepository()
    }

}