package com.grofers.customerapp.common.feedCall

import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.network.RetrofitRepo
import com.blinkit.commonWidgetizedUiKit.models.page.request.CwBasePageRequestBody
import com.blinkit.commonWidgetizedUiKit.models.page.response.CwBasePageResponse

class AppFeedRepo: RetrofitRepo<FeedApi>(FeedApi::class.java) {

	suspend fun fetchCwFeed(apiParams: ApiParams?): CwBasePageResponse? {
		return apiParams?.url?.let {
			service.getCwFeed(it, apiParams.body ?: CwBasePageRequestBody(null))
		}
	}
}
