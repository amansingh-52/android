package com.grofers.customerapp.service.database

const val DB_NAME = "consumers.db"
const val DB_VERSION = 40

object TableName {
    const val CART = "carts_table"
}

object MigrationConstants {
   const val SQL_CREATE_RECENT_LOCATION_TABLE =
        "CREATE TABLE IF NOT EXISTS recent_location_searches_table " +
                "(country TEXT, " +
                "pincode TEXT, " +
                "city TEXT, " +
                "addressType INTEGER, " +
                "addressTag TEXT, " +
                "locationSource TEXT, " +
                "lon REAL NOT NULL, " +
                "label TEXT, " +
                "primaryId INTEGER PRIMARY KEY, " +
                "addressLineFirst TEXT, " +
                "name TEXT, " +
                "state TEXT, " +
                "id INTEGER NOT NULL, " +
                "showBottomSeparator INTEGER, " +
                "landmark TEXT, " +
                "addressLineSecond TEXT, " +
                "lat REAL NOT NULL);"
}