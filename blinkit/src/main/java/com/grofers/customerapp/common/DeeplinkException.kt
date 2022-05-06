package com.grofers.customerapp.common

class DeeplinkException(override val message: String? = "Deeplink Failed") : Exception(message)