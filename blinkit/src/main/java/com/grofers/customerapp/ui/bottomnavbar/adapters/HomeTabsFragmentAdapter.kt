package com.grofers.customerapp.ui.bottomnavbar.adapters

import android.annotation.SuppressLint
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.blinkit.blinkitCommonsKit.base.ui.fragment.BaseFragment
import com.blinkit.commonWidgetizedUiKit.ui.view.fragment.CwFragment
import com.blinkit.commonWidgetizedUiKit.utils.getDefaultCwApiParams
import com.grofers.customerapp.utils.Utils
import com.grofers.quickdelivery.common.deeplink.isFeedTabsDeeplink
import com.grofers.quickdelivery.config.response.BottomTabData
import com.zomato.commons.helpers.getSafely
import java.lang.ref.WeakReference
import java.util.concurrent.ConcurrentHashMap

class HomeTabsFragmentAdapter(activity: FragmentActivity, private val customFeedDeeplink: String? = null):
	FragmentStateAdapter(activity) {

	private val tabsList = mutableListOf<BottomTabData>()
	private val tabFragments = ConcurrentHashMap<String?, WeakReference<Fragment>>()

	@SuppressLint("NotifyDataSetChanged")
	fun setItems(items: List<BottomTabData>) {
		tabsList.clear()
		tabFragments.clear()
		tabsList.addAll(items)
		notifyDataSetChanged()
	}

	fun getItemData(position: Int): BottomTabData? = tabsList.getSafely(position)

	fun getFragment(position: Int): Fragment? = getItemData(position)?.id?.let { getFragment(it) }

	fun getFragment(id: String?): Fragment? = tabFragments[id]?.get()

	override fun getItemCount(): Int = tabsList.size

	override fun createFragment(position: Int): Fragment {
		val tabId = tabsList.getSafely(position)?.id
		val deeplink = customFeedDeeplink?.takeIf { tabsList[position].deeplink.isFeedTabsDeeplink() }
			?: tabsList[position].deeplink
		val tabFragment = createFragmentFromDeeplink(
			deeplink, showLoader = tabsList[position].config?.showLoader ?: true
		)
		tabFragments[tabId] = WeakReference(tabFragment)

		return tabFragment
	}

	private fun createFragmentFromDeeplink(deeplink: String?, showLoader: Boolean = true): BaseFragment =
		Utils.getFragmentFromDeeplink(deeplink, true, showLoader) ?: CwFragment.newInstance(
			CwFragment.getModel(getDefaultCwApiParams(deeplink)), isViewPagerFragment = true
		)
}
