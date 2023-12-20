package com.grofers.customerapp.ui.screens.address.common.addressSnippetFactory.factories

import com.blinkit.blinkitCommonsKit.models.address.SearchAddressScreenSource
import com.blinkit.blinkitCommonsKit.tracking.Constants
import com.blinkit.blinkitCommonsKit.ui.snippets.buttonWithLoaderSnippet.ButtonWithLoaderSnippetData
import com.blinkit.blinkitCommonsKit.utils.QdActionItemsConstant
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.commonWidgetizedUiKit.models.snippet.CwBaseSnippetModel
import com.blinkit.commonWidgetizedUiKit.models.snippet.layoutconfig.CwLayoutDetails
import com.grofers.blinkitanalytics.base.BaseTrackingData
import com.grofers.customerapp.R
import com.grofers.customerapp.R.string
import com.grofers.customerapp.common.EventConstants.Name.FAR_AWAY_LOCATION_CLICKED
import com.grofers.customerapp.common.EventConstants.Name.NEAR_BY_LOCATION_CLICKED
import com.grofers.customerapp.ui.screens.address.common.addressSnippetFactory.IAddressSnippetsGenerator
import com.grofers.customerapp.utils.AddressUtils.getFarAwaySelectAddressAction
import com.grofers.quickdelivery.base.action.blinkitaction.OpenMapActionData
import com.grofers.quickdelivery.ui.snippets.SnippetCurator.SupportedSnippetTypes
import com.grofers.quickdelivery.ui.snippets.data.BV3ImageTextSnippetDataType19
import com.zomato.chatsdk.utils.helpers.ResourceUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.ButtonSize
import com.zomato.ui.atomiclib.annotations.ButtonType
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData

class FarAwayAddressPromptGenerator(
	private val screenSource: SearchAddressScreenSource?
): IAddressSnippetsGenerator {

	override fun fetchSnippets(): List<CwBaseSnippetModel> {
		val snippets: MutableList<CwBaseSnippetModel> = mutableListOf()
		snippets.add(getImageTextSnippet())
		snippets.add(getFarAwayButtonSnippet())
		snippets.add(getNearByButtonSnippet())

		return snippets
	}

	private fun getNearByButtonSnippet(): CwBaseSnippetModel {
		return CwBaseSnippetModel(
			data = ButtonWithLoaderSnippetData(button = ButtonData().apply {
				size = ButtonSize.LARGE
				text = ResourceUtils.getString(string.near_my_current_location)
				topRadius = 12f
				bottomRadius = 12f
				clickAction = ActionItemData(
					actionType = QdActionItemsConstant.OPEN_MAP,
					actionData = OpenMapActionData(screenSource = screenSource)
				)
				type = ButtonType.OUTLINE
				borderColor = ColorData(type = ColorName.GREEN, tint = VariationType.VARIATION_700)
				color = ColorData(type = ColorName.GREEN, tint = VariationType.VARIATION_700)
				bgColor = ColorData(type = ColorName.WHITE, tint = VariationType.VARIATION_700)

			}).apply {
				secondaryClickAction =  ActionItemData(actionType = QdActionItemsConstant.DISMISS_BOTTOM_SHEET)
			}, type = SupportedSnippetTypes.ButtonWithLoaderSnippet, layoutDetails = CwLayoutDetails(
				spacing = "12,0,12,24"
			),
			tracking = BaseTrackingData(
				clickMap = hashMapOf(
					Constants.EVENT_NAME to NEAR_BY_LOCATION_CLICKED
				)
			)
		)
	}

	private fun getFarAwayButtonSnippet(): CwBaseSnippetModel {
		return CwBaseSnippetModel(
			data = ButtonWithLoaderSnippetData(button = ButtonData().apply {
				size = ButtonSize.LARGE
				type = ButtonType.SOLID
				text = ResourceUtils.getString(R.string.far_away_from_my_current_location)
				topRadius = 12f
				bottomRadius = 12f
				clickAction = getFarAwaySelectAddressAction(screenSource)
				color = ColorData(type = ColorName.WHITE, tint = VariationType.VARIATION_700)
				bgColor = ColorData(type = ColorName.GREEN, tint = VariationType.VARIATION_700)

			}).apply {
				secondaryClickAction =  ActionItemData(actionType = QdActionItemsConstant.DISMISS_BOTTOM_SHEET)
			}, type = SupportedSnippetTypes.ButtonWithLoaderSnippet, layoutDetails = CwLayoutDetails(
				spacing = "12,12,12,12"
			),
			tracking = BaseTrackingData(
				clickMap = hashMapOf(
					Constants.EVENT_NAME to FAR_AWAY_LOCATION_CLICKED
				)
			)
		)
	}

	private fun getImageTextSnippet(): CwBaseSnippetModel {
		return CwBaseSnippetModel(
			data = BV3ImageTextSnippetDataType19(
				imageData = ImageData(
					url = AddressAndLocationHelper.ADDRESS_LOCATION_CONFIRM_BG_IMAGE_URL, aspectRatio = 2.1f
				), titleData = TextData(
					text = ResourceUtils.getString(string.where_do_you_want_us_to_deliver_this_order),
					color = ColorData(type = ColorName.BLACK, tint = VariationType.VARIATION_900),
					font = TextSizeData(
						weight = FontName.EXTRA_BOLD, size = VariationType.VARIATION_700
					)
				), subtitleData = TextData(
					text = ResourceUtils.getString(string.this_will_help_us_find_the_nearest_store_for_you),
					color = ColorData(type = ColorName.GREY, tint = VariationType.VARIATION_500),
					font = TextSizeData(
						weight = FontName.SEMI_BOLD, size = VariationType.VARIATION_300
					)
				), secondaryClickActions = null
			), type = SupportedSnippetTypes.V2ImageTextSnippetRendererType19, layoutDetails = CwLayoutDetails(
				spacing = "12,0,12,12"
			)
		)
	}
}
