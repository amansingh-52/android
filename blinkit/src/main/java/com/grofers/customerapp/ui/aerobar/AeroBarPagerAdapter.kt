package com.grofers.customerapp.ui.aerobar

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.viewpager.widget.PagerAdapter
import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.customerapp.R
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.base.tracking.transformers.AnalyticsDefaultValue

/**
 * Created by ekansh on 17/03/17.
 */
class AeroBarPagerAdapter(
    private val context: Context,
    val aeroBarClickListener: AeroBarClickListener?
) : PagerAdapter() {
    private var aeroBarDataList: ArrayList<AeroBarData>? = ArrayList()
    private var trackedAerobarList: MutableSet<String?> = mutableSetOf()
    override fun getCount(): Int {
        return if (aeroBarDataList == null) {
            0
        } else {
            aeroBarDataList!!.size
        }
    }

    override fun isViewFromObject(view: View, obj: Any): Boolean {
        return view == obj
    }

    override fun instantiateItem(container: ViewGroup, position: Int): Any {
        val viewHolder: AeroBarItemViewHolder
        val data = aeroBarDataList!![position]
        val view: View
        if (container.findViewWithTag<View?>(position) == null) {
            view = LayoutInflater.from(context).inflate(
                R.layout.layout_aerobar_item,
                null
            )
            view.tag = position
            container.addView(view)
        } else {
            view = container.findViewWithTag(position)
        }
        viewHolder = AeroBarItemViewHolder(view,aeroBarClickListener)
        viewHolder.bind(data)
        if (!trackedAerobarList.contains(data.aerobarId)) {
            trackAerobarShown(data)
            trackedAerobarList.add(data.aerobarId)
        }
        return view
    }

    private fun trackAerobarShown(data: AeroBarData) {
        ImpressionAnalytics.viewShown(hashMapOf(
            Pair(Constants.EVENT_NAME, "Live Order Status Widget V2 Shown"),
            Pair("order_id", data.orderId ?: AnalyticsDefaultValue.STRING.value),
            Pair("cart_id", data.cartId?: AnalyticsDefaultValue.STRING.value),
        ))
    }


    override fun destroyItem(container: ViewGroup, position: Int, obj: Any) {
        container.removeView(obj as View)
    }

    override fun getItemPosition(obj: Any): Int {
        return POSITION_NONE
    }

    fun setAeroBarDataList(arrayList: ArrayList<AeroBarData>?) {
        if (aeroBarDataList == null) {
            aeroBarDataList = ArrayList()
        }
        aeroBarDataList!!.clear()
        aeroBarDataList!!.addAll(arrayList!!)
        notifyDataSetChanged()
    }
}