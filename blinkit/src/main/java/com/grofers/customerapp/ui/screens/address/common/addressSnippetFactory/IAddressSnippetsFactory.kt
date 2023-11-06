package com.grofers.customerapp.ui.screens.address.common.addressSnippetFactory

import com.blinkit.commonWidgetizedUiKit.models.snippet.CwBaseSnippetModel

interface IAddressSnippetsFactory {

	fun fetchSnippets(): List<CwBaseSnippetModel>?
}
