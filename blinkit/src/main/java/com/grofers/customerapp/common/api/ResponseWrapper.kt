package com.grofers.customerapp.common.api

import retrofit2.Response

enum class ApiCallStatus {
    SUCCESS, ERROR_RESPONSE, FAILED
}

data class ResponseWrapper<T>(var apiCallStatus: ApiCallStatus) {

    var response: Response<T>? = null
    lateinit var throwable: Throwable

    fun success(response: Response<T>): ResponseWrapper<T> {
        this.response = response
        return this
    }

    fun failed(throwable: Throwable): ResponseWrapper<T> {
        this.throwable = throwable
        return this
    }
}
