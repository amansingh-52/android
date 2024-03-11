package com.grofers.customerapp.base.deeplink

import android.content.Intent
import android.net.Uri
import android.text.TextUtils
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.utils.PageConstant
import com.blinkit.blinkitCommonsKit.utils.UrlUtils.appendQueryParams
import com.grofers.customerapp.BlinkitApplication
import com.blinkit.blinkitCommonsKit.utils.UrlUtils.getQueryParameterSafely
import com.grofers.customerapp.R.string
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.grofers.customerapp.utils.Utils.getDeeplinkString
import com.grofers.quickdelivery.common.deeplink.QDDeeplinkHelper.trackDeeplinkFailure
import com.zomato.chatsdk.chatcorekit.utils.queriesToHashMap
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.helpers.isNullOrEmpty
import com.zomato.ui.atomiclib.utils.getSafely
import timber.log.Timber

private const val WEB_GET_SEARCH_QUERY_PARAM = "q"
private const val WEB_BAND_ID_QUERY_PARAM = "brand"
private const val WEB_STORE_ID_QUERY_PARAM = "store"
private const val WEB_RECIPE_ID_QUERY_PARAM = "recipe"
private const val WEB_USECASE_ID_QUERY_PARAM = "usecase"
private const val WEB_PRODUCT_ID_QUERY_PARAM = "prid"
private const val WEB_LISTING_QUERY_PARAM = "cid"
private const val WEB_COLLECTION_QUERY_PARAM = "clid"
private const val WEB_DC_PATH_PARAM = "dc"

private const val WEB_PATH_MOBILE = "mobile"

object DeeplinkUtils {

	const val GROFERS_HOST = "grofers"
	const val BLINKIT_HOST = "blinkit"
	const val CLICKED_BRANCH_LINK = "+clicked_branch_link"

	private object LitPaths {
		const val LIT = "lit"
		const val PAAN = "paan"
	}

	private val SUPPORTED_ROUTES_MAP = hashMapOf(
		PageConstant.CART to "cart",
		PageConstant.COLLECTION to "cln",
		PageConstant.PRODUCT_LISTING to "cn",
		PageConstant.BRAND to "brand",
		PageConstant.SEARCH_LISTING to "s",
		PageConstant.PRODUCT_DETAIL to "prn",
		PageConstant.PAYMENT to "payment",
		PageConstant.IN_APP_WEB to "inapp-web",
		PageConstant.DYNAMIC_COLLECTION to "dc"
	)

	private val LIT_SUPPORTED_ROUTES_MAP = hashMapOf(
		LitPaths.LIT to "lit",
		LitPaths.PAAN to "paan"
	)

	//https://grofers.atlassian.net/browse/CUST-986 this story is for converting web links to grofers/blinkit schema link
	@JvmStatic
	fun convertWebToAppLink(intent: Intent?, webLink: String): Uri {
		val parsedUri = Uri.parse(webLink)
		val queryParams = parsedUri?.queriesToHashMap()

		return parsedUri?.let { webUri ->
			val pathList = webUri.pathSegments

			if (pathList.isNullOrEmpty()) return getUriForHome().appendQueryParams(queryParams)

			when {
				isSearchUri(webUri) -> {
					getUriForSearch()
				}
				isBrand(webUri) -> {
					val brandPosition = pathList.indexOf(WEB_BAND_ID_QUERY_PARAM)
					if (brandPosition >= 0) {
						getUriForSearch(
							pathList[brandPosition + 1], CommonLib.DEEPLINK_BRAND_SUGGESTION_TYPE
						)
					} else {
						getWebFullUri(webUri)
					}
				}
				isPDP(webUri) -> {
					val pridPosition = pathList.indexOf(WEB_PRODUCT_ID_QUERY_PARAM)
					getUriForPDP(pathList[pridPosition + 1])
				}
				isStore(webUri) -> {
					getStoreUri(webUri)
				}
				isUseCase(webUri) -> {
					getUsecaseUri(webUri)
				}
				isListing(webUri) -> {
					getUriForListing(pathList) ?: getWebFullUri(webUri)
				}
				isCollectionUri(webUri) -> {
					getUriForCollection(pathList) ?: getWebFullUri(webUri)
				}
				isDynamicCollectionUri(webUri) -> {
					getUriForDynamicCollection(queryParams) ?: getWebFullUri(webUri)
				}
				isPayment(webUri) -> {
					getUriForPayment(webUri.buildUpon())
				}
				isMobileUri(webUri) -> {
					getUriForHome()
				}
				isLitUri(webUri) -> {
					getUriForLit(webUri)
				}
				isInAppWeb(webUri) -> {
					getUriForInAppWeb(webUri.buildUpon())
				}
				isLinkSupportedForWebFull(pathList) -> {
					getWebFullUri(webUri)
				}
				else -> {
					null
				}
			}
		}?.appendQueryParams(queryParams) ?: openDefaultUri(webLink, intent).appendQueryParams(queryParams)
	}

	fun getUriForHome(): Uri {
		val builder = getBasicURIBuilder()
		builder.authority(PageConstant.HOME)
		return builder.build()
	}

