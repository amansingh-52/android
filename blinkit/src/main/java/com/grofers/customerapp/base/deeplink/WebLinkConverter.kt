package com.grofers.customerapp.base.deeplink

import android.content.Context
import android.net.Uri
import com.blinkit.analytics.jumbo.tables.deeplink.DeeplinkEvent
import com.blinkit.blinkitCommonsKit.utils.PageConstant
import com.blinkit.blinkitCommonsKit.utils.UrlUtils.appendQueryParams
import com.grofers.customerapp.base.deeplink.analytics.DeeplinkAnalytics
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.zomato.chatsdk.chatcorekit.utils.queriesToHashMap
import com.zomato.commons.helpers.getSafely
import timber.log.Timber

private const val PATH_CART = "cart"

private const val PATH_SEARCH = "s"
private const val SEARCH_Q_QUERY_PARAM = "q"

private const val PATH_BRAND = "brand"

private const val PATH_STORE = "store"

private const val PATH_RECIPE = "recipe"
private const val PATH_USECASE = "usecase"

private const val PATH_PDP = "prn"
private const val PDP_PRID_PATH_SEGMENT = "prid"

private const val PATH_COLLECTION = "cln"
private const val COLLECTION_CLID_PATH_SEGMENT = "clid"

private const val PATH_LISTING = "cn"
private const val LISTING_CID_PATH_SEGMENT = "cid"

private const val PATH_DYNAMIC_COLLECTION = "dc"

private const val PATH_MOBILE = "mobile"

private const val PATH_LIT = "lit"
private const val PATH_PAAN = "paan"

object WebLinkConverter {

	private val litSupportedRoutes by lazy { setOf(PATH_LIT, PATH_PAAN) }

	private val supportedRoutes by lazy {
		buildSet {
			add(PATH_CART)
			addAll(listOf(PATH_SEARCH, PATH_BRAND))
			addAll(listOf(PATH_STORE, PATH_RECIPE, PATH_USECASE))
			add(PATH_PDP)
			addAll(listOf(PATH_COLLECTION, PATH_LISTING, PATH_DYNAMIC_COLLECTION))
			add(PATH_MOBILE)
			addAll(litSupportedRoutes)
		}
	}

	fun getAppUriFromWebLink(context: Context, weblink: String): Uri {
		try {
			val uri = try {
				Uri.parse(weblink)
			} catch (e: Exception) {
				return getDefaultUri(context, weblink, DeeplinkEvent.ErrorType.WEB_LINK_CANNOT_BE_PARSED)
			}

			val queryParams = uri.queriesToHashMap()
			val pathSegments = uri.pathSegments?.takeIf { it.isNotEmpty() && it[0].isNotBlank() } ?: run {
				return getHomeUri().appendQueryParams(queryParams)
			}

			return (when {
				isCartWebLink(pathSegments) -> getCartUri()

				isSearchWebLink(pathSegments, queryParams) -> getSearchUri()
				isBrandWebLink(pathSegments) -> getBrandUri(pathSegments)

				isStoreWebLink(pathSegments) -> getStoreUri(pathSegments)
				isUsecaseWebLink(pathSegments) -> getUsecaseUri(pathSegments)

				isPdpWebLink(pathSegments) -> getPdpUri(pathSegments)

				isCollectionWebLink(pathSegments) -> getCollectionUri(pathSegments)
				isListingWebLink(pathSegments) -> getListingUri(pathSegments)
				isDynamicCollectionWebLink(pathSegments) -> getDynamicCollectionUri()

				isMobileWebLink(pathSegments) || isLitWebLink(pathSegments) -> getHomeUri()

				// Cases when the flow comes here:
				// Route is supported but required params aren't present -> Open Home Page and fire Error Event
				// Route isn't supported -> Open in Chrome Custom Tab inside the App
				isUnsupportedWebLink(pathSegments) -> {
					DeeplinkAnalytics.trackDeeplinkFailure(
						context, weblink, DeeplinkEvent.ErrorType.WEB_LINK_UNSUPPORTED_ROUTE
					)
					getFullPageWebUri(uri)
				}

				else -> null
			} ?: getDefaultUri(context, weblink, DeeplinkEvent.ErrorType.WEB_LINK_UNRESOLVED)).appendQueryParams(
				queryParams
			)
		} catch (e: Exception) {
			Timber.e(e)
			return getDefaultUri(context, weblink, DeeplinkEvent.ErrorType.WEB_LINK_EXCEPTION)
		}
	}

	inline fun buildUri(builderAction: Uri.Builder.() -> Unit): Uri {
		val uriBuilder = Uri.Builder().scheme("grofers")
		uriBuilder.builderAction()
		return uriBuilder.build()
	}

	fun getHomeUri(): Uri = buildUri { authority(PageConstant.HOME) }

	private fun getDefaultUri(context: Context, link: String, @DeeplinkEvent.ErrorType error: String): Uri {
		DeeplinkAnalytics.trackDeeplinkFailure(context, link, error)
		return getHomeUri()
	}

	// https://blinkit.com/cart
	private fun isCartWebLink(pathSegments: List<String>): Boolean = PATH_CART == pathSegments[0]

	// grofers://cart
	private fun getCartUri(): Uri = buildUri { authority(PageConstant.CART) }

	// https://blinkit.com/s/?q=patanjali+face+wash&suggestion_type=0&t=1
	private fun isSearchWebLink(pathSegments: List<String>, queryParams: HashMap<String, String>): Boolean =
		PATH_SEARCH == pathSegments[0] && queryParams[SEARCH_Q_QUERY_PARAM].isNullOrBlank().not()

	// grofers://search
	private fun getSearchUri(): Uri = buildUri { authority(PageConstant.SEARCH_LISTING) }

