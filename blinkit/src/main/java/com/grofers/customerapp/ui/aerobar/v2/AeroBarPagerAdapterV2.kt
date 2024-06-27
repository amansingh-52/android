package com.grofers.customerapp.ui.aerobar.v2

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.viewpager.widget.PagerAdapter
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsEvent
import com.blinkit.blinkitCommonsKit.tracking.Constants
import com.grofers.blinkitanalytics.ImpressionAnalytics.Companion.viewShown
import com.grofers.blinkitanalytics.events.models.EventConstants.Key.Global.AEROBAR_ID
import com.grofers.customerapp.R
import com.grofers.customerapp.common.EventConstants.Key.Global.ORDER_STATE
import com.grofers.customerapp.ui.aerobar.v2.models.AeroBarData
import com.grofers.customerapp.ui.aerobar.v3.AeroBarItemV3VH
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
import com.zomato.commons.helpers.getSafely

class AeroBarPagerAdapterV2(private val context: Context?): PagerAdapter() {

	private var aeroBarDataList: ArrayList<AeroBarData?> = ArrayList()
	private val trackedAerobarList = ArrayList<String?>()
	override fun getCount(): Int {
		return aeroBarDataList?.size ?: 0
	}

	override fun isViewFromObject(view: View, obj: Any): Boolean {
		return view == obj
	}

	override fun instantiateItem(container: ViewGroup, position: Int): Any {
		val data = aeroBarDataList.getSafely(position)
		val view = getItemView(container, position, data)
		data?.id?.let {
			if (!trackedAerobarList.contains(it)) {
				trackAerobarShown(data)
				trackedAerobarList.add(it)
			}
		}
		return view
	}

	private fun getItemView(container: ViewGroup, position: Int, data: AeroBarData?): View =
		if (AeroBarV2.aerobarV3Enabled) {
			getItemViewV3(container, position, data)
		} else {
			getItemViewV2(container, position, data)
		}

	private fun getItemViewV2(container: ViewGroup, position: Int, data: AeroBarData?): View {
		val view: View
		if (container.findViewWithTag<View?>(position) == null) {
			view = LayoutInflater.from(context).inflate(R.layout.layout_aerobar_item_v2, null).apply { tag = position }
			container.addView(view)
		} else {
			view = container.findViewWithTag(position)
		}
		val viewHolder = AeroBarItemViewHolderV2(view)
		viewHolder.bind(data)
		return view
	}

	private fun getItemViewV3(container: ViewGroup, position: Int, data: AeroBarData?): View {
		val view: View
		if (container.findViewWithTag<View?>(position) == null) {
			view = LayoutInflater.from(context).inflate(R.layout.layout_aerobar_item_v3, null).apply { tag = position }
			container.addView(view)
		} else {
			view = container.findViewWithTag(position)
		}
		val viewHolder = AeroBarItemV3VH(view)
		viewHolder.bind(data)
		return view
	}

	private fun trackAerobarShown(data: AeroBarData?) {
		val eventProperties = HashMap<String, Any?>()
		eventProperties[Constants.EVENT_NAME] = AnalyticsEvent.AerobarShown.event
		eventProperties[ORDER_STATE] = data?.title ?: AnalyticsDefaultValue.STRING.value
		eventProperties[AEROBAR_ID] = data?.id ?: AnalyticsDefaultValue.STRING.value
		viewShown(eventProperties)
	}

	override fun destroyItem(container: ViewGroup, position: Int, obj: Any) {
		(obj as? View)?.let {
			container.removeView(it)
		}
	}

	override fun getItemPosition(obj: Any): Int {
		return POSITION_NONE
	}

	fun setAeroBarDataList(arrayList: ArrayList<AeroBarData?>?) {
		aeroBarDataList.clear()
		if (arrayList != null) {
			aeroBarDataList.addAll(arrayList)
		}
		notifyDataSetChanged()
	}
}
