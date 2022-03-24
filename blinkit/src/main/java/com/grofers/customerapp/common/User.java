package com.grofers.customerapp.common;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

public class User implements Parcelable {

    private String email;
    private long id;
    private String image;
    private String name;
    private String phone;
    private boolean verified;

    @SerializedName("wallet_id")
    private long walletId;

    @SerializedName("is_baba")
    private boolean isBaba;

    public User() {
    }

    public String getEmail() {
        if(this.email == null)
            return "";
        return this.email;
    }

    public String getPhone() {
        return phone;
    }

    public boolean isBaba() {
        return isBaba;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.email);
        dest.writeLong(this.id);
        dest.writeString(this.image);
        dest.writeString(this.name);
        dest.writeString(this.phone);
        dest.writeByte(verified ? (byte) 1 : (byte) 0);
        dest.writeLong(this.walletId);
        dest.writeByte((byte) (isBaba ? 1 : 0));
    }

    public User(User user) {
        this.email = user.email;
        this.name = user.name;
        this.id = user.id;
        this.image = user.image;
        this.phone = user.phone;
        this.verified = user.verified;
        this.walletId = user.walletId;
        this.isBaba = user.isBaba;
    }

    private User(Parcel in) {
        this.email = in.readString();
        this.id = in.readLong();
        this.image = in.readString();
        this.name = in.readString();
        this.phone = in.readString();
        this.verified = in.readByte() != 0;
        this.walletId = in.readLong();
        this.isBaba = in.readByte() != 0;
    }

    public static final Parcelable.Creator<User> CREATOR = new Parcelable.Creator<User>() {
        public User createFromParcel(Parcel source) {
            return new User(source);
        }

        public User[] newArray(int size) {
            return new User[size];
        }
    };

    public void setEmail(String email) {
        this.email = email;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public long getWalletId() {
        return walletId;
    }

    public void setWalletId(long walletId) {
        this.walletId = walletId;
    }

    public void setBaba(boolean baba) {
        isBaba = baba;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;

        User user = (User) o;

        if (id != user.id) return false;
        if (verified != user.verified) return false;
        if (walletId != user.walletId) return false;
        if (isBaba != user.isBaba) return false;
        if (email != null ? !email.equals(user.email) : user.email != null) return false;
        if (image != null ? !image.equals(user.image) : user.image != null) return false;
        if (name != null ? !name.equals(user.name) : user.name != null) return false;
        return phone != null ? phone.equals(user.phone) : user.phone == null;
    }

    @Override
    public int hashCode() {
        int result = email != null ? email.hashCode() : 0;
        result = 31 * result + (int) (id ^ (id >>> 32));
        result = 31 * result + (image != null ? image.hashCode() : 0);
        result = 31 * result + (name != null ? name.hashCode() : 0);
        result = 31 * result + (phone != null ? phone.hashCode() : 0);
        result = 31 * result + (verified ? 1 : 0);
        result = 31 * result + (int) (walletId ^ (walletId >>> 32));
        result = 31 * result + (isBaba ? 1 : 0);
        return result;
    }
}

