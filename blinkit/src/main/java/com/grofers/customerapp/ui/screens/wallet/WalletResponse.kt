package com.grofers.customerapp.ui.screens.wallet

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.quickdelivery.ui.widgets.common.models.BaseWidgetData
import java.io.Serializable

data class WalletResponse(
    @Expose @SerializedName("balance")
    val balance: Int?,
    @Expose @SerializedName("current_timestamp")
    val currentTimestamp: Int?,
    @Expose @SerializedName("end")
    val end: Int?,
    @Expose @SerializedName("is_last")
    val isLast: Boolean?,
    @Expose @SerializedName("start")
    val start: Int?,
    @Expose @SerializedName("total_balance")
    val totalBalance: Int?,
    @Expose @SerializedName("transactions")
    val transactions: List<Transaction?>?,
    @Expose @SerializedName("wallet_type_meta")
    val walletTypeMeta: WalletTypeMeta?
): BaseWidgetData(),Serializable {
    data class Transaction(
        @Expose @SerializedName("amount")
        val amount: Int?,
        @Expose @SerializedName("cart_id")
        val cartId: Any?,
        @Expose @SerializedName("id")
        val id: Int?,
        @Expose @SerializedName("is_debit")
        val isDebit: Boolean?,
        @Expose @SerializedName("time")
        val time: Long?,
        @Expose @SerializedName("type")
        val type: Int?,
        @Expose @SerializedName("type_direction_title")
        val typeDirectionTitle: String?,
        @Expose @SerializedName("type_enum")
        val typeEnum: String?,
        @Expose @SerializedName("type_title")
        val typeTitle: String?,
        @Expose @SerializedName("wallet_type")
        val walletType: String?
    )

    data class WalletTypeMeta(
        @Expose @SerializedName("gc_wallet")
        val gcWallet: GcWallet?,
        @Expose @SerializedName("oc_wallet")
        val ocWallet: OcWallet?
    ) {
        data class GcWallet(
            @Expose @SerializedName("image_url")
            val imageUrl: String?,
            @Expose @SerializedName("wallet_title")
            val walletTitle: String?
        )

        data class OcWallet(
            @Expose @SerializedName("image_url")
            val imageUrl: String?,
            @Expose @SerializedName("wallet_title")
            val walletTitle: String?
        )
    }
}