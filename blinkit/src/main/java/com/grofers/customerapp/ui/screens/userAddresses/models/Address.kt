package com.grofers.customerapp.ui.screens.userAddresses.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.ui.screens.userAddresses.ViewHolderType
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import java.io.Serializable

data class Address(
    @Expose @SerializedName("location_source")
    var locationSource: String? = null,
    @Expose @SerializedName("city")
    var city: String? = null,
    @Expose @SerializedName("name")
    var name: String? = null,
    @Expose @SerializedName("title")
    var title: String? = null,
    @Expose @SerializedName("country")
    var country: String? = null,
    @Expose @SerializedName("line1")
    var addressLineFirst: String? = null,
    @Expose @SerializedName("pincode")
    var pincode: String? = null,
    @Expose @SerializedName("line2")
    var addressLineSecond: String? = null,
    @Expose @SerializedName("state")
    var state: String? = null,
    @Expose @SerializedName("longitude")
    var lon: Double,
    @Expose @SerializedName("latitude")
    var lat: Double,
    @Expose @SerializedName("landmark")
    var landmark: String? = null,
    @Expose @SerializedName("label")
    var label: String? = null,
    @Expose @SerializedName("id")
    var id: Int,
    @Expose @SerializedName("address_type")
    var addressType: Int? = 0,

    var addressTag: String? = null,
) : Serializable, RecyclerViewDataInterface {
    override fun getType(): Int = ViewHolderType.LOCATION_ITEM

    companion object {
        const val LABEL_HOME = "home"
        const val LABEL_OFFICE = "office"
        const val LABEL_OTHER = "other"
    }
}