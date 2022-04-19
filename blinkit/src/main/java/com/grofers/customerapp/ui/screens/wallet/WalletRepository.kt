package com.grofers.customerapp.ui.screens.wallet

import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.utils.BlinkitUniversalTransformer
import com.grofers.quickdelivery.base.ApiParams
import com.grofers.quickdelivery.base.BaseRepository
import com.grofers.quickdelivery.base.RvListHolder
import com.grofers.quickdelivery.ui.WidgetConstants.TYPE_WALLET_DETAIL
import com.grofers.quickdelivery.ui.widgets.CuratedDataHolder
import com.grofers.quickdelivery.ui.widgets.common.models.BaseWidgetData
import com.grofers.quickdelivery.ui.widgets.common.models.Pagination
import com.grofers.quickdelivery.ui.widgets.common.models.WidgetModel
import com.zomato.ui.atomiclib.snippets.SnippetConfigSeparatorType
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData

class WalletRepository : BaseRepository<WalletResponse, WalletApi>(WalletApi::class.java) {
    private var walletId: Long = PreferencesManager.getLong(CommonLib.SharedPrefsKeys.WALLET_ID, 0)

    override suspend fun fetchPageDataFromApi(apiParams: ApiParams?): WalletResponse {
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
            false -> "/v2/wallet/${walletId}/history?start=${data.end}&end=${data.end?.let{it+10}}"
            else -> null
        }
        return CuratedDataHolder(newTransformItemList, Pagination(pagination))
    }
}