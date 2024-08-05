package com.grofers.customerapp.base

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.core.app.ActivityOptionsCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.blinkit.analytics.jumbo.tables.deeplink.DeeplinkEvent
import com.blinkit.base.utility.activitystackmanager.ActivityStackManager
import com.blinkit.blinkitCommonsKit.base.action.interfaces.TransitionProvider
import com.blinkit.blinkitCommonsKit.models.base.IRequestCodeProvider
import com.blinkit.blinkitCommonsKit.models.base.IntentDataProvider
import com.blinkit.blinkitCommonsKit.models.base.QDBaseModel
import com.blinkit.blinkitCommonsKit.models.base.QDBottomSheetModel
import com.blinkit.blinkitCommonsKit.models.base.QDPageModel
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.UrlUtils
import com.blinkit.blinkitCommonsKit.utils.UrlUtils.getQueryParameterSafely
import com.blinkit.blinkitCommonsKit.utils.extensions.dismissAllDialogs
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.blinkit.blinkitCommonsKit.utils.extensions.showSafely
import com.grofers.customerapp.base.deeplink.analytics.DeeplinkAnalytics
import com.grofers.customerapp.common.deeplink.BlinkitModelFetcher
import com.grofers.customerapp.ui.screens.home.HomeActivity
import com.grofers.customerapp.ui.webviews.ChromeCustomTab
import com.grofers.customerapp.ui.webviews.QDCustomTabModel
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.common.deeplink.QDDeeplinkHelper
import com.grofers.quickdelivery.init.QuickDeliveryLib
import com.zomato.ui.atomiclib.utils.activity

/**
 * Created by shubhamgupta on 11/04/22
 */

const val DEEPLINK_MODEL = "model"
private const val DEGRADED_DEEPLINK_QUERY_PARAM = "direct_link"

object DeeplinkHelper {

	fun handleDeeplinkActionData(
		context: Context,
		deeplink: String,
		extraParams: Map<String, Any>? = null,
		transitionProvider: TransitionProvider? = null
	): Boolean = BlinkitModelFetcher.getCustomIntent(context, deeplink)?.let {
		QDDeeplinkHelper.onDeepLinkSupported(context, deeplink, extraParams) {
			fireDeeplink(context, customIntent = it, transitionProvider = transitionProvider)
		}
	} ?: BlinkitModelFetcher.getModel(deeplink, extraParams)?.let {
		QDDeeplinkHelper.onDeepLinkSupported(context, deeplink, extraParams) {
			fireDeeplink(context, model = it, transitionProvider = transitionProvider)
		}
	} ?: QuickDeliveryLib.handleDeeplink(context, deeplink, transitionProvider)

	fun handleDeeplinkPostLogin() {
		safeLet(
			CommonUtils.getPageToOpenPostLogin(), ActivityStackManager.peekRunningActivity()?.get()
		) { model, ctx ->
			fireDeeplink(ctx, model)
			CommonUtils.setPageToOpenPostLogin(null)
		}
	}

	fun isSourceDeeplinkDegraded() = DeeplinkAnalytics.sourceDeeplink
		?.let { UrlUtils.getDecodedUri(it) }
		?.getQueryParameterSafely(DEGRADED_DEEPLINK_QUERY_PARAM)
		.toBoolean()

	private fun fireDeeplink(
		context: Context,
		model: QDBaseModel? = null,
		customIntent: Intent? = null,
		transitionProvider: TransitionProvider? = null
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
				val intent = Intent(context, model.clazz).apply {
					(model as? IntentDataProvider)?.let { flags = it.flag }
					putExtras(Bundle().apply { putSerializable(DEEPLINK_MODEL, model) })
				}

				safeLet(
					(model as? IRequestCodeProvider)?.requestCode, (context as? FragmentActivity)
				) { requestCode, fragmentActivity ->
					fragmentActivity.startActivityForResult(intent, requestCode)
				} ?: run {
					val options = safeLet(
						context.activity(), transitionProvider?.sharedElementAndTransitionNameList
					) { activity, sharedElementsList ->
						if (CommonUtils.isTransitionInProgress) {
							return true
						}
						CommonUtils.isTransitionInProgress = true
						activity.window?.sharedElementsUseOverlay = false
						ActivityOptionsCompat.makeSceneTransitionAnimation(activity, *sharedElementsList.toTypedArray())
					}
					context.startActivity(intent, options?.toBundle())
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

	fun openAppStartDeeplink(context: Context, deeplink: String?, remoteConfigUtils: RemoteConfigUtils): Boolean {
		if (deeplink.isNullOrEmpty() || Uri.parse(deeplink).host == null) return false

		val isDeeplinkHandled =
			handleDeeplinkActionData(context, deeplink, mapOf(Pair("remote_config", remoteConfigUtils)))

		if (isDeeplinkHandled) DeeplinkAnalytics.trackDeeplinkEvent(DeeplinkEvent.EventName.DEEPLINK_HANDLED, deeplink)
		else DeeplinkAnalytics.trackDeeplinkFailure(context, deeplink, DeeplinkEvent.ErrorType.IN_APP_LINK_UNSUPPORTED)

		return isDeeplinkHandled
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
