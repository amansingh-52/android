package com.grofers.customerapp.analyticsclient.branch.mapper

import com.grofers.blinkitanalytics.base.mapper.ValueExtractor
import com.grofers.customerapp.analyticsclient.branch.mapper.model.BranchDelimiters
import com.grofers.customerapp.analyticsclient.branch.mapper.model.BranchPropertyValueType

class BranchValueExtractor(private val eventProperties: Map<String, Any?>?, private val globalProperties: HashMap<String, Any?>?, var extraProperties: Map<String, Any?>? = null) :
    ValueExtractor<BranchPropertyValueType> {

    override fun getValue(type: BranchPropertyValueType, key: String): Any? {
        return when (type) {
            BranchPropertyValueType.NONE -> null
            BranchPropertyValueType.SINGLE -> extractSingleValue(key)
            BranchPropertyValueType.COMPOSITE -> extractCompositeKeysValue(key)
        }
    }

    private fun extractSingleValue(str: String): Any? {
        return extractValue(str.subSequence(str.indexOf(BranchDelimiters.KEY_START) + 1, str.indexOf(BranchDelimiters.KEY_END)).trim().toString())
    }

    private fun extractCompositeKeysValue(str: String): String? {
        var value = ""
        val parts = str.split(BranchDelimiters.KEY_START, BranchDelimiters.KEY_END)
        parts.forEach { part ->
            if (part.trim().isEmpty()) {
                return@forEach
            }
            when (getPartType(part)) {
                PartType.KEY -> {
                    extractValue(part)?.let { value += it }
                }
                PartType.CONSTANT -> {
                    value += part
                }
            }
        }
        return if (value.trim().isEmpty()) null else value
    }

    private fun extractValue(keyWithDelimiters: String): Any? {
        val keys = getListOfKeysToReadValueFrom(keyWithDelimiters)
        keys.forEach { keyWithPrefix ->
            val key = removeKeyPrefix(keyWithPrefix)
            val value = extraProperties?.get(key)
                    ?: eventProperties?.get(key)
                    ?: globalProperties?.get(key)
            value?.let { return@extractValue it }
        }
        return null
    }

    private fun getListOfKeysToReadValueFrom(keysWithDelimiters: String): List<String> {
        return keysWithDelimiters.split(BranchDelimiters.KEY_OR)
    }

    private fun removeKeyPrefix(str: String) = str.removePrefix(BranchDelimiters.KEY_IDENTIFIER)

    private fun getPartType(part: String): PartType {
        if (part.startsWith(BranchDelimiters.KEY_IDENTIFIER)) {
            return PartType.KEY
        }
        return PartType.CONSTANT
    }

    enum class PartType {
        KEY,
        CONSTANT
    }
}