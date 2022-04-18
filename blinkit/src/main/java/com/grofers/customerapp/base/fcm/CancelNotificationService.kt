package com.grofers.customerapp.base.fcm

import android.app.IntentService
import android.content.Intent

/**
 * Creates an IntentService.  Invoked by your subclass's constructor.
 */

class CancelNotificationService : IntentService(LOG_TAG) {
    override fun onHandleIntent(intent: Intent?) {}

    companion object {
        private val LOG_TAG = CancelNotificationService::class.java.simpleName
    }
}