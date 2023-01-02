package com.grofers.customerapp.ui.screens.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseApiVMImpl
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.ApiRequestType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.models.LoadingErrorOverlayDataType
import com.grofers.customerapp.ui.screens.login.models.UserDetailResponse
import com.grofers.customerapp.ui.screens.login.models.Verification
import kotlinx.coroutines.launch

class ZUserDetailsLoginBottomSheetVM(private val repo: LoginRepo) : BaseApiVMImpl<Verification>(repo) {


    val showLoader: LiveData<Boolean>
        get() = _showLoader
    val verifyZloginLd: LiveData<Verification>
        get() = _verifyZloginLd
    val fetchUserDetailsLd: LiveData<UserDetailResponse>
        get() = _fetchUserDetailsLd

    private val _showLoader = MutableLiveData<Boolean>()
    private val _fetchUserDetailsLd = MutableLiveData<UserDetailResponse>()
    private val _verifyZloginLd = MutableLiveData<Verification>()


    fun verifyZlogin(ztoken: String, clientId: String?) {
        _showLoader.postValue(true)
        viewModelScope.launch(apiCoroutineContext) {
            val verifyZloginResponse = repo.verifyZlogin(ztoken, clientId)
            _verifyZloginLd.postValue(verifyZloginResponse)
        }
    }

    fun fetchUserDetails(ztoken: String ,clientId :String) {
        _loadingErrorOverlayDataType.postValue(LoadingErrorOverlayDataType.LOADING(getScreenType()))
        viewModelScope.launch(apiCoroutineContext) {
            val fetchUserDetailsResponse = repo.fetchUserDetails(ztoken, clientId)
            if (fetchUserDetailsResponse.success == true) {
                if (fetchUserDetailsResponse.data?.valid == true) {
                    _loadingErrorOverlayDataType.postValue(
                        LoadingErrorOverlayDataType.NONE(
                            getScreenType()
                        )
                    )
                }
            }
            _fetchUserDetailsLd.postValue(fetchUserDetailsResponse)
        }
    }

    override fun onErrorMain(apiRequestType: ApiRequestType, throwable: Throwable?) {
        super.onErrorMain(apiRequestType, throwable)
        setButtonLoader(false)
        _loadingErrorOverlayDataType.postValue(
            LoadingErrorOverlayDataType.ERROR(
                getScreenType(),
                null
            )
        )
    }

    fun setButtonLoader(showLoader: Boolean) {
        _showLoader.postValue(showLoader)
    }

    override suspend fun handleResult(responseData: Verification, apiRequestType: ApiRequestType) {
    }

    override fun getScreenType(): ScreenType {
        return super.getScreenType()
    }
}