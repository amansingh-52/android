package com.grofers.customerapp.locationService

import android.content.Context
import android.location.Location
import com.grofers.customerapp.common.DeviceLocation
import com.mmi.layers.location.IMyLocationConsumer
import com.mmi.layers.location.IMyLocationProvider

class MMIGpsLocationProvider(private val context: Context) : IMyLocationProvider, DeviceLocation.DeviceLocationResultCallback {

    private var deviceLocation: DeviceLocation = DeviceLocation()
    private var myLocationConsumer: IMyLocationConsumer? = null

    override fun startLocationProvider(myLocationConsumer: IMyLocationConsumer?): Boolean {
        this.myLocationConsumer = myLocationConsumer
        deviceLocation.fetchDeviceLocation(context, this, DeviceLocation.LocationUpdateType.REGULAR)
        return true
    }

    override fun stopLocationProvider() {
        deviceLocation.stopDeviceLocationUpdates()
    }

    override fun getLastKnownLocation(): Location? {
        return deviceLocation.currentLocation
    }

    override fun failed() {
    }

    override fun gotLocation(location: Location?) {
        this.myLocationConsumer?.onLocationChanged(location, this)
    }

    override fun showLoader() {

    }

    override fun hideLoader() {

    }

}