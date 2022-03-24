package com.grofers.customerapp.models.address;

import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.grofers.customerapp.models.locationInfo.ApiLocationInfoResponse;

import java.util.Map;


public class Address implements Parcelable {

    public static final String LABEL_HOME = "home";
    public static final String LABEL_OFFICE = "office";
    public static final String LABEL_OTHER = "other";

    public static final String SOURCE_MAP = "map";
    public static final String SOURCE_GPS = "gps";
    public static final String SOURCE_KEYBOARD = "keyboard";

    public static final int ADDRESS_TYPE_SERVICEABLE = 0;
    public static final int ADDRESS_TYPE_UNSERVICEABLE = 1;
    public static final Creator<Address> CREATOR = new Creator<Address>() {
        @Override
        public Address createFromParcel(Parcel in) {
            return new Address(in);
        }

        @Override
        public Address[] newArray(int size) {
            return new Address[size];
        }
    };
    public String displayString;
    public String placeId;
    public ApiLocationInfoResponse apiLocationInfoResponse = new ApiLocationInfoResponse();

    @SerializedName("location_info")
    public Map<String, Object> location_info; //key used while adding address
    @SerializedName("line1")
    private String addressLineFirst;
    @SerializedName("line2")
    private String addressLineSecond;
    @SerializedName("latitude")
    private double lat;
    @SerializedName("longitude")
    private double lon;
    @SerializedName("title")
    private String title;
    @SerializedName("recipient_number")
    private String number;
    @SerializedName("poi_id")
    private int poiId;
    @SerializedName("poi_name")
    private String poiName;
    @SerializedName("poi_heuristics")
    private String poiHeuristics;

    @Expose
    private String city;

    @Expose
    private String country;

    @Expose
    private String id;

    @Expose
    private String label;

    @Expose
    private String name;

    @Expose
    private String addressResultName;

    @Expose
    private String state;

    @Expose
    private String landmark;

    @SerializedName("address_type")
    private int addressType;

    @Expose(serialize = false, deserialize = false)
    private String locality;

    @Expose(serialize = false, deserialize = false)
    private String locationType;

    @Expose(serialize = false, deserialize = false)
    private String searchQuery;

    @SerializedName("pincode")
    private String pincode;

    @SerializedName("location_source")
    private String locationSource;

    public Address() {
    }

    protected Address(Parcel in) {
        addressLineFirst = in.readString();
        addressLineSecond = in.readString();
        lat = in.readDouble();
        lon = in.readDouble();
        title = in.readString();
        number = in.readString();
        city = in.readString();
        country = in.readString();
        id = in.readString();
        label = in.readString();
        name = in.readString();
        addressResultName = in.readString();
        state = in.readString();
        landmark = in.readString();
        addressType = in.readInt();
        locality = in.readString();
        displayString = in.readString();
        placeId = in.readString();
        pincode = in.readString();
        locationSource = in.readString();
        locationType = in.readString();
        searchQuery = in.readString();
        poiId = in.readInt();
        poiName = in.readString();
        poiHeuristics = in.readString();
        apiLocationInfoResponse = in.readParcelable(ApiLocationInfoResponse.class.getClassLoader());
    }

    public String getPoiName() {
        return poiName;
    }

    public void setPoiName(String poiName) {
        this.poiName = poiName;
    }

    public String getPoiHeuristics() {
        return poiHeuristics;
    }

