package com.grofers.customerapp.ui.screens.profile

import com.google.gson.Gson
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.network.NetworkConstants
import com.grofers.customerapp.ui.screens.login.models.LogoutResponse
import com.grofers.customerapp.ui.screens.profile.models.ProfileResponse
import com.grofers.customerapp.ui.screens.profile.utils.CurateProfileData
import com.grofers.customerapp.ui.screens.profile.utils.ProfileData
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.base.ApiParams
import com.grofers.quickdelivery.base.BaseRepository
import com.grofers.quickdelivery.base.RvListHolder
import com.grofers.quickdelivery.ui.widgets.CuratedDataHolder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ProfileRepository @Inject constructor() :
    BaseRepository<ProfileResponse, ProfileApi>(ProfileApi::class.java, NetworkConstants.BLINKIT_TAG) {

    suspend fun fetchMockProfile(emptyJsonString: String): ProfileResponse =
        withContext(Dispatchers.IO) {
            Gson().fromJson(emptyJsonString, ProfileResponse::class.java)
        }

    suspend fun fetchLogoutData(): LogoutResponse {
        return service.logout(mapOf())
    }

    override suspend fun fetchPageDataFromApi(apiParams: ApiParams?): ProfileResponse {
        return fetchMockProfile(getEmptyProfileJsonFromAssets())
    }

    override fun transformData(data: ProfileResponse): RvListHolder {
        val transformItems =
            data.sideMenuData?.let { CurateProfileData().curateData(ProfileData.create(it)) }
        return CuratedDataHolder(transformItems ?: mutableListOf())
    }
    fun getEmptyProfileJsonFromAssets(): String {
        if (LoginSignUpUtils.isUserLoggedIn()) return BlinkitApplication.applicationContext()?.let { ctx ->
            ctx.assets.open("mocks/profile/profile-blinkit.json").bufferedReader()
                .use { it.readText() }
        } ?: ""
        return BlinkitApplication.applicationContext()?.let { ctx ->
            ctx.assets.open("mocks/profile/profile-logout.json").bufferedReader()
                .use { it.readText() }
        } ?: ""
    }
}