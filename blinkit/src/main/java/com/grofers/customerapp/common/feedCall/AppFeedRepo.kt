package com.grofers.customerapp.common.feedCall

import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.grofers.quickdelivery.base.RetrofitRepo
import com.grofers.quickdelivery.service.api.NavigationApi
import com.grofers.quickdelivery.ui.screens.feed.models.FeedResponse

class AppFeedRepo :
    RetrofitRepo<NavigationApi>(NavigationApi::class.java, TAG = NetworkConstants.BLINKIT_TAG) {
    suspend fun fetchFeed(apiParams: ApiParams?): FeedResponse {
        return service.loadFeed(9)
    }
}