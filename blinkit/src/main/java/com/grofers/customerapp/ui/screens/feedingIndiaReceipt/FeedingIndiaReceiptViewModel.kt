package com.grofers.customerapp.ui.screens.feedingIndiaReceipt

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.blinkit.blinkitCommonsKit.R
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.ApiRequestType
import com.zomato.ui.atomiclib.init.AtomicUiKit
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@HiltViewModel
class FeedingIndiaReceiptViewModel @Inject constructor() : BaseViewModel() {

    @Inject
    lateinit var repository: FeedingIndiaReceiptRepository

    val isSubmittedFromPref :Boolean
    get() = PreferencesManager.getBoolean(
        Constants.SharedPrefsKeys.FEEDING_INDIA_BOTTOM_SHEET_STATE_SUBMITTED,
        false
    )

    private val _result: MutableLiveData<FeedingIndiaReceiptResponseBody> = MutableLiveData()
    private val _errorMessage: MutableLiveData<String> = MutableLiveData()

    val isEmailAddressValid = MutableStateFlow(false)
    val isPanNoValid = MutableStateFlow(false)
    val isSubmitButtonEnabled =
        isPanNoValid.combine(isEmailAddressValid) { pan, email ->
            pan && email
        }

    val result: LiveData<FeedingIndiaReceiptResponseBody>
        get() = _result
    val errorMessage: LiveData<String>
        get() = _errorMessage

    fun submitReceiptData(panCard: String, email: String) {
        viewModelScope.launch(apiCoroutineContext) {
            val response = repository.submitReceiptData(panCard, email)
            updatePref(response.detailsSubmitted)
            _result.postValue(response)
        }
    }

    fun fetchReceiptData() {
        viewModelScope.launch(apiCoroutineContext) {
            val response = repository.getReceiptSummationStatus()
            updatePref(response.detailsSubmitted)
            _result.postValue(response)
        }
    }

    private fun updatePref(detailsSubmitted: Boolean?) {
        PreferencesManager.putBoolean(
            Constants.SharedPrefsKeys.FEEDING_INDIA_BOTTOM_SHEET_STATE_SUBMITTED,
            detailsSubmitted ?: false
        )
    }

    override fun onErrorMain(apiRequestType: ApiRequestType, throwable: Throwable?) {
        super.onErrorMain(apiRequestType, throwable)
        _errorMessage.value =
            throwable?.message ?: AtomicUiKit.getString(R.string.oops_something_went_wrong)

    }
}