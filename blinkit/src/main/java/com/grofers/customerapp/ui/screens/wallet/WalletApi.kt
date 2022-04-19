package com.grofers.customerapp.ui.screens.wallet

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Url

interface WalletApi {
    @GET(WalletConstants.Api.PATH_WALLET)
    suspend fun loadWallet(
        @Path(WalletConstants.WALLET_ID) walletId: String?
    ): WalletResponse

    @GET
    suspend fun loadNextWalletResponse(@Url url: String): WalletResponse
}