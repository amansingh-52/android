package com.grofers.customerapp.analyticsclient.branch.mapper

import com.grofers.blinkitanalytics.base.mapper.EventNameMapper
import com.grofers.blinkitanalytics.events.models.EventConstants
import io.branch.referral.util.BRANCH_STANDARD_EVENT

class BranchEventNameMapper : EventNameMapper<BRANCH_STANDARD_EVENT> {

    private var eventNameMappingConfig: HashMap<String, BRANCH_STANDARD_EVENT> = HashMap()

    init {
        eventNameMappingConfig[EventConstants.Name.PRODUCT_ADDED] = BRANCH_STANDARD_EVENT.ADD_TO_CART
        eventNameMappingConfig[EventConstants.Name.PRODUCT_VIEWED] = BRANCH_STANDARD_EVENT.VIEW_ITEM
        eventNameMappingConfig[EventConstants.Name.ORDER_ACKNOWLEDGED] = BRANCH_STANDARD_EVENT.PURCHASE
    }

    override fun getEventName(key: String): BRANCH_STANDARD_EVENT? {
        return eventNameMappingConfig[key]
    }
}