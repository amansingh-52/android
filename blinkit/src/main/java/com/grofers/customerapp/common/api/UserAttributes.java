package com.grofers.customerapp.common.api;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shwetatrivedi1 on 1/29/16.
 */

public class UserAttributes implements Parcelable {

    @SerializedName("cart_count")
    private int cartCount;

    @SerializedName("is_first_order_delivered")
    private boolean isFirstOrderDelivered;

    @SerializedName("is_device_id_new")
    private boolean isDeviceIdNew;

    @SerializedName("is_undelivered_order_present")
    private boolean isUndeliveredOrderPresent;

    @SerializedName("is_first_order_placed")
    private boolean isFirstOrderPlaced;

    public UserAttributes() {
    }

    protected UserAttributes(Parcel in) {
        cartCount = in.readInt();
        isFirstOrderDelivered = in.readByte() != 0;
        isDeviceIdNew = in.readByte() != 0;
        isUndeliveredOrderPresent = in.readByte() != 0;
        isFirstOrderPlaced = in.readByte() != 0;
    }

    public static final Creator<UserAttributes> CREATOR = new Creator<UserAttributes>() {
        @Override
        public UserAttributes createFromParcel(Parcel in) {
            return new UserAttributes(in);
        }

        @Override
        public UserAttributes[] newArray(int size) {
            return new UserAttributes[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(cartCount);
        dest.writeByte((byte) (isFirstOrderDelivered ? 1 : 0));
        dest.writeByte((byte) (isDeviceIdNew ? 1 : 0));
        dest.writeByte((byte) (isUndeliveredOrderPresent ? 1 : 0));
        dest.writeByte((byte) (isFirstOrderPlaced ? 1 : 0));
    }

    public int getCartCount() {
        return cartCount;
    }

    public void setCartCount(int cartCount) {
        this.cartCount = cartCount;
    }

    public boolean isFirstOrderDelivered() {
        return isFirstOrderDelivered;
    }

    public void setFirstOrderDelivered(boolean firstOrderDelivered) {
        isFirstOrderDelivered = firstOrderDelivered;
    }

    public boolean isDeviceIdNew() {
        return isDeviceIdNew;
    }

    public void setDeviceIdNew(boolean deviceIdNew) {
        isDeviceIdNew = deviceIdNew;
    }

    public boolean isUndeliveredOrderPresent() {
        return isUndeliveredOrderPresent;
    }

    public void setUndeliveredOrderPresent(boolean undeliveredOrderPresent) {
        isUndeliveredOrderPresent = undeliveredOrderPresent;
    }

    public boolean isFirstOrderPlaced() {
        return isFirstOrderPlaced;
    }

    public void setFirstOrderPlaced(boolean firstOrderPlaced) {
        isFirstOrderPlaced = firstOrderPlaced;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserAttributes)) return false;

        UserAttributes that = (UserAttributes) o;

        if (cartCount != that.cartCount) return false;
        if (isFirstOrderDelivered != that.isFirstOrderDelivered) return false;
        if (isDeviceIdNew != that.isDeviceIdNew) return false;
        if (isUndeliveredOrderPresent != that.isUndeliveredOrderPresent) return false;
        return isFirstOrderPlaced == that.isFirstOrderPlaced;
    }

    @Override
    public int hashCode() {
        int result = cartCount;
        result = 31 * result + (isFirstOrderDelivered ? 1 : 0);
        result = 31 * result + (isDeviceIdNew ? 1 : 0);
        result = 31 * result + (isUndeliveredOrderPresent ? 1 : 0);
        result = 31 * result + (isFirstOrderPlaced ? 1 : 0);
        return result;
    }
}
