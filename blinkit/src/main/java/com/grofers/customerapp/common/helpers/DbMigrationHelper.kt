package com.grofers.customerapp.common.helpers

object DbMigrationHelper {
    fun transformCartData(cartItems: List<com.grofers.customerapp.service.database.cart.CartItem>): List<com.grofers.quickdelivery.service.database.cart.CartItem> {
        val transformedData =
            mutableListOf<com.grofers.quickdelivery.service.database.cart.CartItem>()
        cartItems.forEach { cartItem ->
            transformedData.add(
                com.grofers.quickdelivery.service.database.cart.CartItem(
                    addTimestamp = cartItem.addTimestamp.toString(),
                    productId = cartItem.productId?.toInt() ?: 0,
                    merchantId = cartItem.merchantId.toInt(),
                    imageUrl = cartItem.imageUrl,
                    inventory = cartItem.inventory,
                    mrp = cartItem.mrp?.toDouble(),
                    price = cartItem.price,
                    productName = cartItem.productName,
                    quantity = cartItem.quantity,
                    unavailableQuantity = cartItem.unavailableQuantity?:0,
                    unit = cartItem.unit,
                    updationTimestamp = cartItem.updationTimestamp.toString()
                )
            )
        }
        return transformedData
    }

}