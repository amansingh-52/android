package com.grofers.customerapp.ui.aerobar

import com.zomato.ui.atomiclib.data.action.ActionItemData

interface AeroBarCommunicator {
    fun getAerobarDataFromServer(aeroBarApiDataCommunicator: AeroBarHelper.AeroBarApiDataCommunicator?)
    fun handleClickActionEvent(actionItemData: ActionItemData?)
}