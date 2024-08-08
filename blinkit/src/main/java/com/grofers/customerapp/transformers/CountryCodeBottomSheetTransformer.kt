package com.grofers.customerapp.transformers

import com.blinkit.blinkitCommonsKit.ui.constants.StatusBarTheme
import com.blinkit.blinkitCommonsKit.ui.snippets.typeheader.BImageTextSnippetHeaderType
import com.blinkit.blinkitCommonsKit.utils.QdActionItemsConstant
import com.blinkit.commonWidgetizedUiKit.models.page.response.CwBasePageResponse
import com.blinkit.commonWidgetizedUiKit.models.page.response.success.CwResponse
import com.blinkit.commonWidgetizedUiKit.models.page.response.success.pagelevel.CwPageLevelComponents
import com.blinkit.commonWidgetizedUiKit.models.page.response.success.pagelevel.toolbar.CwToolbarConfig
import com.blinkit.commonWidgetizedUiKit.models.page.response.success.pagelevel.toolbar.style.CwToolbarStyle
import com.blinkit.commonWidgetizedUiKit.models.page.response.success.pagelevel.toolbar.style.constants.ToolbarType
import com.blinkit.commonWidgetizedUiKit.models.page.response.success.tracking.CwPageTrackingMeta
import com.blinkit.commonWidgetizedUiKit.models.snippet.CwBaseSnippetModel
import com.blinkit.commonWidgetizedUiKit.models.snippet.layoutconfig.CwLayoutDetails
import com.grofers.blinkitanalytics.base.BaseTrackingData
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.events.models.EventConstants.Value.COUNTRY_SELECTION
import com.grofers.customerapp.R.string
import com.grofers.customerapp.common.EventConstants.Name
import com.blinkit.commonWidgetizedUiKit.models.actions.CountryCode
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.ui.snippets.SnippetCurator.SupportedSnippetTypes
import com.grofers.quickdelivery.ui.snippets.data.BSnippetConfigSeparatorData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IdentificationData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.snippets.SnippetConfigSeparatorType

private const val SEPARATOR_SPACING = "12,0,12,0"
private const val HEADER_SPACING = "6,6,6,6"

private const val BG_COLOR_HEX_WHITE = "#FFFFFF"
private const val SEPARATOR_HEX_COLOR = "#E8E8E8"

object CountryCodeBottomSheetTransformer {

	fun transformCwPageResponse(data: List<CountryCode>?): CwBasePageResponse {

		return CwBasePageResponse(
			isSuccess = true,
			response = CwResponse(
				snippets = getSnippetList(data), pageTrackingData = CwPageTrackingMeta(
					eventName = Name.COUNTRY_SELECTION_BOTTOM_SHEET_VISIT
				), pageLevelComponents = CwPageLevelComponents(
					toolbarConfig = CwToolbarConfig(
						title = TextData(
							ResourceUtils.getString(string.select_your_country),
							color = ColorData(ColorName.BLACK, VariationType.VARIATION_900),
							font = TextSizeData(
								weight = FontName.EXTRA_BOLD, size = VariationType.VARIATION_500
							),
						), style = CwToolbarStyle(type = ToolbarType.DEFAULT, theme = StatusBarTheme.DARK)
					)
				)
			),
		)
	}

	private fun getSnippetList(data: List<CountryCode>?): List<CwBaseSnippetModel> {
		data ?: return emptyList()

		val snippetList: MutableList<CwBaseSnippetModel> = mutableListOf()
		for (country in data) {
			val id = IdentificationData(country.displayName, null)

			snippetList.add(getHeaderSnippet(id, country))
			snippetList.add(getSeparatorSnippet(id))
		}

		return snippetList
	}

	private fun getSeparatorSnippet(id: IdentificationData): CwBaseSnippetModel = CwBaseSnippetModel(
		type = SupportedSnippetTypes.SnippetSeparatorVR,
		data = BSnippetConfigSeparatorData(
			type = SnippetConfigSeparatorType.LINE, hexColor = SEPARATOR_HEX_COLOR
		).apply {
			identificationData = id
		},
		layoutDetails = CwLayoutDetails(
			spacing = SEPARATOR_SPACING
		),
	)

	private fun getHeaderSnippet(id: IdentificationData, country: CountryCode): CwBaseSnippetModel = CwBaseSnippetModel(

		type = SupportedSnippetTypes.ImageTextViewRendererTypeHeader, data = BImageTextSnippetHeaderType(
			imageData = ImageData(
				url = country.url.orEmpty(), aspectRatio = 1.47f, height = 22
			),
			clickAction = ActionItemData(
				actionType = QdActionItemsConstant.SELECT_COUNTRY_CODE,
				CountryCode(url = country.url, code = country.code)
			),
			secondaryClickActions = listOf(ActionItemData(actionType = QdActionItemsConstant.DISMISS_BOTTOM_SHEET)),
			titleData = TextData(
				text = country.displayName,
				color = ColorData(ColorName.BLACK, VariationType.VARIATION_900),
				font = TextSizeData(
					weight = FontName.SEMI_BOLD, size = VariationType.VARIATION_300
				),
			),
			padding = HEADER_SPACING,
			bgColor = BG_COLOR_HEX_WHITE
		).apply {
			identificationData = id
		}, layoutDetails = CwLayoutDetails(
			spacing = HEADER_SPACING
		), tracking = BaseTrackingData(
			clickMap = hashMapOf(
				EventConstants.Name.EVENT_NAME to AnalyticsEvent.ImageClicked.event,
				EventConstants.Key.CLICK_SOURCE to country.displayName,
				EventConstants.Key.Login.ID to COUNTRY_SELECTION
			)
		)
	)
}
