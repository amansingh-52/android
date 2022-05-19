package com.grofers.customerapp.common.models.application

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by kushagra on 30/08/16.
 */
data class SecondaryConfigData(
    @Expose @SerializedName("product_sku_limit")
    var productSkuLimit: Map<String, Int>? = null,

    @Expose @SerializedName("oc_auto_select")
    var ocAutoCheck: Boolean? = false,

    @Expose @SerializedName("empty_space_layout")
    var emptySpaceLayout: String? = null,

    @Expose @SerializedName("empty_slp_layout")
    var emptySLPLayout: String? = null,

    @Expose @SerializedName("city_id")
    var cityId: Long = 0,

    @Expose @SerializedName("show_product_recommendation")
    var showProductRecommendation: Boolean? = false,

    @Expose @SerializedName("hide_category_button")
    var hideCategoryButton: Boolean? = false,

    @Expose @SerializedName("show_product_group_sharing")
    var showProductGroupSharing: Boolean? = false,

    @Expose @SerializedName("sbc_card_type")
    var sbcCardType: Int? = 0,

    @Expose @SerializedName("sbc_cart_variation_id")
    var sbcCartVariationId: String? = null,

    @Expose @SerializedName("user_log_properties")
    var userLogProperties: Map<String, String>? = null,

    @Expose @SerializedName("analytics_properties")
    var backendAnalyticsAttributes: HashMap<String, Any?>? = null
) : RawJsonClass() {

}