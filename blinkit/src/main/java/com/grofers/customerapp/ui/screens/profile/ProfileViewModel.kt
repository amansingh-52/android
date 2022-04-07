package com.grofers.customerapp.ui.screens.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.grofers.customerapp.ui.screens.profile.models.ProfileResponse
import com.grofers.customerapp.ui.screens.profile.models.SideMenuData
import com.grofers.customerapp.ui.screens.profile.utils.CurateProfileData
import com.grofers.customerapp.ui.screens.profile.utils.ProfileData
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.QuickDeliveryLib
import com.grofers.quickdelivery.base.BaseRvDataHolderImpl
import com.grofers.quickdelivery.base.RvListHolder
import com.grofers.quickdelivery.base.action.blinkitaction.deserializer.BlinkitGenericActionData
import com.grofers.quickdelivery.ui.screens.widgetizedlayout.models.WidgetizedLayoutResponse
import com.grofers.quickdelivery.ui.widgets.CuratedDataHolder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(private val apiFetcher: ProfileRepository) :
    BaseRvDataHolderImpl<WidgetizedLayoutResponse>(apiFetcher, apiFetcher) {


    private val profileAPIData: MutableLiveData<ProfileResponse> = MutableLiveData()
    private val profileWidgetizedData: MutableLiveData<WidgetizedLayoutResponse?> =
        MutableLiveData()
    private val logoutUser: MutableLiveData<Boolean> = MutableLiveData()

    val isUserLogoutSuccess: LiveData<Boolean>
        get() = logoutUser
    private val data: MutableLiveData<SideMenuData> = MutableLiveData()

    fun fetchMockData(emptyJsonString: String) {
        viewModelScope.launch() {
            val profileApiData = apiFetcher.fetchMockProfile(emptyJsonString)
            profileAPIData.postValue(profileApiData)
            data.postValue(profileApiData.sideMenuData!!)
        }
    }

    fun fetchLogoutResponse() {
        viewModelScope.launch {
            logoutUser.postValue(apiFetcher.fetchLogoutData().success!!)
        }
    }

    fun getSideMenuData(): LiveData<SideMenuData> = data
    fun getProfileMockResponse(): LiveData<ProfileResponse> = profileAPIData

    fun logoutUser() {
        LoginSignUpUtils.logoutUser(false)
        viewModelScope.launch {
            QuickDeliveryLib.getQuickDeliveryCommunicator().logout()
        }
    }

    fun getProfileResponse(): MutableLiveData<WidgetizedLayoutResponse?> = profileWidgetizedData

    fun transformListingData(data: ProfileResponse?): RvListHolder {
        val transformItems =
            data?.sideMenuData?.let { CurateProfileData().curateData(ProfileData.create(it)) }
        return CuratedDataHolder(transformItems ?: mutableListOf())
    }

    override fun handlePageActions(pageActions: List<BlinkitGenericActionData>) {
        super.handlePageActions(pageActions)
    }
}