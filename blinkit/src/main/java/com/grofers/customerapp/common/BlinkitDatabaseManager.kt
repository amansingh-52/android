package com.grofers.customerapp.common

import com.grofers.customerapp.service.database.DatabaseManager.database
import com.grofers.customerapp.service.database.cart.CartDao
import com.grofers.customerapp.service.database.cart.CartItem
import kotlinx.coroutines.flow.Flow

object BlinkitDatabaseManager {
    private val cartDao: CartDao by lazy { (database.cartDao()) }

    fun getAllCartItems(): Flow<List<CartItem>> {
        return cartDao.getItems()
    }

    fun deleteCartData() {
        return cartDao.clearData()
    }
}