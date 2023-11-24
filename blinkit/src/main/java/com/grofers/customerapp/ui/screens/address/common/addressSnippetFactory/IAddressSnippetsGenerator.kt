package com.grofers.customerapp.ui.screens.address.common.addressSnippetFactory

import com.blinkit.commonWidgetizedUiKit.models.snippet.CwBaseSnippetModel

interface IAddressSnippetsGenerator {

	fun fetchSnippets(): List<CwBaseSnippetModel>?
}
