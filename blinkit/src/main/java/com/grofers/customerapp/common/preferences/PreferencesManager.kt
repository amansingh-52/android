package com.grofers.customerapp.common.preferences

object PreferencesManager : BasePreferencesManager() {

    // Cart Constants
    const val CART_ID = "cart_id"
    const val CART_CREATED_TIME = "cart_created_time"
    const val ADDRESS_ID = "address_id"


    var cartId: String
        get() = get(CART_ID,"")
        set(cartId){
            putString(CART_ID, cartId)
        }
    fun deleteCartId(){
        putString(CART_ID, "")
    }

    var cartCreationTime: Long
        // todo: update default time to 0
        get() = getLong(CART_CREATED_TIME,System.currentTimeMillis())
        set(cartCreationTime){
            if(cartCreationTime.equals(-1)){
                putLong(CART_CREATED_TIME, System.currentTimeMillis())
            }
        }
    fun deleteCreationTime(){
        putLong(CART_CREATED_TIME, -1)
    }

    var addressId: Long
        //    todo: update default address to 0
        get() = getLong(ADDRESS_ID,18080267)
        set(addressId){
            putLong(ADDRESS_ID, addressId)
        }

    fun putStringNow(key: String?, value: String?) {
        getPrefs()?.edit()?.putString(key, value)?.commit()
    }

    fun deleteStringNow(key: String?) {
        getPrefs()?.edit()?.remove(key)?.commit()
    }

    fun putIntNow(key: String?, value: Int) {
        getPrefs()?.edit()?.putInt(key, value)?.commit()
    }

    fun putBooleanNow(key: String?, value: Boolean) {
        getPrefs()?.edit()?.putBoolean(key, value)?.commit()
    }

    fun putLongNow(key: String?, value: Long) {
        getPrefs()?.edit()?.putLong(key, value)?.commit()
    }

    fun putDoubleNow(key: String?, value: Double) {
        getPrefs()?.edit()?.putLong(key, value.toRawBits())?.commit()
    }

}