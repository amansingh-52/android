package com.grofers.customerapp.ui.screens.profile

import com.google.gson.Gson
import com.grofers.customerapp.ui.screens.profile.models.ProfileResponse
import com.grofers.quickdelivery.base.ApiParams
import com.grofers.quickdelivery.base.BaseRepository
import com.grofers.quickdelivery.base.RvListHolder
import com.grofers.quickdelivery.service.api.NavigationApi
import com.grofers.quickdelivery.ui.screens.widgetizedlayout.models.WidgetizedLayoutResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject


class ProfileRepository @Inject constructor() :
    BaseRepository<WidgetizedLayoutResponse, NavigationApi>(NavigationApi::class.java) {

    suspend fun fetchMockProfile(emptyJsonString: String): ProfileResponse =
        emptyJsonString.let {
            withContext(Dispatchers.IO) {
                Gson().fromJson(emptyJsonString, ProfileResponse::class.java)
            }
        }

    override suspend fun fetchPageDataFromApi(apiParams: ApiParams?): WidgetizedLayoutResponse {
        return service.loadLayout("profile_layout", mapOf())
    }

    override fun transformData(data: WidgetizedLayoutResponse): RvListHolder {
        TODO("Not yet implemented")
    }
}