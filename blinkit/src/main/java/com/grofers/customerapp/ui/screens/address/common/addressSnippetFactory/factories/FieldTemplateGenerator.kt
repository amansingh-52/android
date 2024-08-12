package com.grofers.customerapp.ui.screens.address.common.addressSnippetFactory.factories

import android.text.InputType
import android.view.inputmethod.EditorInfo
import com.blinkit.blinkitCommonsKit.models.FieldType
import com.blinkit.blinkitCommonsKit.models.address.DisplayAddressModel
import com.blinkit.blinkitCommonsKit.models.address.FieldTemplate
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTagField.AddressTag
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTagField.AddressTagField
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTextField.AddressField
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTextField.AddressTextFieldView
import com.blinkit.blinkitCommonsKit.ui.snippets.typebuttonandicon.FloatingLabelData
import com.blinkit.blinkitCommonsKit.ui.snippets.typebuttonandicon.TextSnippetDataTypeButtonAndIcon
import com.blinkit.blinkitCommonsKit.ui.snippets.typeheader.ImageTextSnippetDataTypeHeader
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.commonWidgetizedUiKit.models.snippet.CwBaseSnippetModel
import com.grofers.customerapp.R.dimen
import com.grofers.customerapp.ui.screens.address.common.LocationRepo
import com.grofers.customerapp.ui.screens.address.common.addressSnippetFactory.IAddressSnippetsGenerator
import com.zomato.commons.helpers.nonNull
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.GradientColorData
import com.zomato.ui.atomiclib.data.IdentificationData
import com.zomato.ui.atomiclib.data.config.LayoutConfigData
import com.zomato.ui.atomiclib.data.image.Border
import com.zomato.ui.atomiclib.data.inputtext.ZInputTypeData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData

private const val TEXT_FIELD_MARGIN = "8,8,8,8"

