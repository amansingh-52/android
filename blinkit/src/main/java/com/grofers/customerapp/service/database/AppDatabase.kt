package com.grofers.customerapp.service.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.service.database.cart.CartDao
import com.grofers.customerapp.service.database.cart.CartItem
import com.grofers.customerapp.service.database.recentSearches.RecentLocationSearchesDao
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.quickdelivery.NetworkLoggingUtils
import com.grofers.quickdelivery.base.init.ApiExceptionData
import com.grofers.quickdelivery.base.tracking.transformers.AnalyticsDefaultValue
import com.zomato.commons.logging.ZCrashLogger

@Database(entities = [Address::class, CartItem::class], version = DB_VERSION, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recentSearchesDao(): RecentLocationSearchesDao
    abstract fun cartDao(): CartDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_38_41 = object : Migration(38, 41) {
            override fun migrate(database: SupportSQLiteDatabase) {
                with(database) {
                    execSQL(MigrationConstants.SQL_CREATE_TEMP_CART_TABLE)
                    execSQL(MigrationConstants.SQL_INSERT_INTO_TEMP_CART_TABLE)
                    execSQL(MigrationConstants.SQL_DROP_CART_TABLE)
                    execSQL(MigrationConstants.SQL_ALTER_TEMP_CART_TABLE)
                    execSQL(MigrationConstants.SQL_CREATE_RECENT_LOCATION_TABLE)
                }
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                var localInstance = init(context)
                INSTANCE = localInstance
                try {
                    localInstance.openHelper.writableDatabase
                } catch (e: Exception) {
                    localInstance.openHelper.close()
                    val dbPath = context.getDatabasePath(DB_NAME)
                    if (SQLiteDatabase.deleteDatabase(dbPath)) {
                        localInstance = init(context)
                        INSTANCE = localInstance
                        localInstance.openHelper.writableDatabase
                    }
                    logDBException(ApiExceptionData(emptyMap(), e))
                }
                return localInstance
            }
        }

        private fun init(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DB_NAME
            ).addMigrations(MIGRATION_38_41).fallbackToDestructiveMigration()
                .build()
        }

        private fun logDBException(apiExceptionData: ApiExceptionData) {
            val map = hashMapOf<String, Any?>()
            map[com.grofers.quickdelivery.base.tracking.Constants.EVENT_NAME] = "Http Error"
            map["message"] = apiExceptionData.throwable?.stackTraceToString()
                ?: AnalyticsDefaultValue.STRING.value
            InteractionAnalytics.trackAction(map)
            val logMessage = String.format(
                "%s | %s | %s",
                "NETWORK ERROR",
                apiExceptionData.params[NetworkLoggingUtils.STATUS_CODE],
                apiExceptionData.params["endpoint"]
            )
            ZCrashLogger.logMessage(logMessage)
        }

    }


}