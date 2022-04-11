package com.grofers.customerapp.ui.screens.support.utils

import retrofit2.Response

sealed class ApiResponseWrapper<T> {
    class Success<T>(val response: Response<T>) : ApiResponseWrapper<T>()
    class ErrorResponse<T>(val response: Response<T>) : ApiResponseWrapper<T>()
    class Failed<T>(val throwable: Throwable) : ApiResponseWrapper<T>()
}
