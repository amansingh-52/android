package com.grofers.customerapp.ui.screens.support.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class ZomatoChatPayloadResponse(@SerializedName("token") @Expose val token: String)