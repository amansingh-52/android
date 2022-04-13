package com.grofers.customerapp.ui.screens.profile

import com.google.gson.Gson
import com.grofers.customerapp.ui.screens.login.models.LogoutResponse
import com.grofers.customerapp.ui.screens.profile.models.ProfileResponse
import com.grofers.customerapp.ui.screens.profile.utils.CurateProfileData
import com.grofers.customerapp.ui.screens.profile.utils.ProfileData
import com.grofers.quickdelivery.base.ApiParams
import com.grofers.quickdelivery.base.BaseRepository
import com.grofers.quickdelivery.base.RvListHolder
import com.grofers.quickdelivery.ui.widgets.CuratedDataHolder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ProfileRepository @Inject constructor() :
    BaseRepository<ProfileResponse, ProfileApi>(ProfileApi::class.java) {
    
    suspend fun fetchMockProfile(emptyJsonString: String): ProfileResponse =
        withContext(Dispatchers.IO) {
            Gson().fromJson(emptyJsonString, ProfileResponse::class.java)
        }
    
    suspend fun fetchLogoutData(): LogoutResponse {
        return service.logout(mapOf())
    }
    
    override suspend fun fetchPageDataFromApi(apiParams: ApiParams?): ProfileResponse {
        return service.loadLayout("profile_layout", mapOf())
    }
    
    override fun transformData(data: ProfileResponse): RvListHolder {
        val transformItems =
            data.sideMenuData?.let { CurateProfileData().curateData(ProfileData.create(it)) }
        return CuratedDataHolder(transformItems ?: mutableListOf())
    }
}