	fun Intent.isFromWeb() = this.getDeeplinkString()?.let {
		Uri.parse(sanitizeUrl(it))?.scheme in listOf(
			ResourceUtils.getString(string.scheme_http), ResourceUtils.getString(string.scheme_https)
		)
	}

	private fun openDefaultUri(deepLink: String, intent: Intent?): Uri {
		trackDeeplinkFailure(deepLink, intent)
		return getUriForHome()
	}

	private fun isLinkSupportedForWebFull(pathList: List<String>?): Boolean {
		return !SUPPORTED_ROUTES_MAP.containsValue(pathList.getSafely(0))
	}

	private fun isCollectionUri(webUri: Uri): Boolean = (webUri.pathSegments.contains(
		SUPPORTED_ROUTES_MAP[PageConstant.COLLECTION]
	) && webUri.pathSegments.contains(
		WEB_COLLECTION_QUERY_PARAM
	))

	private fun isDynamicCollectionUri(webUri: Uri): Boolean = (webUri.pathSegments.contains(
		SUPPORTED_ROUTES_MAP[PageConstant.DYNAMIC_COLLECTION]
	) && webUri.pathSegments.contains(
		WEB_DC_PATH_PARAM
	))

	private fun getUriForCollection(pathList: List<String>): Uri? {
		val collectionIdIndex = pathList.indexOf(WEB_COLLECTION_QUERY_PARAM)
		if (collectionIdIndex >= 0) {
			val collectionId = if (pathList.size > collectionIdIndex + 1) pathList[collectionIdIndex + 1] else ""
			val catId = if (pathList.size > collectionIdIndex + 2) pathList[collectionIdIndex + 2] else ""

			return when {
				collectionId.isNotEmpty() -> {
					val builder = getBasicURIBuilder()
					builder.authority(PageConstant.COLLECTION)
					builder.appendQueryParameter(CommonLib.COLLECTION_ID, collectionId)
					if (catId.isNotEmpty()) builder.appendQueryParameter(
						CommonLib.COLLECTION_CAT_ID, catId
					)
					builder.build()
				}
				else -> null
			}
		}

		return null
	}

	private fun getWebFullUri(url: Uri): Uri {
		val builder = Uri.Builder()
		builder
			.scheme(GROFERS_HOST)
			.authority(BlinkitPageConstant.WEB_PAGE_FULL)
			.appendQueryParameter(CommonLib.BundleConstants.INTERNAL_WEB_URL, url.toString())
		return builder.build()
	}

	private fun getStoreUri(url: Uri): Uri {
		val builder = Uri.Builder()
		builder.scheme(GROFERS_HOST).authority(PageConstant.STORE).appendPath(url.lastPathSegment)
		return builder.build()
	}

	private fun getUsecaseUri(url: Uri): Uri {
		val builder = Uri.Builder()
		builder.scheme(GROFERS_HOST).authority(PageConstant.USECASE)
		url.pathSegments.subList(1, url.pathSegments.size).forEach {
			builder.appendPath(it)
		}
		return builder.build()
	}

	private fun isInAppWeb(webUri: Uri): Boolean =
		SUPPORTED_ROUTES_MAP[PageConstant.IN_APP_WEB] == (webUri.pathSegments.getSafely(0) ?: "")

	private fun getUriForInAppWeb(webUri: Uri.Builder): Uri {
		webUri.scheme(GROFERS_HOST)
		webUri.authority(BlinkitPageConstant.IN_APP_WEB)
		webUri.path("")
		return webUri.build()
	}

	private fun isSearchUri(webUri: Uri): Boolean {
		// https://grofers.com/s/?q=patanjali+face+wash&suggestion_type=0&t=1
		return SUPPORTED_ROUTES_MAP[PageConstant.SEARCH_LISTING] == (webUri.pathSegments?.getSafely(
			0
		) ?: "") && !TextUtils.isEmpty(
			webUri.getQueryParameterSafely(
				WEB_GET_SEARCH_QUERY_PARAM
			)
		)
	}

	private fun isBrand(webUri: Uri): Boolean {
		// https://grofers.com/brand/patanjali
		return webUri.pathSegments?.size ?: 0 >= 2 && WEB_BAND_ID_QUERY_PARAM == webUri.pathSegments[0]
	}

	private fun isStore(webUri: Uri): Boolean {
		// https://grofers.com/store/patanjali
		return webUri.pathSegments?.size ?: 0 >= 2 && WEB_STORE_ID_QUERY_PARAM == webUri.pathSegments[0]
	}

	private fun isUseCase(webUri: Uri): Boolean {
		// https://grofers.com/recipe/patanjali
		return (webUri.pathSegments?.size
			?: 0) >= 2 && (WEB_RECIPE_ID_QUERY_PARAM == webUri.pathSegments[0] || WEB_USECASE_ID_QUERY_PARAM == webUri.pathSegments[0])
	}

