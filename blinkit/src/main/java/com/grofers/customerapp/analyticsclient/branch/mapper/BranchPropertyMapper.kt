package com.grofers.customerapp.analyticsclient.branch.mapper

import com.grofers.blinkitanalytics.base.mapper.PropertyMapper
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.customerapp.analyticsclient.branch.mapper.model.BranchDelimiters
import com.grofers.customerapp.analyticsclient.branch.mapper.model.BranchPropertyKeyType
import com.grofers.customerapp.analyticsclient.branch.mapper.model.BranchPropertyValueType
import io.branch.referral.Defines

class BranchPropertyMapper : PropertyMapper<BranchPropertyKeyType, BranchPropertyValueType> {

    var propertyMapperConfig: HashMap<String, String> = HashMap()

    init {
        // these mapping should be at each event level, currently keeping it for all events if anyone found will be filled..
        // please move to event level mapping in future if use case demands for
        //direct
        propertyMapperConfig[Defines.Jsonkey.Revenue.key] = BranchDelimiters.KEY_START + BranchDelimiters.KEY_IDENTIFIER + EventConstants.Key.PRICE + BranchDelimiters.KEY_OR + BranchDelimiters.KEY_IDENTIFIER + EventConstants.Key.TOTAL_PRICE + BranchDelimiters.KEY_END
        propertyMapperConfig[Defines.Jsonkey.PriceCurrency.key] = BranchDelimiters.KEY_START + BranchDelimiters.KEY_IDENTIFIER + EventConstants.Key.CURRENCY + BranchDelimiters.KEY_END
        propertyMapperConfig[Defines.Jsonkey.TransactionID.key] = BranchDelimiters.KEY_START + BranchDelimiters.KEY_IDENTIFIER + EventConstants.Key.ORDER_ID + BranchDelimiters.KEY_END

        // content items
        propertyMapperConfig[Defines.Jsonkey.ContentItems.key + Defines.Jsonkey.CanonicalIdentifier.key] = BranchDelimiters.KEY_START + BranchDelimiters.KEY_IDENTIFIER + EventConstants.Key.PRODUCT_ID + BranchDelimiters.KEY_END
        propertyMapperConfig[Defines.Jsonkey.ContentItems.key + Defines.Jsonkey.ProductName.key] = BranchDelimiters.KEY_START + BranchDelimiters.KEY_IDENTIFIER + EventConstants.Key.NAME + BranchDelimiters.KEY_END
        propertyMapperConfig[Defines.Jsonkey.ContentItems.key + Defines.Jsonkey.Price.key] = BranchDelimiters.KEY_START + BranchDelimiters.KEY_IDENTIFIER + EventConstants.Key.PRICE + BranchDelimiters.KEY_END
        propertyMapperConfig[Defines.Jsonkey.ContentItems.key + Defines.Jsonkey.Quantity.key] = BranchDelimiters.KEY_START + BranchDelimiters.KEY_IDENTIFIER + EventConstants.Key.QUANTITY + BranchDelimiters.KEY_END
        propertyMapperConfig[Defines.Jsonkey.ContentItems.key + Defines.Jsonkey.SKU.key] = BranchDelimiters.KEY_START + BranchDelimiters.KEY_IDENTIFIER + EventConstants.Key.Global.CITY_NAME + BranchDelimiters.KEY_END + BranchDelimiters.KEY_SEPARATOR +
                                                                                        BranchDelimiters.KEY_START + BranchDelimiters.KEY_IDENTIFIER + EventConstants.Key.PRODUCT_ID + BranchDelimiters.KEY_END

        // content items array
        propertyMapperConfig[Defines.Jsonkey.ContentItems.key + BranchDelimiters.KEY_ARRAY] = BranchDelimiters.KEY_START + BranchDelimiters.KEY_IDENTIFIER + EventConstants.Key.PRODUCTS + BranchDelimiters.KEY_END

        // custom data
        propertyMapperConfig[Defines.Jsonkey.CustomData.key + EventConstants.Key.EVENT_SOURCE_IDENTIFIER] = BranchDelimiters.KEY_START + BranchDelimiters.KEY_IDENTIFIER + EventConstants.Key.EVENT_SOURCE_IDENTIFIER + BranchDelimiters.KEY_END
        propertyMapperConfig[Defines.Jsonkey.CustomData.key + EventConstants.Key.PAGE_NAME] = BranchDelimiters.KEY_START + BranchDelimiters.KEY_IDENTIFIER + EventConstants.Key.PAGE_NAME + BranchDelimiters.KEY_END
        propertyMapperConfig[Defines.Jsonkey.CustomData.key + EventConstants.Key.PAGE_TITLE] = BranchDelimiters.KEY_START + BranchDelimiters.KEY_IDENTIFIER + EventConstants.Key.PAGE_TITLE + BranchDelimiters.KEY_END
        propertyMapperConfig[Defines.Jsonkey.CustomData.key + EventConstants.Key.WIDGET_TITLE] = BranchDelimiters.KEY_START + BranchDelimiters.KEY_IDENTIFIER + EventConstants.Key.WIDGET_TITLE + BranchDelimiters.KEY_END
    }

    override fun getPropertyKeyType(propertyKey: String): BranchPropertyKeyType {
        if (propertyKey.contains(BranchDelimiters.KEY_ARRAY)) {
            return BranchPropertyKeyType.CONTENT_ITEMS_ARRAY
        } else if (propertyKey.contains(Defines.Jsonkey.ContentItems.key)) {
            return BranchPropertyKeyType.CONTENT_ITEM
        } else if (propertyKey.contains(Defines.Jsonkey.CustomData.key)) {
            return BranchPropertyKeyType.CUSTOM_DATA
        }
        return BranchPropertyKeyType.DIRECT
    }

    override fun getPropertyValueType(propertyKey: String): BranchPropertyValueType {
        val propertyValueConfig = propertyMapperConfig[propertyKey]
        propertyValueConfig?.let {
            if (it.trim().isEmpty()) {
                return@getPropertyValueType BranchPropertyValueType.NONE
            }
            // if there is only one value to be filled
            if (it.count { predicate -> BranchDelimiters.KEY_START == predicate.toString() } == 1) {
                return@getPropertyValueType BranchPropertyValueType.SINGLE
            }
            // if multiple values to be filled
            return@getPropertyValueType BranchPropertyValueType.COMPOSITE
        } ?: run { return@getPropertyValueType BranchPropertyValueType.NONE }
    }
}


