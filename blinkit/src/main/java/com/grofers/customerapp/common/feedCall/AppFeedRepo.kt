package com.grofers.customerapp.common.feedCall

import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.commonWidgetizedUiKit.models.page.request.CwBasePageRequestBody
import com.blinkit.commonWidgetizedUiKit.models.page.response.CwBasePageResponse
import com.grofers.quickdelivery.base.RetrofitRepo

class AppFeedRepo: RetrofitRepo<FeedApi>(FeedApi::class.java, TAG = NetworkConstants.BLINKIT_TAG) {

	suspend fun fetchCwFeed(apiParams: ApiParams?): CwBasePageResponse? {
		return apiParams?.url?.let {
			service.getCwFeed(it, apiParams.body ?: CwBasePageRequestBody(null))
		}
	}
}
