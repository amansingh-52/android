package com.grofers.customerapp.ui.aerobar.v2.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.grofers.customerapp.service.database.TableName.AEROBAR

@Entity(tableName = AEROBAR)
data class AeroBarCoolDownEntity(
	@PrimaryKey @ColumnInfo(name = COLUMN_AEROBAR_ID) var id: String,
	@ColumnInfo(name = COLUMN_IMPRESSION_TIMESTAMP) var impTimestamp: Long,
	@ColumnInfo(name = COLUMN_TAP_TIMESTAMP) var tapTimeStamp: Long,
	@ColumnInfo(name = COLUMN_IMPRESSION_COUNT) var impCount: Int,
	@ColumnInfo(name = COLUMN_TAP_COUNT) var tapCount: Int,
	@ColumnInfo(name = COLUMN_SESSION_ID) var sessionId: String
) {

	companion object {

		const val COLUMN_AEROBAR_ID = "aerobar_id"
		const val COLUMN_IMPRESSION_TIMESTAMP = "imp_timestamp"
		const val COLUMN_TAP_TIMESTAMP = "tap_timestamp"
		const val COLUMN_IMPRESSION_COUNT = "imp_count"
		const val COLUMN_TAP_COUNT = "tap_count"
		const val COLUMN_SESSION_ID = "session_id"
	}
}
