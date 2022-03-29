package com.grofers.customerapp.common.models.application

import com.google.gson.annotations.SerializedName

/**
 * Created by kushagra on 30/08/16.
 */
data class SecondaryData(
    @SerializedName("product_sku_limit")
    var productSkuLimit: Map<String, Int>? = null,

    @SerializedName("oc_auto_select")
    var ocAutoCheck: Boolean? = false,

    @SerializedName("empty_space_layout")
    var emptySpaceLayout: String? = null,

    @SerializedName("empty_slp_layout")
    var emptySLPLayout: String? = null,

    @SerializedName("city_id")
    var cityId: Long = 0,

    @SerializedName("show_product_recommendation")
    var showProductRecommendation: Boolean? = false,

    @SerializedName("hide_category_button")
    var hideCategoryButton: Boolean? = false,

    @SerializedName("show_product_group_sharing")
    var showProductGroupSharing: Boolean? = false,

    @SerializedName("sbc_card_type")
    var sbcCardType: Int? = 0,

    @SerializedName("sbc_cart_variation_id")
    var sbcCartVariationId: String? = null,

    @SerializedName("user_log_properties")
    var userLogProperties: Map<String, String>? = null
) : RawJsonClass() {

}