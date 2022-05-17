package com.grofers.customerapp.service.database.cart

import androidx.room.*
import com.grofers.customerapp.service.database.CartKeys
import com.grofers.customerapp.service.database.TableName
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Query(
        "SELECT ${CartKeys.ID},${CartKeys.PRODUCT_ID},${CartKeys.MERCHANT_ID},${CartKeys.PRODUCT_NAME},${CartKeys.QUANTITY},${CartKeys.UNAVAILABLE_QUANTITY}," +
                "${CartKeys.PRICE}, ${CartKeys.MRP},${CartKeys.UNIT},${CartKeys.INVENTORY}, ${CartKeys.IMAGE_URL}, ${CartKeys.ADD_TIMESTAMP}, ${CartKeys.UPDATION_TIMESTAMP} FROM ${TableName.CART}"
    )
    fun getItems(): Flow<List<CartItem>>

    @Query("DELETE FROM ${TableName.CART}")
    fun clearData()
}
