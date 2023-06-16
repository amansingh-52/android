package com.grofers.customerapp.ui.aerobar.v2.models;

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.grofers.customerapp.ui.aerobar.v2.models.AerobarItem.RightContainer
import java.io.Serializable

class ConfigData(
    @Expose
    @SerializedName("state_config")
    val stateConfig: List<StateConfig>? = null,
    @Expose
    @SerializedName("bg_to_fg_threshold")
    val bgToFgThreshold: Int? = null
) : Serializable

class StateConfig(
    @Expose
    @SerializedName("aerobar_id")
    val aerobarId: String? = null,
    @Expose
    @SerializedName("states")
    val states: List<StateConfigItem>? = null
) : Serializable

class StateConfigItem(
    @Expose
    @SerializedName("state")
    val stateName: String? = null,
    @Expose
    @SerializedName("data")
    val stateData: StateData? = null
) : Serializable

class StateData(
    @Expose
    @SerializedName("right_container")
    val rightContainer: RightContainer? = null
) : Serializable
