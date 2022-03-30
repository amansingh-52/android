package com.grofers.customerapp.service.location

import com.grofers.customerapp.common.DeviceLocation
import com.grofers.customerapp.utils.RemoteConfigUtils
import javax.inject.Inject
import javax.inject.Singleton


class LocationProvider (private val remoteConfigUtils: RemoteConfigUtils, private val deviceLocation: DeviceLocation) {

    fun getInstance(): LocationService {
        return if (remoteConfigUtils.mapType == RemoteConfigUtils.MapTypes.GOOGLE_MAPS) {
            GoogleMapsService(deviceLocation)
        } else {
            MapMyIndiaService(deviceLocation)
        }
    }

//    fun getPresenterInstance(): ILocationPresenter =
//            LocationPresenter(deviceLocation)
}