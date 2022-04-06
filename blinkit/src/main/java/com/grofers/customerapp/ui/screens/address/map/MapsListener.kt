package com.grofers.customerapp.ui.screens.address.map

import androidx.annotation.StringRes
import com.google.android.gms.maps.model.LatLng
import com.grofers.customerapp.service.location.LocationService

interface MapsListener {
    fun hideLoader()
    fun disableRippleAnimation()
    fun submitButtonEnable(enable: Boolean)
    fun showToast(@StringRes message: Int)
    fun enableRippleAnimation()
    fun updateSubmitBehaviour(updateBehaviour: LocationService.SubmitBehaviour)
    //    fun showTheAlert(message: String?, alertType: TopAlertView.AlertType)
    fun hideAlert()
    fun animateLocationIcon()
    fun isProviderEnabled(): Boolean
    fun hasLocationPermission(): Boolean
    fun onScrollStart()
    fun onNewPinLocation(latitude: Double, longitude: Double, deviceLocationLatitude: Double?, deviceLocationLongitude: Double?)
    fun afterMapReady()
    fun getMapPolygons(currentLatLng: LatLng?)
    fun shouldFetchPolygons(newLatLng: LatLng?) : Boolean
    fun gpsLocationAnimation()
    fun displayDialog()
    fun updateLocationInfoContainer(currentLatLng: LatLng)
    //    fun updatePinMarker(pinDrawableType: PinDrawableType, markerText: String?)
    fun setTooltipVisibility(isVisible: Boolean)
    fun requestAuthKey(statusCode:Int)
//    fun getScreenType(pageNo: PageState): ScreenType
}
