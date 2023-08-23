package com.grofers.customerapp.ui.screens.address.invalidaddress

import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.models.LayoutConfig
import com.blinkit.blinkitCommonsKit.ui.snippets.type6.CrystalSnippetDataType6
import com.blinkit.blinkitCommonsKit.ui.snippets.typeVerticalTextImageSnippet.VerticalTextImageSnippetData
import com.blinkit.blinkitCommonsKit.ui.spacing.ContainerLayoutConfig
import com.grofers.customerapp.R
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.ButtonSize
import com.zomato.ui.atomiclib.annotations.ButtonType
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.config.LayoutConfigData
import com.zomato.ui.atomiclib.data.image.Border
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData

class InvalidAddressTransformer {

	private val TOP_IMAGE = "https://cdn.grofers.com/assets/ui/invalid_address_top.png"

	fun getTransformedData(address: Address): List<UniversalRvData> {
		return listOf(VerticalTextImageSnippetData(
			topImage = ImageData(
				url = TOP_IMAGE, height = 48, width = 48
			),
			title = TextData(
				text = ResourceUtils.getString(R.string.please_edit_address)
			).apply {
				color = ColorData(ColorName.RED, VariationType.VARIATION_600)
				font = TextSizeData(FontName.BOLD, VariationType.VARIATION_500)
			},
			spanLayoutConfig = null,
			subTitle = TextData(
				text = address.uiData?.cancellationWarningText
			).apply {
				color = ColorData(ColorName.GREY, VariationType.VARIATION_700)
				font = TextSizeData(FontName.REGULAR, VariationType.VARIATION_200)
			},
			subtitleLayoutConfig = LayoutConfigData(marginTop = R.dimen.dimen_4),
		), CrystalSnippetDataType6(leftImage = ImageData(
			url = address.uiData?.leftImage ?: "",
			height = 54,
			width = 54,
		), title = TextData(
			address.label
		).apply {
			color = ColorData(ColorName.BLACK, VariationType.VARIATION_900)
			font = TextSizeData(FontName.SEMI_BOLD, VariationType.VARIATION_400)
		}, titleLayoutConfig = LayoutConfig(marginBottom = 4), subtitle = TextData(
			text = address.displayAddressLine
		).apply {
			color = ColorData(ColorName.GREY, VariationType.VARIATION_600)
			font = TextSizeData(FontName.REGULAR, VariationType.VARIATION_200)
		}, footerButton = ButtonData().apply {
			text = ResourceUtils.getString(R.string.edit_address_title)
			color = ColorData(ColorName.WHITE, VariationType.VARIATION_900)
			bgColor = ColorData(ColorName.GREEN, VariationType.VARIATION_700)
			type = ButtonType.SOLID
			size = ButtonSize.LARGE
		}, bgColor = ColorData(ColorName.WHITE), border = Border(
			width = 0.5f, colors = arrayListOf(ColorData(ColorName.GREY, VariationType.VARIATION_200))
		), corner = 16f, textContainerLayoutConfig = LayoutConfig(
			marginTop = 0, marginBottom = 0, marginRight = 0, marginLeft = 0
		), parentLayoutConfig = LayoutConfig(
			paddingTop = ResourceUtils.getDimensionPixelSize(R.dimen.dimen_16),
			paddingBottom = ResourceUtils.getDimensionPixelSize(R.dimen.dimen_16),
			paddingLeft = ResourceUtils.getDimensionPixelSize(R.dimen.dimen_16),
			paddingRight = ResourceUtils.getDimensionPixelSize(R.dimen.dimen_16)
		)
		)
		)
	}
}
