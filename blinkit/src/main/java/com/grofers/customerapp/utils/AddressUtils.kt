package com.grofers.customerapp.utils

import com.grofers.customerapp.ui.screens.userAddresses.models.Address
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.lib.R

/**
 * Created by Himanshu Yadav
 */
object AddressUtils {

    fun getDisplayString(address: Address): String {
        var displayString = ""

        address.addressLineFirst?.let {
            displayString = "$displayString$it "
        }

        address.addressLineSecond?.let {
            displayString = "$displayString$it "
        }

        address.landmark?.let {
            displayString = "$displayString$it"
        }

        return displayString
    }

    fun getAddressLabelIcon(address: Address): String {
        return when (address.label) {
            Address.LABEL_HOME -> ResourceUtils.getString(R.string.icon_font_home_line)
            Address.LABEL_OFFICE -> ResourceUtils.getString(R.string.icon_font_office_bag)
            else -> ResourceUtils.getString(R.string.icon_font_location)
        }
    }
}