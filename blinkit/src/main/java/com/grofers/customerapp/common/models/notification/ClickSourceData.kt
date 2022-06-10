package com.grofers.customerapp.common.models.notification

import com.blinkit.blinkitCommonsKit.base.ui.widgets.common.models.WidgetMeta
import com.google.gson.annotations.SerializedName

/**
 * Model class to identify on which view the click was performed,
 * Provide any one of the paramets in constructor
 */
data class ClickSourceData(
    @SerializedName("widget_meta") val widgetMeta: WidgetMeta?,
    @SerializedName("unique_identifier_of_view") var uniqueIdentifierOfView: String?
) {

    constructor(uniqueIdentifierOfView: String?) : this(null, uniqueIdentifierOfView)

    constructor(widgetMeta: WidgetMeta?) : this(widgetMeta, null)
}