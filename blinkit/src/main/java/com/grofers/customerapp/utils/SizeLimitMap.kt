package com.grofers.customerapp.utils

internal class SizeLimitMap<K, V>(private val maxSize: Int) :
    LinkedHashMap<K, V>() {
    override fun removeEldestEntry(eldest: Map.Entry<K, V>): Boolean {
        return size > maxSize
    }
}