	private fun isPDP(webUri: Uri): Boolean {
		// https://grofers.com/prn/patanjali-salt/prid/53708
		return SUPPORTED_ROUTES_MAP[PageConstant.PRODUCT_DETAIL] == (webUri.pathSegments.getSafely(0)
			?: "") && webUri.pathSegments.contains(
			WEB_PRODUCT_ID_QUERY_PARAM
		)
	}

	// https://grofers.com/cn/fruits-vegetables/fruits/cid/9/924 : (l0_cat/l1_cat)
	private fun isListing(webUri: Uri): Boolean =
		webUri.pathSegments.contains(SUPPORTED_ROUTES_MAP[PageConstant.PRODUCT_LISTING]) && webUri.pathSegments.contains(
			WEB_LISTING_QUERY_PARAM
		)

	private fun isPayment(webUri: Uri): Boolean =
		SUPPORTED_ROUTES_MAP[PageConstant.PAYMENT] == (webUri.pathSegments.getSafely(0) ?: "")

	private fun isMobileUri(webUri: Uri): Boolean = (webUri.pathSegments.getSafely(0) ?: "") == WEB_PATH_MOBILE

	private fun getUriForSearch(
		searchPhrase: String? = null, suggestionType: String? = null
	): Uri {
		val builder = getBasicURIBuilder()
		builder.authority(PageConstant.SEARCH_LISTING)
		if (!TextUtils.isEmpty(searchPhrase)) builder.appendQueryParameter(
			CommonLib.BundleConstants.SEARCH_PHRASE, searchPhrase
		)
		if (!TextUtils.isEmpty(suggestionType)) builder.appendQueryParameter(
			CommonLib.BundleConstants.SEARCH_SUGGESTION_TYPE, suggestionType
		)
		return builder.build()
	}

	private fun getUriForPDP(productId: String): Uri {
		val builder = getBasicURIBuilder()
		builder.authority(PageConstant.PRODUCT_DETAIL)
		if (!TextUtils.isEmpty(productId)) builder.appendQueryParameter(
			CommonLib.BundleConstants.PRODUCT_ID, productId
		)
		builder.appendQueryParameter(CommonLib.BundleConstants.IS_WEBLINK, true.toString())
		builder.appendQueryParameter(
			com.grofers.quickdelivery.service.api.Constants.GrofersApi.PDP_MERCHANT_ID,
			PreferencesManager.get(CommonLib.MERCHANT_ID, "")
		)
		return builder.build()
	}

	private fun getUriForListing(pathList: List<String>): Uri? {
		val listingIdIndex = pathList.indexOf(WEB_LISTING_QUERY_PARAM)
		if (listingIdIndex >= 0) {
			val primaryCategoryId = if (pathList.size > listingIdIndex + 1) pathList[listingIdIndex + 1] else ""
			val secondaryCategoryId = if (pathList.size > listingIdIndex + 2) pathList[listingIdIndex + 2] else ""

			return when {
				primaryCategoryId.isNotEmpty() -> {
					val builder = getBasicURIBuilder()
					builder.authority(PageConstant.PRODUCT_LISTING)
					builder.appendQueryParameter(
						CommonLib.LISITNG_PRIMARY_CAT_ID, primaryCategoryId
					)
					if (secondaryCategoryId.isNotEmpty()) builder.appendQueryParameter(
						CommonLib.LISITNG_SECONDARY_CAT_ID, secondaryCategoryId
					)
					builder.build()
				}
				else -> null
			}
		}

		return null
	}

	private fun getUriForDynamicCollection(queryParams: HashMap<String, String>?): Uri? = getBasicURIBuilder().apply {
		authority(PageConstant.DYNAMIC_COLLECTION)
		queryParams?.forEach { (key, value) ->
			appendQueryParameter(key, value)
		}
	}.build()

	private fun getUriForLit(webUri: Uri): Uri? = when (webUri.pathSegments.getSafely(0)) {
		LitPaths.LIT, LitPaths.PAAN -> getUriForHome()
		else -> null
	}

	private fun isLitUri(webUri: Uri): Boolean = LIT_SUPPORTED_ROUTES_MAP.contains(webUri.pathSegments.getSafely(0) ?: "")

	private fun getUriForPayment(webUri: Uri.Builder): Uri {
		webUri.scheme(GROFERS_HOST)
		webUri.authority(PageConstant.PAYMENT)
		webUri.path("")
		return webUri.build()
	}

	private fun getBasicURIBuilder(): Uri.Builder {
		val builder = Uri.Builder()
		builder.scheme(GROFERS_HOST)
		return builder
	}

	/**
	 * sanitizes a given url
	 *
	 * @param url
	 * @return
	 */
	fun sanitizeUrl(url: String): String {
		var sanitizedUrl = url
		try {
			if (url.contains("\$deeplink_path")) {
				sanitizedUrl = url.replace("\$deeplink_path", "deeplink_path")
			}
		} catch (e: Exception) {
			Timber.e(e)
		}
		return sanitizedUrl
	}

	fun sanitizeReferrer(referrer: Uri?): String? = referrer
		?.toString()
		?.removePrefix("android-app://")
		?.takeIf { it != BlinkitApplication.getApplicationContext().packageName }
}
