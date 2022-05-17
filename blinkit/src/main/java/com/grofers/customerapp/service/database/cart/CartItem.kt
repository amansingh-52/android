package com.grofers.customerapp.service.database.cart

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.grofers.customerapp.service.database.CartKeys
import com.grofers.customerapp.service.database.TableName

@Entity(tableName = TableName.CART)
data class CartItem(
    @PrimaryKey @ColumnInfo(name = CartKeys.ID) val Id: Int,
    @ColumnInfo(name = CartKeys.PRODUCT_ID) val productId: String,
    @ColumnInfo(name = CartKeys.MERCHANT_ID) val merchantId: Int?,
    @ColumnInfo(name = CartKeys.PRODUCT_NAME) val productName: String?,
    @ColumnInfo(name = CartKeys.QUANTITY) var quantity: Int?,
    @ColumnInfo(
        name = CartKeys.UNAVAILABLE_QUANTITY,
        defaultValue = "0"
    ) val unavailableQuantity: Int,
    @ColumnInfo(name = CartKeys.PRICE) val price: Double?,
    @ColumnInfo(name = CartKeys.MRP) val mrp: Double?,
    @ColumnInfo(name = CartKeys.UNIT) val unit: String,
    @ColumnInfo(name = CartKeys.INVENTORY) val inventory: Int?,
    @ColumnInfo(name = CartKeys.IMAGE_URL) var imageUrl: String?,
    @ColumnInfo(name = CartKeys.ADD_TIMESTAMP) var addTimestamp: String?,
    @ColumnInfo(name = CartKeys.UPDATION_TIMESTAMP) var updationTimestamp: String?,
)