package com.grofers.customerapp.ui.screens.profile

import android.util.TypedValue
import android.view.View
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.viewModelScope
import com.grofers.customerapp.ui.screens.profile.models.ProfileResponse
import com.grofers.customerapp.ui.screens.profile.models.SideMenuData
import com.grofers.customerapp.ui.screens.profile.utils.CurateProfileData
import com.grofers.customerapp.ui.screens.profile.utils.ProfileData
import com.grofers.quickdelivery.base.BaseViewModel
import com.grofers.quickdelivery.base.RvListHolder
import com.grofers.quickdelivery.ui.screens.widgetizedlayout.models.WidgetizedLayoutResponse
import com.grofers.quickdelivery.ui.widgets.CuratedDataHolder
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.TextData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(private val apiFetcher: ProfileRepository) :
    BaseViewModel() {
    private val profileAPIData: MutableLiveData<ProfileResponse> = MutableLiveData()
    private val profileWidgetizedData: MutableLiveData<WidgetizedLayoutResponse?> =
        MutableLiveData()
    private val data: MutableLiveData<SideMenuData> = MutableLiveData()
    fun fetchPageDataFromApi() {
        viewModelScope.launch(apiCoroutineContext) {
            val profileApiData = apiFetcher.fetchPageDataFromApi()
            profileWidgetizedData.postValue(profileApiData)
        }
    }

    fun fetchMockData(emptyJsonString: String) {
        viewModelScope.launch(apiCoroutineContext) {
            val profileApiData = apiFetcher.fetchMockProfile(emptyJsonString)
            profileAPIData.postValue(profileApiData)
            data.postValue(profileApiData.sideMenuData!!)
        }
    }

    fun getSideMenuData(): LiveData<SideMenuData> = data
    fun getProfileMockResponse(): LiveData<ProfileResponse> = profileAPIData

    fun getProfileResponse(): MutableLiveData<WidgetizedLayoutResponse?> = profileWidgetizedData

    fun transformListingData(data: ProfileResponse?): RvListHolder {
        val transformItems =
            data?.sideMenuData?.let { CurateProfileData().curateData(ProfileData.create(it)) }
        return CuratedDataHolder(transformItems ?: mutableListOf())
    }

    val headerVisible: LiveData<Int> = Transformations.map(data) {
        if (it.headerData == null) View.GONE else View.VISIBLE
    }

    val headerImageVisible: LiveData<Int> = Transformations.map(data) {
        if (it.headerData?.image == null) View.GONE else View.VISIBLE
    }

    val headerTitle: LiveData<TextData> = Transformations.map(data) {
        it.headerData?.title
    }

    val headerBackground: LiveData<TypedValue> = Transformations.map(data) {
        if (it.headerData?.clickAction != null)
            ResourceUtils.getDrawableTypedValue(android.R.attr.selectableItemBackground)
        else
            null
    }

    val headerSubTitle: LiveData<TextData> = Transformations.map(data) {
        it.headerData?.subtitle
    }

    val headerImage: LiveData<ImageData> = Transformations.map(data) {
        it.headerData?.image
    }
}