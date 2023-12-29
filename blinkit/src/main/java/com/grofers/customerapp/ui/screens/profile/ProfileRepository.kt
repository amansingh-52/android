package com.grofers.customerapp.ui.screens.profile

import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.BlinkitDeeplinkActionData
import com.blinkit.blinkitCommonsKit.base.api.BaseRepository
import com.blinkit.blinkitCommonsKit.base.api.interfaces.RvListHolder
import com.blinkit.blinkitCommonsKit.base.tracking.helpers.AnalyticsHelper
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.models.WidgetMeta
import com.google.gson.Gson
import com.grofers.blinkitanalytics.base.BaseTrackingData
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.ui.screens.profile.models.ProfileResponse
import com.grofers.customerapp.ui.screens.profile.utils.CurateProfileData
import com.grofers.customerapp.ui.screens.profile.utils.ProfileBanner
import com.grofers.customerapp.ui.screens.profile.utils.ProfileData
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.base.tracking.SnippetTrackingMeta
import com.grofers.quickdelivery.ui.UniversalTransformer
import com.grofers.quickdelivery.ui.widgets.CuratedDataHolder
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import com.zomato.ui.lib.organisms.snippets.imagetext.type13.ImageTextSnippetDataType13
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ProfileRepository @Inject constructor(private val remoteConfigUtils: RemoteConfigUtils): BaseRepository<ProfileResponse, ProfileApi>(ProfileApi::class.java) {

	override suspend fun fetchPageDataFromApi(
		apiParams: ApiParams?, forceRefresh: Boolean
	): ProfileResponse {
		return fetchMockProfile(getEmptyProfileJsonFromAssets())
	}

	suspend fun fetchMockProfile(emptyJsonString: String): ProfileResponse = withContext(Dispatchers.IO) {
		Gson().fromJson(emptyJsonString, ProfileResponse::class.java)
	}

	override fun transformData(data: ProfileResponse): RvListHolder {
		val transformItems: MutableList<UniversalRvData>? =
			data.sideMenuData?.let { CurateProfileData().curateData(ProfileData.create(it, remoteConfigUtils)) }
		if (ProfileBanner.referralProperties != null && LoginSignUpUtils.isUserLoggedIn()) {
			transformItems?.add(
				0, getReferralBanner()
			)
		}
		return CuratedDataHolder(transformItems ?: mutableListOf())
	}

	private fun getEmptyProfileJsonFromAssets(): String {
		return BlinkitApplication.getApplicationContext().assets
			.open(if (LoginSignUpUtils.isUserLoggedIn()) "profile/profile-blinkit.json" else "profile/profile-logout.json")
			.bufferedReader()
			.use { it.readText() }
	}

	private fun getReferralBanner(): UniversalRvData {
		return ImageTextSnippetDataType13(
			imageData = ProfileBanner.referralProperties?.image?.let { it1 ->
				ImageData(
					url = it1, aspectRatio = 3.82f
				)
			},
			clickAction = ActionItemData(
				actionData = BlinkitDeeplinkActionData(ProfileBanner.referralProperties?.deeplink)
			),
		).apply {
			trackingDataList = UniversalTransformer.getTrackingDataList(
				SnippetTrackingMeta(
					parentMeta = getReferralBannerEvents()
				)
			)
		}
	}

	private fun getReferralBannerEvents(): BaseTrackingData {
		return BaseTrackingData(
			impressionMap = hashMapOf(
				Pair(
					Constants.EVENT_NAME, AnalyticsEvent.ReferralBannerShown.event
				)
			),
			clickMap = hashMapOf(
				Pair(
					Constants.EVENT_NAME, AnalyticsEvent.ReferralBannerClicked.event
				)
			),
			entrySourceMap = AnalyticsHelper.getEntrySourceMap(
				WidgetMeta(
					name = "profile"
				)
			),
			commonAttributes = hashMapOf(
				Pair(
					Constants.STATE, EventConstants.Value.NO_REWARDS
				)
			),
		)
	}
}
