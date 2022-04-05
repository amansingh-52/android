package com.grofers.customerapp.service.database

import android.content.Context

object DatabaseManager {

    lateinit var database: AppDatabase

    internal fun init(context: Context) {
        database = AppDatabase.getDatabase(context)
    }

}