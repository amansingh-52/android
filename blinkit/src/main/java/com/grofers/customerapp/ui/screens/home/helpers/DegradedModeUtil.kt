package com.grofers.customerapp.ui.screens.home.helpers

import androidx.fragment.app.FragmentActivity
import com.blinkit.blinkitCommonsKit.models.base.QDBottomSheetModel
import com.blinkit.blinkitCommonsKit.models.base.QDPageModel
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.grofers.customerapp.common.deeplink.BlinkitModelFetcher
import com.grofers.quickdelivery.common.deeplink.QDModelFetcher
import com.grofers.quickdelivery.init.QuickDeliveryLib

object DegradedModeUtil {

	const val DEGRADED_MODE_FALLBACK_INTERVAL = 5000L

	private val isDegradedAppLaunch
		get() = QuickDeliveryLib.quickDeliverySDKCallback.isDegradedAppLaunch()

	fun isDisabled(activity: FragmentActivity?, processedDeeplink: () -> String?): Boolean =
		isDegradedAppLaunch.not() || processedDeeplink()?.let {
			val model = BlinkitModelFetcher.getModel(it, null) ?: QDModelFetcher.getModel(it, null, null)

			val isDeeplinkTargetActivityTransparent =
				safeLet(activity, (model as? QDPageModel)?.clazz) { context, clazz ->
					CommonUtils.isActivityTransparent(context, clazz)
				} ?: false

			val isHomePageLandingDeeplink = model is QDBottomSheetModel || isDeeplinkTargetActivityTransparent

			isHomePageLandingDeeplink
		} ?: true
}