class FieldTemplateGenerator(
	private val template: FieldTemplate,
	private val displayAddressModel: DisplayAddressModel?
): IAddressSnippetsGenerator {

	override fun fetchSnippets(): List<CwBaseSnippetModel> {

		val itemsList: MutableList<UniversalRvData> = mutableListOf()

		val lastAddressField = template.fields?.lastOrNull { it.textfield != null }

		template.fields?.forEach { field ->
			when (field.type) {
				FieldType.LOCATION_TAGS.value -> {
					val tagsList = mutableListOf<AddressTag>()
					val addressTagField = AddressTagField(
						list = tagsList,
						tagText = "",
						title = field.locationTag?.title,
						isOptional = field.locationTag?.isOptional ?: false,
						identifier = field.id.nonNull(),
						errorMessage = field.locationTag?.errorText?.text,
						showTags = field.locationTag?.isHidden?.not() ?: true
					).apply {
						shouldShake = false
					}
					var selectedTag: AddressTag? = null
					field.locationTag?.tags?.forEach { tag ->
						val addressTag = AddressTag(
							tag.tagText?.text.nonNull(),
							tag.tagText?.text.nonNull(),
							tag.otherTextField != null,
							tag.tagText?.text.nonNull(),
							tag.image,
						)
						if (tag.otherTextField != null) {
							addressTagField.tagText = tag.otherTextField?.value?.text ?: ""
						}
						if (tag.isSelected == true) {
							selectedTag = addressTag
						}
						tagsList.add(
							addressTag
						)
					}
					addressTagField.selectedAddressTag = selectedTag

					itemsList.add(addressTagField)
				}
				FieldType.TEXTFIELD.value -> {
					val addressField = AddressField(
						field.textfield?.value?.text.nonNull(),
						field.id.nonNull(),
						field.textfield?.errorText?.text.nonNull(),
						field.textfield?.placeholder?.text.nonNull(),
						field.textfield?.isOptional ?: false,
						textHint = field.textfield?.helpText?.text.nonNull(),
						inputType = when (field.textfield?.inputType) {
							ZInputTypeData.INPUT_TYPE_NUMBER -> InputType.TYPE_CLASS_NUMBER
							else -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
						},
						imeAction = if (field == lastAddressField) {
							EditorInfo.IME_ACTION_DONE
						} else {
							EditorInfo.IME_ACTION_NEXT
						},
						maxCharLimit = when (field.id?.equals(
							AddressTextFieldView.INPUT_FIELD_PHONE_ID, true
						) == true) {
							true -> CommonUtils.INDIAN_CODE_LENGTH + CommonUtils.REQUIRED_PHONE_LENGTH + 1 // Adding one for space displayed after text. Example: "+91 XXXXXXXXXX"
							else -> null
						},
						isHidden = field.textfield?.isHidden ?: false,
						margin = if (template.fields?.find { it.type == FieldType.TEXTFIELD.value }?.id == field.id && template.fields?.find { it.type == FieldType.LOCATION_TAGS.value }?.locationTag?.isHidden == true) TEXT_FIELD_MARGIN else null
					).apply {
						shouldShake = false
						shouldFocus = false
					}
					itemsList.add(addressField)
				}
				FieldType.TEXTBOX.value -> {
					itemsList.add(
						TextSnippetDataTypeButtonAndIcon(
							titleData = TextData(
								text = field.textBox?.value?.text ?: displayAddressModel?.addressLine,
								maxLines = field.textBox?.value?.maxLines ?: 3,
								color = ColorData(ColorName.BLACK, VariationType.VARIATION_900),
								font = if (field.id == LocationRepo.KEY_HEURISTICS) TextSizeData(
									FontName.SEMI_BOLD, VariationType.VARIATION_300
								) else TextSizeData(FontName.MEDIUM, VariationType.VARIATION_300)
							), rightButtonData = field.textBox?.rightButton?.apply {
								layoutConfig = LayoutConfigData(
									marginEnd = dimen.sushi_spacing_base,
									paddingStart = dimen.sushi_spacing_macro,
									paddingEnd = dimen.sushi_spacing_macro
								)
							}, snippetBorder = Border(
								width = 2f,
								colors = arrayListOf(
									if (field.id == LocationRepo.KEY_HEURISTICS) ColorData(
										ColorName.GREY, VariationType.VARIATION_100
									) else ColorData(ColorName.GREY, VariationType.VARIATION_400)
								),
								radius = 8f,
							), floatingLabelData = FloatingLabelData(
								text = TextData(
									text = field.textBox?.placeholder?.text,
									color = ColorData(ColorName.GREY, VariationType.VARIATION_900),
									font = TextSizeData(FontName.MEDIUM, VariationType.VARIATION_100)
								), bgGradient = GradientColorData(
									colors = listOf(
										ColorData(ColorName.GREY, VariationType.VARIATION_100),
										ColorData(ColorName.WHITE, VariationType.VARIATION_900)
									)
								)
							), bgColor = if (field.id == LocationRepo.KEY_HEURISTICS) ColorData(
								ColorName.GREY, VariationType.VARIATION_100
							) else null
						)
					)
				}
				FieldType.LABEL.value -> {
					field.label.let {
						val isLabelEmpty = (it?.text.isNullOrEmpty())
						itemsList.add(
							ImageTextSnippetDataTypeHeader(
								titleData = it,
								identificationData = IdentificationData(id = field.id, comparisonHash = null),
								layoutConfigData = LayoutConfigData(
									paddingTop = if (!isLabelEmpty) dimen.sushi_spacing_extra else dimen.sushi_spacing_femto,
									paddingBottom = if (!isLabelEmpty) dimen.sushi_spacing_mini else dimen.sushi_spacing_femto,
									paddingStart = if (!isLabelEmpty) dimen.sushi_spacing_base else dimen.sushi_spacing_femto,
									paddingEnd = if (!isLabelEmpty) dimen.sushi_spacing_base else dimen.sushi_spacing_femto
								)
							)
						)
					}
				}
			}
		}
		return itemsList.map { CwBaseSnippetModel(data = it) }
	}
}
