package com.grofers.customerapp.common

import android.os.Parcel
import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class User(
	@Expose @SerializedName("id") val id: Long? = null,
	@Expose @SerializedName("name") val name: String? = null,
	@Expose @SerializedName("phone") val phone: String? = null,
	@Expose @SerializedName("country_code") var countryCode: String? = null,
	@Expose @SerializedName("is_international") var isInternational: Boolean? = null,
	@Expose @SerializedName("wallet_id") var walletId: Long? = 0
): Parcelable {

	constructor(parcel: Parcel): this(
		parcel.readValue(Long::class.java.classLoader) as? Long, parcel.readString(), parcel.readString()
	)

	override fun writeToParcel(parcel: Parcel, flags: Int) {
		parcel.writeValue(id)
		parcel.writeString(name)
		parcel.writeString(phone)
	}

	override fun describeContents(): Int {
		return 0
	}

	companion object CREATOR: Parcelable.Creator<User> {

		override fun createFromParcel(parcel: Parcel): User {
			return User(parcel)
		}

		override fun newArray(size: Int): Array<User?> {
			return arrayOfNulls(size)
		}
	}
}
