package com.grofers.customerapp.ui.aerobar.v2.helpers

import com.grofers.customerapp.ui.aerobar.v2.AeroBarV2
import com.grofers.customerapp.ui.aerobar.v2.models.AerobarItem
import com.grofers.customerapp.ui.aerobar.v2.models.AeroBarApiDataV2.CTAFlagData
import com.grofers.customerapp.ui.aerobar.v2.db.AeroBarCoolDownData
import com.grofers.customerapp.ui.aerobar.v2.models.AeroBarData
import com.library.zomato.jumbo2.pref.JumboPreferenceManager

object AeroBarCoolDownHelper {

	private fun isValidAerobar(
		item: AerobarItem
	): Boolean {
		val currentTime = getCurrentTimeInSec()
		val dbData = AeroBarCacheHelper.getCoolDownDataFromCache(item.aerobarId)
		// If data present in db
		if (dbData != null) {
			// If aerobar under tap cooldown then don't show
			item.cooldownPeriod?.tap?.let {
				val time = currentTime - dbData.tapTimeStamp
				if (time < it) return false
			}
			// If aerobar under impression cooldown then don't show
			// dbData.tapTimeStamp == 0L this check is required if impressionCooldown > TapCoolDown
			// then tapCooldown will have preference.
			item.cooldownPeriod?.impression?.takeIf { dbData.tapTimeStamp == 0L }?.let {
				val time = currentTime - dbData.impressionTimeStamp
				if (time < it && dbData.sessionId != getCurrentSessionID()) return false
			}
			// If reached maxShow-count for tap then don't show
			item.maxShowCount?.tap?.let {
				if (dbData.tapCount >= it) return false
			}
			// If reached maxShow-count for impression then don't show
			item.maxShowCount?.impression?.let {
				if (dbData.impressionCount >= it && dbData.sessionId != getCurrentSessionID()) return false
			}
		}

		return true
	}

	/**
	 * Get All the valid Aerobars that will be shown based on Cooldown & maxshowcount logic
	 */
	fun getValidAerobars(aeroBars: List<AerobarItem>?, maxShowCount: Int?): List<AerobarItem> {
		val list = mutableListOf<AerobarItem>()
		aeroBars?.let {
			var maxCount = maxShowCount ?: aeroBars.size
			for (aeroBar in it) {
				if (isValidAerobar(aeroBar) && maxCount > 0) {
					list.add(aeroBar)
					maxCount -= 1
				}
			}
		}
		return list
	}

	private fun getCurrentSessionID() = JumboPreferenceManager.getSessionId()

	private fun getCurrentTimeInSec() = System.currentTimeMillis() / 1000

	/**
	 * If got the aerobar impression then put the required timestamps & counts in db
	 */
	fun putDataForImpression(data: AeroBarData?) {
		if (data == null || data.id.isNullOrEmpty()) return

		val currentSessionId = getCurrentSessionID()
		val oldData = AeroBarCacheHelper.getCoolDownDataFromCache(data.id)
		if (oldData != null) {
			if (oldData.sessionId == currentSessionId) return
			oldData.impressionCount = oldData.impressionCount + 1
			oldData.impressionTimeStamp = getCurrentTimeInSec()
			oldData.tapTimeStamp = 0
			oldData.sessionId = currentSessionId
			AeroBarCacheHelper.putCoolDownDataInCache(oldData)
		} else {
			val currentTime = getCurrentTimeInSec()
			AeroBarCacheHelper.putCoolDownDataInCache(
				AeroBarCoolDownData(
					aeroBarId = data.id ?: "",
					impressionTimeStamp = currentTime,
					tapTimeStamp = 0,
					impressionCount = 1,
					tapCount = 0,
					sessionId = currentSessionId
				)
			)
		}
	}

	/**
	 * If aerobar tapped then put required timestamps & counts in db
	 */
	fun putDataForTap(
		data: AeroBarData?, ignoreMaxCount: Boolean? = false, ignoreCoolDown: Boolean? = false
	) {
		if (data == null || data.id.isNullOrEmpty()) return

		val oldData = AeroBarCacheHelper.getCoolDownDataFromCache(data.id)
		val currentSessionId = getCurrentSessionID()
		if (oldData != null) {
			oldData.tapCount = if (ignoreMaxCount == true) oldData.tapCount else oldData.tapCount + 1
			oldData.tapTimeStamp = if (ignoreCoolDown == true) 0 else getCurrentTimeInSec()
			oldData.impressionTimeStamp = 0
			oldData.sessionId = currentSessionId
			AeroBarCacheHelper.putCoolDownDataInCache(oldData)
		} else {
			val currentTime = getCurrentTimeInSec()
			AeroBarCacheHelper.putCoolDownDataInCache(
				AeroBarCoolDownData(
					aeroBarId = data.id ?: "",
					impressionTimeStamp = 0,
					tapTimeStamp = if (ignoreCoolDown == true) 0 else currentTime,
					impressionCount = if (ignoreMaxCount == true) 0 else 1,
					tapCount = if (ignoreMaxCount == true) 0 else 1,
					sessionId = getCurrentSessionID()
				)
			)
		}
	}

	/**
	 * This func checks if Aerobars should persist on tap if not then removes from stack
	 */
	fun checkFoRemovalOfAerobarFromStack(
		ctaFlag: CTAFlagData?, aeroBarData: AeroBarData?, maxTapCount: Long? = null
	) {
		ctaFlag?.run {
			val coolDownData = AeroBarCacheHelper.getCoolDownDataFromCache(aeroBarData?.id)
			if (persistOnTap != true || (ignoreMaxCount != true && maxTapCount != null && coolDownData != null && coolDownData.tapCount >= maxTapCount)) {
				AeroBarV2.popAeroDataFromAeroBarStack(aeroBarData)
			}
		}
	}
}
