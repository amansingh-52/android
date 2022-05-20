package com.grofers.customerapp.service.database.cart

import androidx.room.*
import com.grofers.customerapp.service.database.TableName
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Query(
        "SELECT * FROM ${TableName.CART}"
    )
    fun getItems(): Flow<List<CartItem>>

    @Query("DELETE FROM ${TableName.CART}")
    fun clearData()
}
