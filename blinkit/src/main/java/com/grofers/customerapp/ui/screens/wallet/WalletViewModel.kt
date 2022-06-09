package com.grofers.customerapp.ui.screens.wallet

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.blinkit.blinkitCommonsKit.base.BaseRvDataHolderImpl
import com.blinkit.blinkitCommonsKit.base.ScreenType
import com.grofers.quickdelivery.base.rv.BaseBlinkitSnippetInteractionProvider

class WalletViewModel(
    repository: WalletRepository,
    private val snippetInteractionProvider: BaseBlinkitSnippetInteractionProvider
) : BaseRvDataHolderImpl<WalletResponse>(repository, repository),
    BaseBlinkitSnippetInteractionProvider by snippetInteractionProvider {

    private val _walletBalance =
        MutableLiveData<String?>()
    val walletBalance: LiveData<String?>
        get() = _walletBalance

    override fun isEmptyResponse(responseData: WalletResponse) =
        responseData.transactions?.isEmpty() ?: true

    override fun getScreenType(): ScreenType = ScreenType.WALLET

    override fun onDataFetchSuccessful(responseData: WalletResponse) {
        super.onDataFetchSuccessful(responseData)
        _walletBalance.postValue(responseData.totalBalance.toString())
    }
}