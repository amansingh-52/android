/*
 * Copyright 2015 Amandeep Anguralla
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package com.grofers.customerapp.common.models.geocode

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

/**
 * Created by shubhamgupta on {28/03/22}
 */

@Parcelize
data class GeocodeResult(
    var status: String? = null,

    @SerializedName("results")
    var addressResults: ArrayList<AddressResult>? = null,

    @SerializedName("result")
    var addressResult: AddressResult? = null
) : Parcelable