package com.grofers.customerapp.service.database.recentSearches

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentLocationSearchesDao {

	@Query("SELECT * FROM recent_location_searches_table ORDER BY primaryId DESC")
	fun getAll(): Flow<List<Address>>

	/*
	Deletes location on timestamp basis to maintain capacity of 10.
	 */
	@Query("DELETE FROM recent_location_searches_table WHERE primaryId not IN (SELECT primaryId FROM recent_location_searches_table ORDER BY primaryId DESC LIMIT 9)")
	fun deleteOldLocations()

	@Transaction
	suspend fun replaceNewLocationWithOldOnes(address: Address) {
		deleteOldLocations()
		insertLocations(address)
	}

	@Insert(onConflict = OnConflictStrategy.REPLACE)
	suspend fun insertLocations(address: Address): Long

	@Delete
	suspend fun deleteLocation(address: Address)

	@Query("SELECT EXISTS (SELECT 1 FROM recent_location_searches_table WHERE lat = :lat AND lon = :lon)")
	suspend fun locationExists(lat: Double, lon: Double): Boolean
}
