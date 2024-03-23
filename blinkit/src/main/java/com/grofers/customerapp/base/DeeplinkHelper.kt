package com.grofers.customerapp.base

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.blinkit.blinkitCommonsKit.models.base.IRequestCodeProvider
import com.blinkit.blinkitCommonsKit.models.base.IntentDataProvider
import com.blinkit.blinkitCommonsKit.models.base.QDBaseModel
import com.blinkit.blinkitCommonsKit.models.base.QDBottomSheetModel
import com.blinkit.blinkitCommonsKit.models.base.QDPageModel
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.PageConstant
import com.blinkit.blinkitCommonsKit.utils.extensions.dismissAllDialogs
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.blinkit.blinkitCommonsKit.utils.extensions.showSafely
import com.grofers.customerapp.base.deeplink.analytics.DeeplinkAnalytics
import com.grofers.customerapp.base.deeplink.analytics.constants.DeeplinkErrorType
import com.grofers.customerapp.base.deeplink.analytics.constants.DeeplinkEventName
import com.grofers.customerapp.common.deeplink.BlinkitModelFetcher
import com.grofers.customerapp.ui.screens.home.HomeActivity
import com.grofers.customerapp.ui.webviews.ChromeCustomTab
import com.grofers.customerapp.ui.webviews.QDCustomTabModel
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.common.deeplink.QDDeeplinkHelper
import com.grofers.quickdelivery.init.QuickDeliveryLib

/**
 * Created by shubhamgupta on 11/04/22
 */

const val DEEPLINK_MODEL = "model"

object DeeplinkHelper {

	fun handleDeeplinkActionData(
		context: Context, deeplink: String, extraParams: Map<String, Any>? = null
	): Boolean = BlinkitModelFetcher.getCustomIntent(context, deeplink)?.let {
		QDDeeplinkHelper.onDeepLinkSupported(context, deeplink, extraParams) {
			fireDeeplink(context, customIntent = it)
		}
	} ?: BlinkitModelFetcher.getModel(deeplink, extraParams)?.let {
		QDDeeplinkHelper.onDeepLinkSupported(context, deeplink, extraParams) {
			fireDeeplink(context, model = it)
		}
	} ?: QuickDeliveryLib.handleDeeplink(context, deeplink)

	fun handleDeeplinkPostLogin() {
		safeLet(
			CommonUtils.getPageToOpenPostLogin(), QuickDeliveryLib.stackManager.peekRunningActivity()?.get()
		) { model, ctx ->
			fireDeeplink(ctx, model)
			CommonUtils.setPageToOpenPostLogin(null)
		}
	}

	private fun fireDeeplink(
		context: Context, model: QDBaseModel? = null, customIntent: Intent? = null
	): Boolean {
		if (customIntent != null) {
			context.startActivity(customIntent)
			return true
		}

		if (ignoreDeeplink(context, model)) return true

		return when (model) {

			is QDCustomTabModel -> {
				model.url?.let {
					ChromeCustomTab.openCustomTab(it, context, remoteConfigUtils = model.remoteConfigUtils)
					true
				} ?: false
			}

			is QDPageModel -> {
				val bundle = Bundle()
				bundle.putSerializable(DEEPLINK_MODEL, model)
				val intent = Intent(context, model.clazz)
				intent.putExtras(bundle)

				safeLet(
					(model as? IRequestCodeProvider)?.requestCode, (context as? FragmentActivity)
				) { requestCode, fragmentActivity ->
					fragmentActivity.startActivityForResult(intent, requestCode)
				} ?: run {
					context.startActivity(intent)
				}

				true
			}

			is QDBottomSheetModel -> {
				(context as? FragmentActivity)?.let { fragmentActivity ->
					fragmentActivity.lifecycleScope.launchWhenStarted {
						fragmentActivity.dismissAllDialogs()
						model.bottomSheetDialogFragment.showSafely(
							fragmentActivity.supportFragmentManager, model.bottomSheetDialogFragment.tag
						)
					}
					true
				} ?: false
			}

			else -> false
		}
	}

	fun openNativeDeeplink(context: Context, deeplink: String?, remoteConfigUtils: RemoteConfigUtils) {
		if (deeplink.isNullOrEmpty() || Uri.parse(deeplink).host == null) return

		val isDeeplinkHandled =
			handleDeeplinkActionData(context, deeplink, mapOf(Pair("remote_config", remoteConfigUtils)))

		if (isDeeplinkHandled) DeeplinkAnalytics.trackDeeplinkEvent(DeeplinkEventName.DEEPLINK_HANDLED, deeplink)
		else DeeplinkAnalytics.trackDeeplinkFailure(context, deeplink, DeeplinkErrorType.IN_APP_LINK_UNSUPPORTED)
	}

	private fun ignoreDeeplink(context: Context, model: QDBaseModel?): Boolean {

		val intent = (model as? QDPageModel)?.let { qdModel ->
			Intent(context, qdModel.clazz).apply {
				putExtras(Bundle().apply {
					putSerializable(QDDeeplinkHelper.MODEL, model)
					(model as? IntentDataProvider)?.let { flags = it.flag }
				})
			}
		}

		return intent?.let {
			when (context) {
				is Activity -> {
					((context.intent.extras == intent.extras) && context.intent.filterEquals(intent)) || (intent.component?.className.equals(
						HomeActivity::class.java.name
					))
				}
				else -> false
			}
		} ?: false
	}
}
