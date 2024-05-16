package com.grofers.customerapp.service.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.blinkit.analytics.jumbo.tables.error.helper.AppErrorEventHelper
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.grofers.customerapp.service.database.cart.CartDao
import com.grofers.customerapp.service.database.cart.CartItem
import com.grofers.customerapp.service.database.recentSearches.RecentLocationSearchesDao
import com.grofers.customerapp.ui.aerobar.v2.db.AeroBarCoolDownDao
import com.grofers.customerapp.ui.aerobar.v2.db.AeroBarCoolDownEntity

@Database(
	entities = [Address::class, CartItem::class, AeroBarCoolDownEntity::class],
	version = DB_VERSION,
	exportSchema = true
)
abstract class AppDatabase: RoomDatabase() {

	abstract fun recentSearchesDao(): RecentLocationSearchesDao
	abstract fun cartDao(): CartDao
	abstract fun getAeroBarCoolDownDao(): AeroBarCoolDownDao

	companion object {

		@Volatile
		private var INSTANCE: AppDatabase? = null

		private val MIGRATION_38_41 = object: Migration(38, 41) {
			override fun migrate(db: SupportSQLiteDatabase) {
				with(db) {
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
				} catch (t: Throwable) {
					localInstance.openHelper.close()

					AppErrorEventHelper.trackDatabaseError(t)

					val dbPath = context.getDatabasePath(DB_NAME)
					if (SQLiteDatabase.deleteDatabase(dbPath)) {
						localInstance = init(context)
						INSTANCE = localInstance
						localInstance.openHelper.writableDatabase
					}
				}
				return localInstance
			}
		}

		private fun init(context: Context): AppDatabase {
			return Room.databaseBuilder(
				context.applicationContext, AppDatabase::class.java, DB_NAME
			).addMigrations(MIGRATION_38_41).fallbackToDestructiveMigration().build()
		}
	}
}
