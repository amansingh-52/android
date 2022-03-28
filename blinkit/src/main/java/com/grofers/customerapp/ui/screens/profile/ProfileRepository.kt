package com.grofers.customerapp.ui.screens.profile

import com.google.gson.Gson
import com.grofers.customerapp.network.NetworkConstants
import com.grofers.customerapp.ui.screens.profile.models.ProfileResponse
import com.grofers.quickdelivery.base.RetrofitRepo
import com.grofers.quickdelivery.service.api.NavigationApi
import com.grofers.quickdelivery.ui.screens.widgetizedlayout.models.WidgetizedLayoutResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject


class ProfileRepository @Inject constructor() :
    RetrofitRepo<NavigationApi>(NavigationApi::class.java, NetworkConstants.BLINKIT_TAG) {

    suspend fun fetchPageDataFromApi(): WidgetizedLayoutResponse? {
        return service.loadLayout("profile_layout", mapOf())
    }

    suspend fun fetchMockProfile(emptyJsonString: String): ProfileResponse =
        emptyJsonString?.let {
            withContext(Dispatchers.IO) {
                Gson().fromJson(emptyJsonString, ProfileResponse::class.java)
            }
        }
}