	// https://blinkit.com/brand/patanjali
	private fun isBrandWebLink(pathSegments: List<String>): Boolean =
		pathSegments.size >= 2 && PATH_BRAND == pathSegments[0]

	// grofers://search?q=patanjali
	private fun getBrandUri(pathSegments: List<String>): Uri = buildUri {
		authority(PageConstant.SEARCH_LISTING).appendQueryParameter(SEARCH_Q_QUERY_PARAM, pathSegments[1])
	}

	// https://blinkit.com/store/yogabar
	private fun isStoreWebLink(pathSegments: List<String>): Boolean =
		pathSegments.size >= 2 && PATH_STORE == pathSegments[0]

	// grofers://store/yogabar
	private fun getStoreUri(pathSegments: List<String>): Uri = buildUri {
		authority(PageConstant.STORE).appendPath(pathSegments[1])
	}

	// https://blinkit.com/recipe/54067
	// https://blinkit.com/usecase/54067
	private fun isUsecaseWebLink(pathSegments: List<String>): Boolean =
		pathSegments.size >= 2 && (PATH_RECIPE == pathSegments[0] || PATH_USECASE == pathSegments[0])

	// grofers://usecase/54067
	private fun getUsecaseUri(pathSegments: List<String>): Uri = buildUri {
		authority(PageConstant.USECASE)
		pathSegments.subList(1, pathSegments.size).forEach { appendPath(it) }
	}

	// https://blinkit.com/prn/haldirams-bhujia/prid/19266
	private fun isPdpWebLink(pathSegments: List<String>): Boolean = PATH_PDP == pathSegments[0] && pathSegments
		.getSafely(pathSegments.indexOf(PDP_PRID_PATH_SEGMENT) + 1)
		.isNullOrBlank()
		.not()

	// grofers://pdp?productId=19266&is_weblink=true
	private fun getPdpUri(pathSegments: List<String>): Uri = buildUri {
		authority(PageConstant.PRODUCT_DETAIL)
		appendQueryParameter(
			CommonLib.BundleConstants.PRODUCT_ID, pathSegments[pathSegments.indexOf(PDP_PRID_PATH_SEGMENT) + 1]
		)
		appendQueryParameter(CommonLib.BundleConstants.IS_WEBLINK, true.toString())
	}

	// https://blinkit.com/cln/everyday-low-prices/clid/639810fabcef220024fa2cac
	private fun isCollectionWebLink(pathSegments: List<String>): Boolean =
		PATH_COLLECTION == pathSegments[0] && pathSegments
			.getSafely(pathSegments.indexOf(COLLECTION_CLID_PATH_SEGMENT) + 1)
			.isNullOrBlank()
			.not()

	// grofers://collection-products?collection_id=639810fabcef220024fa2cac
	private fun getCollectionUri(pathSegments: List<String>): Uri = buildUri {
		authority(PageConstant.COLLECTION)
		appendQueryParameter(
			CommonLib.COLLECTION_ID, pathSegments[pathSegments.indexOf(COLLECTION_CLID_PATH_SEGMENT) + 1]
		)
		pathSegments
			.getSafely(pathSegments.indexOf(COLLECTION_CLID_PATH_SEGMENT) + 2)
			.takeIf { it.isNullOrBlank().not() }
			?.let { appendQueryParameter(CommonLib.COLLECTION_CAT_ID, it) }
	}

	// https://blinkit.com/cn/soft-drinks/cid/332/1102
	private fun isListingWebLink(pathSegments: List<String>): Boolean = PATH_LISTING == pathSegments[0] && pathSegments
		.getSafely(pathSegments.indexOf(LISTING_CID_PATH_SEGMENT) + 1)
		.isNullOrBlank()
		.not()

	// grofers://listing?lo_cat=332&l1_cat=1102
	private fun getListingUri(pathSegments: List<String>): Uri = buildUri {
		authority(PageConstant.PRODUCT_LISTING)
		appendQueryParameter(
			CommonLib.LISITNG_PRIMARY_CAT_ID, pathSegments[pathSegments.indexOf(LISTING_CID_PATH_SEGMENT) + 1]
		)
		pathSegments
			.getSafely(pathSegments.indexOf(LISTING_CID_PATH_SEGMENT) + 2)
			.takeIf { it.isNullOrBlank().not() }
			?.let { appendQueryParameter(CommonLib.LISITNG_SECONDARY_CAT_ID, it) }
	}

	// https://blinkit.com/dc?collection_uuid=OTg3NjU0MzIxMjM0NTA1MDM=
	private fun isDynamicCollectionWebLink(pathSegments: List<String>): Boolean =
		PATH_DYNAMIC_COLLECTION == pathSegments[0]

	// grofers://dynamic-collection
	private fun getDynamicCollectionUri(): Uri = buildUri { authority(PageConstant.DYNAMIC_COLLECTION) }

	// https://blinkit.com/mobile
	private fun isMobileWebLink(pathSegments: List<String>): Boolean = PATH_MOBILE == pathSegments[0]

	// https://blinkit.com/lit
	// https://blinkit.com/paan
	private fun isLitWebLink(pathSegments: List<String>): Boolean = litSupportedRoutes.contains(pathSegments[0])

	private fun isUnsupportedWebLink(pathSegments: List<String>): Boolean =
		supportedRoutes.contains(pathSegments[0]).not()

	private fun getFullPageWebUri(uri: Uri): Uri = buildUri {
		authority(BlinkitPageConstant.WEB_PAGE_FULL)
		appendQueryParameter(CommonLib.BundleConstants.INTERNAL_WEB_URL, uri.toString())
	}
}
