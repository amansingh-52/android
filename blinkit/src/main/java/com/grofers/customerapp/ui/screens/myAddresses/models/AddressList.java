package com.grofers.customerapp.ui.screens.myAddresses.models;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;


/**
 * Created by satyamkrishna on 06/12/14.
 */

public class AddressList implements Parcelable
{
    @SuppressWarnings("unused")
    public static final Parcelable.Creator<AddressList> CREATOR = new Parcelable.Creator<AddressList>()
    {
        @Override
        public AddressList createFromParcel(Parcel in)
        {
            return new AddressList(in);
        }

        @Override
        public AddressList[] newArray(int size)
        {
            return new AddressList[size];
        }
    };
    private ArrayList<Address> addresses;
    private String message;

    public AddressList() {
    }

    protected AddressList(Parcel in)
    {
        if (in.readByte() == 0x01)
        {
            addresses = new ArrayList<>();
            in.readTypedList(addresses, Address.CREATOR);
        }
        else
        {
            addresses = null;
        }
        message = in.readString();
    }

    @Override
    public int describeContents()
    {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags)
    {
        if (addresses == null)
        {
            dest.writeByte((byte) (0x00));
        }
        else
        {
            dest.writeByte((byte) (0x01));
            dest.writeTypedList(addresses);
        }
        dest.writeString(message);
    }

    public ArrayList<Address> getAddresses() {
        return addresses;
    }

    public void setAddresses(ArrayList<Address> addresses) {
        this.addresses = addresses;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AddressList)) return false;

        AddressList that = (AddressList) o;

        if (addresses != null ? !addresses.equals(that.addresses) : that.addresses != null)
            return false;
        return message != null ? message.equals(that.message) : that.message == null;
    }

    @Override
    public int hashCode() {
        int result = addresses != null ? addresses.hashCode() : 0;
        result = 31 * result + (message != null ? message.hashCode() : 0);
        return result;
    }
}