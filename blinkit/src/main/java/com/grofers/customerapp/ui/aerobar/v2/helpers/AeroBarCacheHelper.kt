package com.grofers.customerapp.ui.aerobar.v2.helpers

import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.blinkit.blinkitCommonsCode.common.util.exceptionHandlerForLogger
import com.grofers.customerapp.service.database.AppDatabase
import com.grofers.customerapp.service.database.DatabaseManager
import com.grofers.customerapp.ui.aerobar.v2.db.AeroBarCoolDownData
import com.grofers.customerapp.ui.aerobar.v2.db.AeroBarCoolDownEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

/**
 * Cache Mechanism for Aerobars
 */
object AeroBarCacheHelper: CoroutineScope {

	private val database: AppDatabase? by lazy {
		DatabaseManager.database
	}

	private var cachedData: HashMap<String, AeroBarCoolDownData>? = null

	fun init() {
		launch(exceptionHandlerForLogger) {
			populateCacheFromDB()
		}
	}

	/**
	 * Read from cache
	 * if dirty read or cachedData is null then fetch the data from db
	 */

	fun getCoolDownDataFromCache(id: String?): AeroBarCoolDownData? {
		return cachedData?.get(id)
	}

	/**
	 * Write to cache
	 */
	fun putCoolDownDataInCache(data: AeroBarCoolDownData) {
		if (cachedData == null) {
			cachedData = hashMapOf()
		}
		cachedData?.put(data.aeroBarId, data)
		putCoolDownDataInDb(data)
	}

	/**
	 * Fetch data from db and store in cache
	 */
	private suspend fun populateCacheFromDB() {
		val list = database?.getAeroBarCoolDownDao()?.getAllData()?.map { data ->
			convertFromCoolDownEntityToData(data)
		} ?: emptyList()
		cachedData = convertFromListToMapOfAeroBar(list)
	}

	private fun convertFromListToMapOfAeroBar(list: List<AeroBarCoolDownData?>): HashMap<String, AeroBarCoolDownData> {
		val map = hashMapOf<String, AeroBarCoolDownData>()
		list.forEach { data ->
			data?.let {
				map[data.aeroBarId] = data
			}
		}
		return map
	}

	/**
	 * Write to DB
	 */
	private fun putCoolDownDataInDb(data: AeroBarCoolDownData) {
		launch(exceptionHandlerForLogger) {
			val entity = convertFromCoolDownDataToEntity(data)
			if (entity != null) {
				database?.getAeroBarCoolDownDao()?.putData(entity)
			}
		}
	}

	/**
	 * Helper func for converting from AeroBarCoolDownEntity to AeroBarCoolDownData
	 */
	private fun convertFromCoolDownEntityToData(data: AeroBarCoolDownEntity?): AeroBarCoolDownData? {
		data ?: return null
		return AeroBarCoolDownData(
			sessionId = data.sessionId,
			aeroBarId = data.id,
			tapCount = data.tapCount,
			impressionCount = data.impCount,
			impressionTimeStamp = data.impTimestamp,
			tapTimeStamp = data.tapTimeStamp
		)
	}

	/**
	 * Helper func for converting from AeroBarCoolDownData to AeroBarCoolDownEntity
	 */
	private fun convertFromCoolDownDataToEntity(data: AeroBarCoolDownData?): AeroBarCoolDownEntity? {
		data ?: return null
		return AeroBarCoolDownEntity(
			sessionId = data.sessionId,
			id = data.aeroBarId,
			tapTimeStamp = data.tapTimeStamp,
			impTimestamp = data.impressionTimeStamp,
			tapCount = data.tapCount,
			impCount = data.impressionCount
		)
	}

	override val coroutineContext: CoroutineContext
		get() = ProcessLifecycleOwner.get().lifecycleScope.coroutineContext + Dispatchers.IO
}
