package com.grofers.customerapp.ui.component.bottomnavigationbar

import java.io.Serializable

data class TabHighlightData(
    var showHighlight: Boolean,
    val highlightNetworkData: TabHighlightNetworkData
) : Serializable
