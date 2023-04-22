package com.grofers.customerapp.common.feedCall

import com.blinkit.commonWidgetizedUiKit.models.page.response.CwBasePageResponse
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Url

interface FeedApi {

	@POST
	suspend fun getCwFeed(@Url url: String, @Body body: Any): CwBasePageResponse
}
