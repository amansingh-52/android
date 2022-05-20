package com.grofers.customerapp.service.database

const val DB_NAME = "consumers.db"
const val DB_VERSION = 41

object TableName {
    const val CART = "carts_table"
}

object CartKeys {
    const val ID = "_id"
    const val PRODUCT_ID = "product_id"
    const val MERCHANT_ID = "merchant_id"
    const val PRODUCT_NAME = "product_name"
    const val QUANTITY = "quantity"
    const val UNAVAILABLE_QUANTITY = "unavailable_quantity"
    const val PRICE = "price"
    const val MRP = "mrp"
    const val UNIT = "unit"
    const val INVENTORY = "inventory"
    const val IMAGE_URL = "image_url"
    const val ADD_TIMESTAMP = "add_timestamp"
    const val UPDATION_TIMESTAMP = "updation_timestamp"
}

object MigrationConstants {
    private const val TEMP_CART = "cart_table"
    const val SQL_CREATE_TEMP_CART_TABLE = "CREATE TABLE $TEMP_CART " +
            "(${CartKeys.ID} INTEGER PRIMARY KEY NOT NULL, " +
            "${CartKeys.PRODUCT_ID} TEXT NOT NULL, " +
            "${CartKeys.MERCHANT_ID} INTEGER, " +
            "${CartKeys.PRODUCT_NAME} TEXT, " +
            "${CartKeys.QUANTITY} INTEGER, " +
            "${CartKeys.UNAVAILABLE_QUANTITY} INTEGER NOT NULL DEFAULT 0, " +
            "${CartKeys.PRICE} REAL, " +
            "${CartKeys.MRP} REAL, " +
            "${CartKeys.UNIT} TEXT NOT NULL, " +
            "${CartKeys.INVENTORY} INTEGER," +
            "${CartKeys.IMAGE_URL} TEXT, " +
            "${CartKeys.ADD_TIMESTAMP} TEXT, " +
            "${CartKeys.UPDATION_TIMESTAMP} TEXT);"
    const val SQL_INSERT_INTO_TEMP_CART_TABLE = "INSERT INTO $TEMP_CART SELECT " +
            "${CartKeys.ID}, " +
            "${CartKeys.PRODUCT_ID}, " +
            "${CartKeys.MERCHANT_ID}, " +
            "${CartKeys.PRODUCT_NAME}, " +
            "${CartKeys.QUANTITY}, " +
            "${CartKeys.UNAVAILABLE_QUANTITY}, " +
            "${CartKeys.PRICE}, " +
            "${CartKeys.MRP}, " +
            "${CartKeys.UNIT}, " +
            "${CartKeys.INVENTORY}, " +
            "${CartKeys.IMAGE_URL}, " +
            "${CartKeys.ADD_TIMESTAMP}, " +
            "${CartKeys.UPDATION_TIMESTAMP} " +
            "FROM ${TableName.CART} "
    const val SQL_DROP_CART_TABLE = "DROP TABLE ${TableName.CART}"
    const val SQL_ALTER_TEMP_CART_TABLE = "ALTER TABLE $TEMP_CART RENAME to ${TableName.CART}"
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