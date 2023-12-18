package com.grofers.customerapp.ui.screens.profile.utils

import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.deserializer.BlinkitGenericActionData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.LogoutActionData
import com.blinkit.blinkitCommonsKit.utils.LogoutType
import com.blinkit.blinkitCommonsKit.utils.QdActionItemsConstant.LOGOUT

fun getLogoutCurrentDeviceActionData() = BlinkitGenericActionData(
	LOGOUT, LogoutActionData(type = LogoutType.CURRENT_DEVICE)
)

fun getLogoutAllDevicesActionData() = BlinkitGenericActionData(
	LOGOUT, LogoutActionData(type = LogoutType.ALL_DEVICES)
)
