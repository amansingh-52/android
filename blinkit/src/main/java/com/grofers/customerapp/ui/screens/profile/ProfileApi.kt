package com.grofers.customerapp.ui.screens.profile

import com.grofers.customerapp.ui.screens.profile.models.ProfileResponse
import com.grofers.quickdelivery.ui.screens.widgetizedlayout.utils.WidgetizedLayoutConstants
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.QueryMap

interface ProfileApi {

    @GET(WidgetizedLayoutConstants.Api.PATH_WIDGETIZED_LAYOUT)
    suspend fun loadLayout(
        @Path(WidgetizedLayoutConstants.Api.PATH_PARAM_WIDGET_LAYOUT_ID) widgetLayoutId: String,
        @QueryMap queryParams: Map<String, String?>
    ): ProfileResponse
}