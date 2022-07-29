package com.grofers.customerapp.ui.screens.wallet

import com.blinkit.blinkitCommonsKit.models.BaseWidgetData
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class WalletResponse(
    @Expose @SerializedName("balance")
    val balance: Int? = null,
    @Expose @SerializedName("current_timestamp")
    val currentTimestamp: Int? = null,
    @Expose @SerializedName("end")
    val end: Int? = null,
    @Expose @SerializedName("is_last")
    val isLast: Boolean? = null,
    @Expose @SerializedName("start")
    val start: Int? = null,
    @Expose @SerializedName("total_balance")
    val totalBalance: Int? = null,
    @Expose @SerializedName("transactions")
    val transactions: List<Transaction?>? = null,
    @Expose @SerializedName("wallet_type_meta")
    val walletTypeMeta: WalletTypeMeta? = null
): BaseWidgetData(),Serializable {
    data class Transaction(
        @Expose @SerializedName("amount")
        val amount: Int? = null,
        @Expose @SerializedName("cart_id")
        val cartId: Any? = null,
        @Expose @SerializedName("id")
        val id: Int? = null,
        @Expose @SerializedName("is_debit")
        val isDebit: Boolean? = null,
        @Expose @SerializedName("time")
        val time: Long? = null,
        @Expose @SerializedName("type")
        val type: Int? = null,
        @Expose @SerializedName("type_direction_title")
        val typeDirectionTitle: String? = null,
        @Expose @SerializedName("type_enum")
        val typeEnum: String? = null,
        @Expose @SerializedName("type_title")
        val typeTitle: String? = null,
        @Expose @SerializedName("wallet_type")
        val walletType: String? = null
    )

    data class WalletTypeMeta(
        @Expose @SerializedName("gc_wallet")
        val gcWallet: GcWallet? = null,
        @Expose @SerializedName("oc_wallet")
        val ocWallet: OcWallet? = null
    ) {
        data class GcWallet(
            @Expose @SerializedName("image_url")
            val imageUrl: String? = null,
            @Expose @SerializedName("wallet_title")
            val walletTitle: String? = null
        )

        data class OcWallet(
            @Expose @SerializedName("image_url")
            val imageUrl: String? = null,
            @Expose @SerializedName("wallet_title")
            val walletTitle: String? = null
        )
    }
}