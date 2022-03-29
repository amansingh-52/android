package com.grofers.customerapp.utils

/**
 * Created by shubhamgupta on {28/03/22}
 */

fun List<*>?.isValidList(): Boolean {
    return this != null && this.isNotEmpty()
}