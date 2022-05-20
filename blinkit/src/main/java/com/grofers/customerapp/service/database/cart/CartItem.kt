package com.grofers.customerapp.service.database.cart

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.grofers.customerapp.service.database.TableName

@Entity(tableName = TableName.CART)
data class CartItem(
    @PrimaryKey @ColumnInfo(name = "_id") val Id: Int?,
    @ColumnInfo(name = "product_id", defaultValue = "'-NA-'") val productId: String?,
    @ColumnInfo(name = "merchant_id") val merchantId: String,
    @ColumnInfo(name = "product_name") val productName: String,
    @ColumnInfo(name = "quantity", defaultValue = "1") var quantity: Int,
    @ColumnInfo(
        name = "unavailable_quantity",
        defaultValue = "0"
    ) val unavailableQuantity: Int?,
    @ColumnInfo(name = "price") val price: Double,
    @ColumnInfo(name = "mrp") val mrp: String? = "0",
    @ColumnInfo(name = "unit") val unit: String,
    @ColumnInfo(name = "inventory") val inventory: Int,
    @ColumnInfo(name = "image_url") var imageUrl: String,
    @ColumnInfo(name = "updation_timestamp", defaultValue = "0") var updationTimestamp: Int,
    @ColumnInfo(name = "add_timestamp", defaultValue = "0") var addTimestamp: Int?,

    @ColumnInfo(name = "sbc_price", defaultValue = "0") val sbc_price: Double?,
    @ColumnInfo(name = "mapping_mov", defaultValue = "0") val mapping_mov: Int?,
    @ColumnInfo(name = "product_status", defaultValue = "0") val product_status: Int,
    @ColumnInfo(name = "min_order", defaultValue = "250") val min_order: Int,
    @ColumnInfo(name = "type_id", defaultValue = "0") val type_id: Int,
    @ColumnInfo(name = "is_subscribable", defaultValue = "0") val is_subscribable: Int?,
    @ColumnInfo(name = "referral_points", defaultValue = "0") val referral_points: Int?,
    @ColumnInfo(name = "sbc_enabled", defaultValue = "0") val sbc_enabled: Int?,
    @ColumnInfo(name = "seller_id", defaultValue = "0") val seller_id: Int?,
    @ColumnInfo(name = "ww_reward_points", defaultValue = "0") val ww_reward_points: Int?,
    @ColumnInfo(name = "chain_id", defaultValue = "0") val chain_id: Int?,
    @ColumnInfo(name = "is_auto_added", defaultValue = "0") val is_auto_added: Int?,
    @ColumnInfo(name = "user_message_limit", defaultValue = "0") val user_message_limit: Int?,
    @ColumnInfo(name = "delivery_charges", defaultValue = "0") val delivery_charges: Int?,
    @ColumnInfo(
        name = "billbuster_previously_bought",
        defaultValue = "0"
    ) val billbuster_previously_bought: Int?,
    @ColumnInfo(name = "product_subtype", defaultValue = "''") var product_subtype: String?,
    @ColumnInfo(name = "offer", defaultValue = "''") var offer: String?,
    @ColumnInfo(name = "cart_id") var cart_id: String?,
    @ColumnInfo(name = "auto_added_header", defaultValue = "''") var auto_added_header: String?,
    @ColumnInfo(name = "delivery_badge_heading") var delivery_badge_heading: String?,
    @ColumnInfo(name = "renewal_date", defaultValue = "''") var renewal_date: String?,
    @ColumnInfo(name = "delivery_type", defaultValue = "''") var delivery_type: String?,
    @ColumnInfo(name = "brand") var brand: String?,
    @ColumnInfo(name = "root_category_ids", defaultValue = "'-NA-'") var root_category_ids: String?,
    @ColumnInfo(name = "l0_category") var l0_category: String?,
    @ColumnInfo(name = "l1_category") var l1_category: String?,
    @ColumnInfo(name = "l2_category") var l2_category: String?,
    @ColumnInfo(name = "sbc_offer", defaultValue = "''") var sbc_offer: String?,
    @ColumnInfo(name = "message_info", defaultValue = "''") var message_info: String?,
    @ColumnInfo(name = "auto_added_body", defaultValue = "''") var auto_added_body: String?,
    @ColumnInfo(name = "ptype") var ptype: String?,
    @ColumnInfo(
        name = "merchant_category_ids",
        defaultValue = "'-NA-'"
    ) var merchant_category_ids: String?,
    @ColumnInfo(name = "product_message", defaultValue = "''") var product_message: String?,
    @ColumnInfo(name = "business_type", defaultValue = "''") var business_type: String?,
    @ColumnInfo(name = "delivery_badge_subheading") var delivery_badge_subheading: String?,
    @ColumnInfo(name = "product_type", defaultValue = "''") var product_type: String?,
    @ColumnInfo(name = "leaf_category_id", defaultValue = "'-NA-'") var leaf_category_id: String?,
    @ColumnInfo(name = "merchant_name") var merchant_name: String,
)