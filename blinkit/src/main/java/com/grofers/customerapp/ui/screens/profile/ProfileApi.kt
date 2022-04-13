package com.grofers.customerapp.ui.screens.profile

import com.grofers.customerapp.ui.screens.login.models.LogoutResponse
import com.grofers.customerapp.ui.screens.profile.models.ProfileResponse
import com.grofers.quickdelivery.ui.screens.widgetizedlayout.models.WidgetizedLayoutResponse
import com.grofers.quickdelivery.ui.screens.widgetizedlayout.utils.WidgetizedLayoutConstants
import retrofit2.http.FieldMap
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.QueryMap

interface ProfileApi {

    @FormUrlEncoded
    @POST("v2/accounts/logout/")
    suspend fun logout(@FieldMap params: Map<String?, String?>?): LogoutResponse

    @GET(WidgetizedLayoutConstants.Api.PATH_WIDGETIZED_LAYOUT)
    suspend fun loadLayout(
        @Path(WidgetizedLayoutConstants.Api.PATH_PARAM_WIDGET_LAYOUT_ID) widgetLayoutId: String,
        @QueryMap queryParams: Map<String, String?>
    ): ProfileResponse
}