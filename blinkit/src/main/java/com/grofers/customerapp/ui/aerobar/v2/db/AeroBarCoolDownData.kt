package com.grofers.customerapp.ui.aerobar.v2.db

import java.io.Serializable

data class AeroBarCoolDownData(
	val aeroBarId: String,
	var impressionTimeStamp: Long,
	var tapTimeStamp: Long,
	var impressionCount: Int = 0,
	var tapCount: Int = 0,
	var sessionId: String
): Serializable {

	override fun equals(other: Any?): Boolean {
		return this.aeroBarId == (other as? AeroBarCoolDownData)?.aeroBarId
	}

	override fun hashCode(): Int {
		return aeroBarId.hashCode()
	}
}
