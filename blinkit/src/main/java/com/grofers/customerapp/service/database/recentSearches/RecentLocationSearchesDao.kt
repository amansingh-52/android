package com.grofers.customerapp.service.database.recentSearches

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.grofers.customerapp.ui.screens.address.common.models.Address
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentLocationSearchesDao {

    @Query("SELECT * FROM recent_location_searches_table")
    fun getAll(): Flow<List<Address>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocations(address: List<Address>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocations(address: Address): Long

    @Delete
    suspend fun deleteLocation(address: Address)
}