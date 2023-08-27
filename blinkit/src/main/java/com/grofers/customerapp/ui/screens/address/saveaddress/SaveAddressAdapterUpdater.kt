package com.grofers.customerapp.ui.screens.address.saveaddress

import android.text.TextUtils
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.UpdateFormFieldSnippetType2
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.UpdateLocationTagActionData
import com.blinkit.blinkitCommonsKit.models.ContactData
import com.blinkit.blinkitCommonsKit.models.FormField
import com.blinkit.blinkitCommonsKit.models.LocationTag
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTagField.AddressTag
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTagField.AddressTagField
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTextField.AddressField
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTextField.AddressTextFieldView
import com.blinkit.blinkitCommonsKit.ui.snippets.typeheader.ImageTextSnippetDataTypeHeader
import com.grofers.customerapp.R
import com.grofers.customerapp.utils.AddressUtils
import com.zomato.commons.helpers.nonNull
import com.zomato.ui.atomiclib.data.config.LayoutConfigData
import com.zomato.ui.atomiclib.data.radiobutton.RadioButtonLayoutData
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter
import com.zomato.ui.lib.data.formfieldtype2.FormFieldDataType2
import com.zomato.ui.lib.data.interfaces.AdapterListUpdateProcessor

class SaveAddressAdapterUpdater(private val updatedData: Any?): AdapterListUpdateProcessor {

	override fun updateAdapter(adapter: UniversalAdapter) {
		adapter.getItems().forEachIndexed { index, universalRvData ->
			when (universalRvData) {
				is AddressTagField -> {
					(updatedData as? Pair<LocationTag, Boolean>)?.let {
						var selectedTag: AddressTag? = null
						it.first.tags?.forEach { tag ->
							if (tag.otherTextField != null) {
								universalRvData.tagText = tag.otherTextField?.value?.text ?: ""
							}
							if (tag.isSelected == true) {
								selectedTag = AddressTag(
									tag.tagText?.text.nonNull(),
									tag.tagText?.text.nonNull(),
									tag.otherTextField != null,
									tag.tagText?.text.nonNull(),
									tag.image
								)
								universalRvData.shouldShake = false
							}
						}
						universalRvData.shouldScrollToFirst = updatedData.second
						universalRvData.selectedAddressTag = selectedTag
						adapter.notifyItemChanged(index)
					}
					(updatedData as? Boolean)?.let {
						if (it && !universalRvData.isOptional && universalRvData.selectedAddressTag == null) {
							universalRvData.shouldShake = true
							adapter.notifyItemChanged(index)
						}
					}
					// update location tag, to show tags and update title
					(updatedData as? UpdateLocationTagActionData)?.let {
						universalRvData.isOptional = it.isOptional ?: false
						universalRvData.showTags = it.shouldShow
						it.title?.let { title -> universalRvData.title = title }
						universalRvData.tagText = it.otherText?.text ?: ""
						adapter.notifyItemChanged(index)
					}
				}
				is AddressField -> {
					(updatedData as? Boolean)?.let {
						if (it && !isFieldValid(universalRvData)) {
							universalRvData.shouldShake = true
							adapter.notifyItemChanged(index)
						}
					}
					(updatedData as? ContactData)?.let {
						when (universalRvData.identifier.lowercase()) {
							AddressTextFieldView.INPUT_FIELD_PHONE_ID -> {
								universalRvData.text = it.phoneNumber.nonNull()
								universalRvData.shouldShake = false
								adapter.notifyItemChanged(index)
							}
							AddressTextFieldView.INPUT_FIELD_NAME -> {
								if (universalRvData.text.isBlank()) {
									universalRvData.text = it.name.nonNull()
									universalRvData.shouldShake = false
									adapter.notifyItemChanged(index)
								}
							}
						}
					}
					// updating template fields
					(updatedData as? FormField)?.let {
						if (universalRvData.identifier == it.id) {
							universalRvData.optional = it.textfield?.isOptional ?: false
							universalRvData.isHidden = it.textfield?.isHidden ?: false
							it.textfield?.placeholder?.text?.also { hint ->
								universalRvData.hint = hint
							}
							adapter.notifyItemChanged(index)
						}
					}
				}
				is ImageTextSnippetDataTypeHeader -> {
					(updatedData as? FormField)?.let {
						if (it.id == universalRvData.identificationData?.id) {
							val isLabelEmpty = (it.label?.text.isNullOrEmpty())
							universalRvData.titleData.apply {
								this?.text = it.label?.text
							}
							universalRvData.layoutConfigData = LayoutConfigData(
								paddingTop = if (!isLabelEmpty) R.dimen.sushi_spacing_extra else R.dimen.sushi_spacing_femto,
								paddingBottom = if (!isLabelEmpty) R.dimen.sushi_spacing_mini else R.dimen.sushi_spacing_femto,
								paddingStart = if (!isLabelEmpty) R.dimen.sushi_spacing_base else R.dimen.sushi_spacing_femto,
								paddingEnd = if (!isLabelEmpty) R.dimen.sushi_spacing_base else R.dimen.sushi_spacing_femto
							)
							adapter.notifyItemChanged(index)
						}
					}
				}
				is FormFieldDataType2 -> {
					(updatedData as? UpdateFormFieldSnippetType2)?.let {
						if (it.id == universalRvData.id) {
							universalRvData.inputFields?.forEach { formField ->
								(formField.formFieldData as? RadioButtonLayoutData)?.let { radioButtonLayoutData ->
									it.radioButtonState?.forEach { radioButtonState ->
										radioButtonLayoutData.items?.forEach { radioButtonData ->
											if (radioButtonState.checkBoxId == radioButtonData.id) {
												radioButtonData.isDefaultSelected = radioButtonState.isSelected
											}
										}
									}
								}
							}
						}
					}
				}
			}
		}
	}

	private fun isFieldValid(universalRvData: AddressField): Boolean {
		when (universalRvData.identifier.lowercase()) {
			AddressTextFieldView.INPUT_FIELD_PHONE_ID -> {
				return when (universalRvData.optional) {
					true -> AddressUtils.getOptionalPhoneFieldValidity(universalRvData.text)
					false -> AddressUtils.getMandatoryPhoneFieldValidity(universalRvData.text)
				}
			}
			else -> {
				universalRvData.takeIf { !it.optional }?.let {
					return !TextUtils.isEmpty(universalRvData.text)
				} ?: return true
			}
		}
	}
}