    public void setPoiHeuristics(String poiHeuristics) {
        this.poiHeuristics = poiHeuristics;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(addressLineFirst);
        dest.writeString(addressLineSecond);
        dest.writeDouble(lat);
        dest.writeDouble(lon);
        dest.writeString(title);
        dest.writeString(number);
        dest.writeString(city);
        dest.writeString(country);
        dest.writeString(id);
        dest.writeString(label);
        dest.writeString(name);
        dest.writeString(addressResultName);
        dest.writeString(state);
        dest.writeString(landmark);
        dest.writeInt(addressType);
        dest.writeString(locality);
        dest.writeString(displayString);
        dest.writeString(placeId);
        dest.writeString(pincode);
        dest.writeString(locationSource);
        dest.writeString(locationType);
        dest.writeString(searchQuery);
        dest.writeInt(poiId);
        dest.writeString(poiName);
        dest.writeString(poiHeuristics);
        dest.writeParcelable(apiLocationInfoResponse, flags);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public String getAddressLineFirst() {
        return addressLineFirst;
    }

    public void setAddressLineFirst(String addressLineFirst) {
        this.addressLineFirst = addressLineFirst;
    }

    public String getAddressLineSecond() {
        return addressLineSecond;
    }

    public void setAddressLineSecond(String addressLineSecond) {
        this.addressLineSecond = addressLineSecond;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public String getLocationType() {
        return this.locationType;
    }

    public void setLocationType(String locationType) {
        this.locationType = locationType;
    }

    public String getSearchQuery() {
        return this.searchQuery;
    }

    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery;
    }

    public double getLon() {
        return lon;
    }

    public void setLon(double lon) {
        this.lon = lon;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddressResultName() {
        return addressResultName;
    }

    public void setAddressResultName(String addressResultName) {
        this.addressResultName = addressResultName;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getLandmark() {
        return landmark;
    }

    public void setLandmark(String landmark) {
        this.landmark = landmark;
    }

    public int getAddressType() {
        return addressType;
    }

    public void setAddressType(int addressType) {
        this.addressType = addressType;
    }

    public String getLocality() {
        if (!TextUtils.isEmpty(locality))
            return locality;
        else return landmark;
    }

    public void setLocality(String locality) {
        this.locality = locality;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getLocationSource() {
        return locationSource;
    }

    public void setLocationSource(String locationSource) {
        this.locationSource = locationSource;
    }

    public String getDisplayString() {
        return displayString;
    }

    public void setDisplayString(String displayString) {
        this.displayString = displayString;
    }

    public int getPoiId() {
        return poiId;
    }

    public void setPoiId(int poiId) {
        this.poiId = poiId;
    }

    public String getPlaceId() {
        return placeId;
    }

    public void setPlaceId(String placeId) {
        this.placeId = placeId;
    }

    public ApiLocationInfoResponse getApiLocationInfoResponse() {
        return apiLocationInfoResponse;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Address)) return false;

        Address address = (Address) o;

        if (Double.compare(address.lat, lat) != 0) return false;
        if (Double.compare(address.lon, lon) != 0) return false;
        if (addressType != address.addressType) return false;
        if (addressLineFirst != null ? !addressLineFirst.equals(address.addressLineFirst) : address.addressLineFirst != null)
            return false;
        if (number != null ? !number.equals(address.number) : address.number != null)
            return false;
        if (addressLineSecond != null ? !addressLineSecond.equals(address.addressLineSecond) : address.addressLineSecond != null)
            return false;
        if (title != null ? !title.equals(address.title) : address.title != null) return false;
        if (city != null ? !city.equals(address.city) : address.city != null) return false;
        if (country != null ? !country.equals(address.country) : address.country != null)
            return false;
        if (id != null ? !id.equals(address.id) : address.id != null) return false;
        if (label != null ? !label.equals(address.label) : address.label != null) return false;
        if (name != null ? !name.equals(address.name) : address.name != null) return false;
        if (addressResultName != null ? !addressResultName.equals(address.addressResultName) : address.addressResultName != null)
            return false;
        if (state != null ? !state.equals(address.state) : address.state != null) return false;
        if (landmark != null ? !landmark.equals(address.landmark) : address.landmark != null)
            return false;
        if (locality != null ? !locality.equals(address.locality) : address.locality != null)
            return false;
        if (pincode != null ? !pincode.equals(address.pincode) : address.pincode != null)
            return false;
        if (locationSource != null ? !locationSource.equals(address.locationSource) : address.locationSource != null)
            return false;
        return displayString != null ? displayString.equals(address.displayString) : address.displayString == null;
    }

    @Override
    public int hashCode() {
        int result;
        long temp;
        result = addressLineFirst != null ? addressLineFirst.hashCode() : 0;
        result = 31 * result + (addressLineSecond != null ? addressLineSecond.hashCode() : 0);
        temp = Double.doubleToLongBits(lat);
        result = 31 * result + (int) (temp ^ (temp >>> 32));
        temp = Double.doubleToLongBits(lon);
        result = 31 * result + (int) (temp ^ (temp >>> 32));
        result = 31 * result + (title != null ? title.hashCode() : 0);
        result = 31 * result + (number != null ? number.hashCode() : 0);
        result = 31 * result + (city != null ? city.hashCode() : 0);
        result = 31 * result + (country != null ? country.hashCode() : 0);
        result = 31 * result + (id != null ? id.hashCode() : 0);
        result = 31 * result + (label != null ? label.hashCode() : 0);
        result = 31 * result + (name != null ? name.hashCode() : 0);
        result = 31 * result + (addressResultName != null ? addressResultName.hashCode() : 0);
        result = 31 * result + (state != null ? state.hashCode() : 0);
        result = 31 * result + (landmark != null ? landmark.hashCode() : 0);
        result = 31 * result + addressType;
        result = 31 * result + (locality != null ? locality.hashCode() : 0);
        result = 31 * result + (pincode != null ? pincode.hashCode() : 0);
        result = 31 * result + (locationSource != null ? locationSource.hashCode() : 0);
        result = 31 * result + (displayString != null ? displayString.hashCode() : 0);
        return result;
    }
}