package com.grofers.customerapp.common.api

import androidx.lifecycle.MutableLiveData
import retrofit2.Response

class ResponseLiveData<T>: MutableLiveData<ResponseWrapper<T>>() {

    fun postApiSuccess(response: Response<T>) {
        postValue(ResponseWrapper<T>(if (response.isSuccessful) ApiCallStatus.SUCCESS else ApiCallStatus.ERROR_RESPONSE).success(response))
    }

    fun postApiFailure(throwable: Throwable) {
        postValue(ResponseWrapper<T>(ApiCallStatus.FAILED).failed(throwable))
    }
}
