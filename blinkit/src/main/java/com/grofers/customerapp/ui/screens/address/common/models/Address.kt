package com.grofers.customerapp.ui.screens.address.common.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.ui.screens.address.common.ViewHolderType
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import java.io.Serializable

@Entity(tableName = "recent_location_searches_table")
data class Address(
    @PrimaryKey(autoGenerate = true) var primaryId: Int? = null,

    @Expose @SerializedName("location_source")
    var locationSource: String? = null,
    @Expose @SerializedName("city")
    var city: String? = null,
    @Expose @SerializedName("name")
    var name: String? = null,
    @Expose @SerializedName("country")
    var country: String? = null,
    @Expose @SerializedName("pincode")
    var pincode: String? = null,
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
    var id: Int = -1,
    @Expose @SerializedName("address_type")
    var addressType: Int? = 0,
    @Expose @SerializedName("merchant_id")
    var merchantId: Long? = -1,

    @Expose @SerializedName("displayLine1") @ColumnInfo(name = "addressLineFirst")
    var displayLineFirst: String? = null,

    @Expose @SerializedName("displayLine2") @ColumnInfo(name = "addressLineSecond")
    var displayLineSecond: String? = null,

    var addressTag: String? = null,
    var showBottomSeparator: Boolean? = true,
) : Serializable, RecyclerViewDataInterface {
    override fun getType(): Int = addressType ?: ViewHolderType.SAVED_LOCATION_ITEM

    companion object {
        const val LABEL_HOME = "Home"
        const val LABEL_OFFICE = "Office"
        const val LABEL_HOTEL = "Hotel"
        const val LABEL_OTHER = "Other"
    }

    @Ignore
    @Expose
    @SerializedName("location_info")
    var location_info: Map<String, Any>? = null //key used while adding address

    @Ignore
    var apiLocationInfoResponse: ApiLocationInfoResponse? = ApiLocationInfoResponse()

    @Ignore @Expose @SerializedName("locality")
    var locality: String? = null

    @Ignore @Expose @SerializedName("line2")
    var addressLineSecond: String? = null

    @Ignore @Expose @SerializedName("line1")
    var addressLineFirst: String? = null
}