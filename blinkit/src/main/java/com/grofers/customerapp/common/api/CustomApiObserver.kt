package com.grofers.customerapp.common.api

import androidx.lifecycle.Observer

abstract class CustomApiObserver<T> : Observer<ResponseWrapper<T>> {

    override fun onChanged(responseWrapper: ResponseWrapper<T>) {
        when (responseWrapper.apiCallStatus) {
            ApiCallStatus.SUCCESS -> {
                responseWrapper.response?.let { response ->
                    response.body()?.let { onApiSuccess(it, response.raw().request.url.toString()) }
                            ?: onErrorResponse(ApiErrorWrapper(Throwable("API success but getting empty response")))
                } ?: onErrorResponse(ApiErrorWrapper(Throwable("Something went wrong")))
            }
            ApiCallStatus.ERROR_RESPONSE -> {
                responseWrapper.response?.let { response ->
                    onErrorResponse(response.code() ?: 0, response.raw().request.url.toString())
                } ?: onErrorResponse(ApiErrorWrapper(Throwable("Something went wrong")))
            }
            ApiCallStatus.FAILED -> {
                onErrorResponse(ApiErrorWrapper(responseWrapper.throwable))
            }
        }
    }

    abstract fun onApiSuccess(responseBody: T, apiUrl: String)

    abstract fun onErrorResponse(responseCode: Int, apiRequestUrl: String)

    abstract fun onErrorResponse(apiError: ApiErrorWrapper)
}