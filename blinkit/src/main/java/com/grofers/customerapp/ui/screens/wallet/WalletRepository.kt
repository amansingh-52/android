package com.grofers.customerapp.ui.screens.wallet

import com.blinkit.blinkitCommonsKit.base.api.BaseRepository
import com.blinkit.blinkitCommonsKit.base.api.interfaces.RvListHolder
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.models.ApiParams
import com.blinkit.blinkitCommonsKit.models.BaseWidgetData
import com.blinkit.blinkitCommonsKit.models.Pagination
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.utils.BlinkitUniversalTransformer
import com.grofers.quickdelivery.ui.WidgetConstants.TYPE_WALLET_DETAIL
import com.grofers.quickdelivery.ui.widgets.CuratedDataHolder
import com.grofers.quickdelivery.ui.widgets.common.models.WidgetModel
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.config.LayoutConfigData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.snippets.SnippetConfigSeparatorType
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import com.zomato.ui.lib.organisms.snippets.imagetext.v2type10.V2ImageTextSnippetDataType10

class WalletRepository : BaseRepository<WalletResponse, WalletApi>(WalletApi::class.java, NetworkConstants.BLINKIT_TAG) {
    private var walletId: Long = PreferencesManager.getLong(CommonLib.SharedPrefsKeys.WALLET_ID, 0)

    override suspend fun fetchPageDataFromApi(apiParams: ApiParams?, forceRefresh: Boolean): WalletResponse {
        return service.loadWallet(
            walletId.toString()
        )
    }

    override suspend fun fetchNextPageDataFromApi(pagination: Pagination): WalletResponse? {
        return service.loadNextWalletResponse(pagination.nextUrl.orEmpty())
    }

    override fun transformData(data: WalletResponse): RvListHolder {
        val widgetList = mutableListOf<WidgetModel<BaseWidgetData>>()
        val walletOrderDetailWidget = WidgetModel(type = TYPE_WALLET_DETAIL, data = data)
        widgetList.add(walletOrderDetailWidget)
        val transformItems = widgetList.let { BlinkitUniversalTransformer.transformItems(it) }
        val newTransformItemList: MutableList<UniversalRvData> = ArrayList()
        transformItems.forEach {
            newTransformItemList.add(it)
            newTransformItemList.add(SnippetConfigSeparatorType(SnippetConfigSeparatorType.LINE))
        }
        val pagination = when (data.isLast) {
            false -> "/v2/wallet/${walletId}/history?start=${data.end}&end=${data.end?.let { it + 10 }}"
            else -> null
        }
        if (data.start == 0) {
            newTransformItemList.add(0, getTransactionHeader())
        }
        return CuratedDataHolder(newTransformItemList, Pagination(pagination))
    }

    private fun getTransactionHeader(): V2ImageTextSnippetDataType10 {
        return V2ImageTextSnippetDataType10(
            titleData = TextData(
                ResourceUtils.getString(com.grofers.customerapp.R.string.transaction_history),
                color = ColorData(ColorName.BLACK, VariationType.VARIATION_900),
                font = TextSizeData(
                    weight = FontName.BOLD,
                    size = VariationType.VARIATION_500
                )
            ), layoutConfig = LayoutConfigData(
                paddingTop = com.grofers.quickdelivery.R.dimen.qd_margin_8
            )
        )
    }
}