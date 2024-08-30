package com.grofers.customerapp.utils

import android.app.Activity
import android.content.Context
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import com.blinkit.base.core.analytics.ScreenTracker
import com.blinkit.base.utility.extensions.camelToSnakeCase
import com.blinkit.base.utility.stack.activity.ActivityStackManager
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType.CommonWidgetized
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType.Others
import com.blinkit.blinkitCommonsKit.init.BlinkitCommonsKitInit
import com.blinkit.blinkitCommonsKit.utils.DeeplinkRoutes
import com.blinkit.blinkitCommonsKit.utils.extensions.getDeeplink
import com.blinkit.blinkitCommonsKit.utils.extensions.getDeeplinkHostPage
import com.blinkit.monitoring.crash.constants.UIType
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.screen.ScreenMeta
import com.zomato.commons.helpers.getSafely

private const val LANDING_PAGE = "LANDING_PAGE"
private const val PRINT_LANDING_PAGE = "PRINT_LANDING_PAGE"

object PageNameHelper {

	private val uiTypeStrings by lazy { setOf(UIType.APPLICATION, UIType.ACTIVITY, UIType.FRAGMENT, UIType.DEEPLINK) }

	fun getPageName(): String = ActivityStackManager.peekRunningActivity()?.get()?.getPageName().orEmpty()
	fun getPageUrl(): String = ActivityStackManager.peekRunningActivity()?.get()?.getPageUrl().orEmpty()

	fun Context.getPageName(): String = (this as? FragmentActivity)?.getPageName().orEmpty()

	fun Activity.getPageName(): String {
		val default = javaClass.simpleName.format()

		val activity = this as? FragmentActivity ?: return default
		return with(activity) {
			supportFragmentManager.fragments.filterNotNull().find { it.isVisible || it.userVisibleHint }?.getPageName()
				?: intent?.getDeeplink()?.getDeeplinkHostPage()?.format()
		} ?: default
	}

	fun Activity.getPageUrl(): String = (this as? FragmentActivity)?.intent?.getDeeplink() ?: getPageName()

	fun Fragment.getPageName(): String {
		val default = javaClass.simpleName.format()

		val screenName = (this as? ScreenTracker)?.getScreenName() ?: return default
		return with(screenName) {
			takeIf { it != CommonWidgetized.type }
				?: (this@getPageName as? ScreenMeta)?.getScreenAttributesModel()?.pageMeta?.name ?: this
		}.takeIf { it.isNotBlank() && it != EventConstants.Value.DEFAULT_STRING }?.format() ?: default
	}

	fun Fragment.getPageUrl(): String = (this as? ScreenTracker)?.getScreenUrl() ?: getPageName()

	fun ScreenType.getPageName() = (BlinkitCommonsKitInit.blinkitCommonsKitCallback
		.getPageNameFromUrl(url)
		.takeIf { this is CommonWidgetized || this is Others } ?: type).format(url)

	private fun String.format(url: String? = null): String {
		val routePath = url
			?.split("/")
			?.filter { it in DeeplinkRoutes.paths || it == DeeplinkRoutes.BOTTOM_SHEET_API_ROUTE }
			?.joinToString("_")
			?.camelToSnakeCase()
			?.takeIf { it.isNotBlank() }

		var formatted = trim('/').camelToSnakeCase()

		uiTypeStrings.forEach {
			formatted = formatted.removePrefix("${it}_").removeSuffix("_${it}")
		}

		formatted = formatted.split('/').extractName() ?: formatted

		formatted = if (routePath != null) formatted.removePrefix("${routePath}_") else formatted

		val transformedName = if (formatted == LANDING_PAGE) PRINT_LANDING_PAGE else formatted

		return if (routePath != null) "${routePath}_$transformedName" else transformedName
	}

	private fun List<String>.extractName(): String? = getSafely(0)?.let {
		with(it) { if (lowercase() in DeeplinkRoutes.paths) joinToString("_") else this }
	}
}
