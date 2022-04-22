package com.grofers.customerapp.ui.aerobar

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable
import java.util.ArrayList

/**
 * Created by ekansh on 28/03/17.
 */
class AerobarApiResponse : Serializable {
    @Expose
    @SerializedName("data")
    val aeroBarList: ArrayList<AeroBarApiData?>? = null
}