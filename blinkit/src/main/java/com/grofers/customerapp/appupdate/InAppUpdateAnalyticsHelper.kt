package com.grofers.customerapp.appupdate

import com.blinkit.appupdate.core.constants.AppUpdateType
import com.blinkit.appupdate.core.interfaces.AppUpdateListener
import com.blinkit.appupdate.core.interfaces.AppUpdateMeta
import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.common.EventConstants
import com.grofers.quickdelivery.base.tracking.Constants

class InAppUpdateAnalyticsHelper: AppUpdateListener {

	override fun onAppUpdateShown(appUpdateType: AppUpdateType, meta: AppUpdateMeta?) {
		super.onAppUpdateShown(appUpdateType, meta)
		ImpressionAnalytics.shown(
			hashMapOf(
				Pair(Constants.EVENT_NAME, EventConstants.Name.IN_APP_UPDATE_DIALOG_SHOWN), Pair(
					Constants.EVENT_SOURCE_IDENTIFIER,
					(meta as? BlinkitAppUpdateMeta)?.entrySource ?: BlinkitAppUpdateMeta.DEFAULT_ENTRY_SOURCE
				)
			)
		)
	}

	override fun onAppUpdatePositiveButtonClicked(appUpdateType: AppUpdateType, meta: AppUpdateMeta?) {
		super.onAppUpdatePositiveButtonClicked(appUpdateType, meta)
		InteractionAnalytics.trackAction(
			hashMapOf(
				Pair(Constants.EVENT_NAME, EventConstants.Name.IN_APP_UPDATE_DIALOG_CLICK),
				Pair(EventConstants.Key.CLICK_SOURCE, EventConstants.Value.DialogClickSource.POSITIVE_BUTTON),
				Pair(
					Constants.EVENT_SOURCE_IDENTIFIER,
					(meta as? BlinkitAppUpdateMeta)?.entrySource ?: BlinkitAppUpdateMeta.DEFAULT_ENTRY_SOURCE
				)
			)
		)
	}

	override fun onAppUpdateNegativeButtonClicked(appUpdateType: AppUpdateType, meta: AppUpdateMeta?) {
		super.onAppUpdateNegativeButtonClicked(appUpdateType, meta)
		InteractionAnalytics.trackAction(
			hashMapOf(
				Pair(Constants.EVENT_NAME, EventConstants.Name.IN_APP_UPDATE_DIALOG_CLICK),
				Pair(EventConstants.Key.CLICK_SOURCE, EventConstants.Value.DialogClickSource.NEGATIVE_BUTTON),
				Pair(
					Constants.EVENT_SOURCE_IDENTIFIER,
					(meta as? BlinkitAppUpdateMeta)?.entrySource ?: BlinkitAppUpdateMeta.DEFAULT_ENTRY_SOURCE
				)
			)
		)
	}

	override fun onAppUpdateFailed(appUpdateType: AppUpdateType, meta: AppUpdateMeta?) {
		super.onAppUpdateFailed(appUpdateType, meta)
		InteractionAnalytics.trackAction(
			hashMapOf(
				Pair(Constants.EVENT_NAME, EventConstants.Name.IN_APP_UPDATE_FAILED), Pair(
					Constants.EVENT_SOURCE_IDENTIFIER,
					(meta as? BlinkitAppUpdateMeta)?.entrySource ?: BlinkitAppUpdateMeta.DEFAULT_ENTRY_SOURCE
				)
			)
		)
	}
}
