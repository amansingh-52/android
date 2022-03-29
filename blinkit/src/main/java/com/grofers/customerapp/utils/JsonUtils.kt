package com.grofers.customerapp.utils

import android.text.TextUtils
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

fun convertJSONObjectToMap(jsonobj: JSONObject?): HashMap<String, Any?>? {
    jsonobj?.let {
        val map: HashMap<String, Any?> = HashMap()
        val keys = jsonobj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            var value = jsonobj[key]
            if (value is JSONArray) {
                value = convertJSONArrayToList(value)
            } else if (value is JSONObject) {
                value = convertJSONObjectToMap(value)
            }
            map[key] = value
        }
        return map
    }
    return null
}

fun convertJSONArrayToList(array: JSONArray): List<Any> {
    val list: MutableList<Any> = ArrayList()
    for (i in 0 until array.length()) {
        var value = array[i]
        if (value is JSONArray) {
            value = convertJSONArrayToList(value)
        } else if (value is JSONObject) {
            value = convertJSONObjectToMap(value)
        }
        list.add(value)
    }
    return list
}

fun convertJsonArrayStringToList(jsonArrayString: String?): List<String>? {
    if (!TextUtils.isEmpty(jsonArrayString)) {
        try {
            val listData: ArrayList<String> = ArrayList()
            val jsonArray = JSONArray(jsonArrayString)
            if (jsonArray != null) {
                for (i in 0 until jsonArray.length()) {
                    listData.add(jsonArray.getString(i))
                }
            }
            if (listData.isNotEmpty()) {
                return listData
            }
        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }
    return null
}