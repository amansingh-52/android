package com.grofers.customerapp.ui.aerobar.v2.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.grofers.customerapp.service.database.TableName.AEROBAR

@Dao
interface AeroBarCoolDownDao {

	@Query("SELECT * FROM $AEROBAR")
	suspend fun getAllData(): List<AeroBarCoolDownEntity>?

	@Insert(onConflict = OnConflictStrategy.REPLACE)
	suspend fun putData(entity: AeroBarCoolDownEntity)
}
