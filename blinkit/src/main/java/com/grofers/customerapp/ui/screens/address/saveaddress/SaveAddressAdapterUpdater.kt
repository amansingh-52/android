package com.grofers.customerapp.ui.screens.address.saveaddress

import android.text.TextUtils
import com.blinkit.blinkitCommonsCode.common.address.common.models.LocationTag
import com.blinkit.blinkitCommonsKit.models.ContactData
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTagField.AddressTag
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTagField.AddressTagField
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTextField.AddressField
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTextField.AddressTextFieldView
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.grofers.customerapp.utils.AddressUtils
import com.zomato.commons.helpers.nonNull
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter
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
									AddressAndLocationHelper.getAddressLabelImage(tag.labelId, true)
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
				}
				is AddressField -> {
					(updatedData as? Boolean)?.let {
						if (it && !isFieldValid(universalRvData)) {
							universalRvData.shouldShake = true
							adapter.notifyItemChanged(index)
						}
					}
					(updatedData as? ContactData)?.let {
						when(universalRvData.identifier.lowercase()) {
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
