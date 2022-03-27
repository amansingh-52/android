package com.grofers.customerapp.ui.screens.locationPicker;

import com.grofers.customerapp.ui.screens.myAddresses.models.AddressList;

import retrofit2.Call;
import retrofit2.http.GET;


public interface LocalityApi {

//    @GET("place/autocomplete/json?radius=100000&language=en&components=country:in")
//    Call<ResponseBody> loadPlacesAutoComplete(@Query(Api.GoogleApi.INPUT) String input, @Query(Api.GoogleApi.KEY) String key, @Query(Api.GoogleApi.LOCATION) String location, @Query(Api.GoogleApi.SESSION_TOKEN) String sessionToken);

//    @GET("v1/location_info")
//    Call<ApiLocationInfoResponse> getLocationInfo(@Query(Api.GrofersApi.QUERY_PARAM_PLACE_ID) String placeID, @Query(Api.GrofersApi.QUERY_PARAM_LATITUDE) String lat, @Query(Api.GrofersApi.QUERY_PARAM_LONGITUDE) String lon);

//    @GET("v2/services/apikey")
//    Call<PlacesApiKeyResult> getNewApiKey();

    @GET("v3/address")
    Call<AddressList> getUserAddresses();
}
