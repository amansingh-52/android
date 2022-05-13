package com.grofers.customerapp.analyticsclient.branch

import com.grofers.blinkitanalytics.base.EventCreator
import com.grofers.customerapp.analyticsclient.branch.mapper.BranchEventNameMapper
import com.grofers.customerapp.analyticsclient.branch.mapper.BranchPropertyMapper
import com.grofers.customerapp.analyticsclient.branch.mapper.BranchValueExtractor
import com.grofers.customerapp.analyticsclient.branch.mapper.model.BranchDelimiters
import com.grofers.customerapp.analyticsclient.branch.mapper.model.BranchPropertyKeyType
import io.branch.indexing.BranchUniversalObject
import io.branch.referral.Defines
import io.branch.referral.util.BranchEvent
import io.branch.referral.util.ContentMetadata
import io.branch.referral.util.CurrencyType

class BranchEventCreator(private val eventNameMapper: BranchEventNameMapper, private val propertyMapper: BranchPropertyMapper) :
    EventCreator<BranchEvent> {

    override fun newEvent(eventName: String, eventProperties: Map<String, Any?>?, globalProperties: HashMap<String, Any?>?): BranchEvent? {
        val branchValueExtractor = BranchValueExtractor(eventProperties, globalProperties)
        val branchEventName = eventNameMapper.getEventName(eventName) ?: return null
        val branchEvent = BranchEvent(branchEventName)
        val buoList = ArrayList<BranchUniversalObject>()
        val buo = BranchUniversalObject()
        val contentMetadata = ContentMetadata()

        propertyMapper.propertyMapperConfig.forEach {
            val propertyKeyType = propertyMapper.getPropertyKeyType(it.key)
            val propertyValueType = propertyMapper.getPropertyValueType(it.key)
            val propertyValue = branchValueExtractor.getValue(propertyValueType, it.value)
            when (propertyKeyType) {
                BranchPropertyKeyType.DIRECT -> updateBranchEventViaDirectProperty(branchEvent, it.key, propertyValue)
                BranchPropertyKeyType.CONTENT_ITEM -> updateBranchContentItem(buo, contentMetadata, it.key, propertyValue)
                BranchPropertyKeyType.CUSTOM_DATA -> updateBranchEventCustomProperty(branchEvent, it.key, propertyValue)
                BranchPropertyKeyType.CONTENT_ITEMS_ARRAY -> {
                    val contentItemsKeys = propertyMapper.propertyMapperConfig.filterKeys { predicate -> predicate.contains(Defines.Jsonkey.ContentItems.key) && !predicate.contains(
                        BranchDelimiters.KEY_ARRAY) }
                    updateBranchEventContentItemsArray(buoList, branchValueExtractor, contentItemsKeys, propertyValue)
                }
            }
        }
        if (buoList.isEmpty()) {
            buo.contentMetadata = contentMetadata
            buoList.add(buo)
        }
        return branchEvent.addContentItems(buoList)
    }

    private fun updateBranchEventContentItemsArray(buoList: ArrayList<BranchUniversalObject>, branchValueExtractor: BranchValueExtractor, contentItemsKeys: Map<String, String>, propertyValuesArray: Any?) {
        propertyValuesArray ?: return
        if (propertyValuesArray is List<*>) {
            propertyValuesArray.forEach { propertyValueMap ->
                if (propertyValueMap is Map<*, *>) {
                    branchValueExtractor.extraProperties = propertyValueMap as? Map<String, Any?>
                    val buo = BranchUniversalObject()
                    val contentMetadata = ContentMetadata()

                    contentItemsKeys.forEach {
                        val propertyKeyType = propertyMapper.getPropertyKeyType(it.key)
                        val propertyValueType = propertyMapper.getPropertyValueType(it.key)
                        val propertyValue = branchValueExtractor.getValue(propertyValueType, it.value)
                        when (propertyKeyType) {
                            BranchPropertyKeyType.CONTENT_ITEM -> updateBranchContentItem(buo, contentMetadata, it.key, propertyValue)
                            else -> {
                                // do nothing
                            }
                        }
                    }

                    buo.contentMetadata = contentMetadata
                    buoList.add(buo)
                }
            }
            // resetting extra properties
            branchValueExtractor.extraProperties = null
        }
    }

    private fun updateBranchEventCustomProperty(branchEvent: BranchEvent, propertyKey: String, propertyValue: Any?) {
        propertyValue ?: return
        val customDataKey = propertyKey.substring(propertyKey.indexOf(Defines.Jsonkey.CustomData.key) + Defines.Jsonkey.CustomData.key.length)
        branchEvent.addCustomDataProperty(customDataKey, propertyValue.toString())
    }

    private fun updateBranchContentItem(buo: BranchUniversalObject, contentMetadata: ContentMetadata, propertyKey: String, propertyValue: Any?) {
        propertyValue ?: return
        val contentMetaKey = propertyKey.substring(propertyKey.indexOf(Defines.Jsonkey.ContentItems.key) + Defines.Jsonkey.ContentItems.key.length)
        when (contentMetaKey) {
            Defines.Jsonkey.CanonicalIdentifier.key -> buo.setCanonicalIdentifier(propertyValue.toString())
            Defines.Jsonkey.ProductName.key -> contentMetadata.setProductName(propertyValue.toString())
            Defines.Jsonkey.Price.key -> if (propertyValue is Number?) contentMetadata.setPrice(propertyValue.toString().toDouble(), CurrencyType.INR)
            Defines.Jsonkey.Quantity.key -> if (propertyValue is Number?) contentMetadata.setQuantity(propertyValue.toString().toDouble())
            Defines.Jsonkey.SKU.key -> contentMetadata.setSku(propertyValue.toString())
        }
    }

    private fun updateBranchEventViaDirectProperty(branchEvent: BranchEvent, propertyKey: String, propertyValue: Any?) {
        propertyValue ?: return
        when (propertyKey) {
            Defines.Jsonkey.Revenue.key -> {
                if (propertyValue is Number) branchEvent.setRevenue(propertyValue.toString().toDouble())
            }

            Defines.Jsonkey.PriceCurrency.key -> {
                try {
                    branchEvent.setCurrency(CurrencyType.valueOf(propertyValue.toString()))
                } catch (e: Exception) {
                    branchEvent.setCurrency(CurrencyType.INR)
                }
            }

            Defines.Jsonkey.TransactionID.key -> {
                branchEvent.setTransactionID(propertyValue.toString())
            }
        }
    }
}