package com.grofers.customerapp.ui.aerobar.v2

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseActivity
import com.grofers.customerapp.network.BlinkitNetworkCommunicator.logAndPrintException
import com.grofers.customerapp.ui.aerobar.common.AeroBarFailureException
import com.grofers.customerapp.ui.aerobar.v2.interfaces.AeroBarApiDataCommunicatorV2
import com.grofers.customerapp.ui.aerobar.v2.interfaces.AeroBarCommunicatorV2
import com.grofers.customerapp.ui.aerobar.v2.interfaces.AeroBarObservableV2
import com.grofers.customerapp.ui.aerobar.v2.models.AeroBarData
import com.grofers.customerapp.ui.aerobar.v2.models.ConfigData
import com.zomato.commons.helpers.ListUtils
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.helpers.getSafely
import com.zomato.commons.polling.SubscriberChannel
import com.zomato.ui.atomiclib.utils.setupBlurViewWithApiVersionCheck
import com.zomato.ui.lib.utils.ViewUtilConstant.INVALID_POSITION
import eightbitlab.com.blurview.BlurView
import java.util.Stack

object AeroBarV2 {

	private var aeroBarDataStack: Stack<AeroBarData?> = Stack()
	private var aeroBarObservableV2s: ArrayList<AeroBarObservableV2?> = ArrayList()
	private var aeroBarCommunicatorV2: AeroBarCommunicatorV2? = null
	private var initiated = false
	var hasInteractedOnce = false
	private val handler = Handler(Looper.getMainLooper())
	var selectedPage = 0
	private val isCartSavedForType = HashSet<String>()
	private var configData: ConfigData? = null
	private const val BLUR_RADIUS = 20f
	val foregroundActivityContext: BaseActivity<*>?
		get() = aeroBarObservableV2s.getSafely(aeroBarObservableV2s.size - 1) as? BaseActivity<*>?
	var refreshHandler = Handler(Looper.getMainLooper())
	var refreshRunnable: Runnable? = null
	val aeroBarDataArrayList: ArrayList<AeroBarData?>
		get() {
			val data = ArrayList<AeroBarData?>()
			data.addAll(aeroBarDataStack)
			return data
		}
	val aeroBarHeight: Int
		get() = ResourceUtils.getDimensionPixelOffset(R.dimen.aerobar_height)

	fun init(context: Context?) {
		aeroBarCommunicatorV2 = context as? AeroBarCommunicatorV2
	}

	private fun initAeroBar() {
		apiDataForAeroBar
	}

	fun shouldShowAeroBar(): Boolean {
		return aeroBarDataStack.size > 0
	}

	fun getAeroBarView(activity: Activity): View {
		val view = LayoutInflater.from(activity).inflate(R.layout.layout_aerobar_v2, null)
		val blurView = view.findViewById<BlurView>(R.id.aerobar_blur_view)
		val root = activity.window.decorView.rootView as? ViewGroup
		if (root != null) {
			blurView.setupBlurViewWithApiVersionCheck(root).setBlurRadius(BLUR_RADIUS)
		}
		val layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, aeroBarHeight)
		layoutParams.gravity = Gravity.BOTTOM
		view.layoutParams = layoutParams
		return view
	}

	fun pushAeroBarDataToStack(
		aeroBarDataList: List<AeroBarData?>?, firstItem: Boolean, addDelayTransition: Boolean
	) {
		if (ListUtils.isNullOrEmpty(aeroBarDataList)) return
		if (aeroBarDataList != null) {
			for (data in aeroBarDataList) {
				if (data != null && !TextUtils.isEmpty(data.id)) {
					var found = false
					var foundPosition = -1
					for (aerobarData in aeroBarDataStack) {
						if (data.id == aerobarData?.id) {
							found = true
							foundPosition = aeroBarDataStack.indexOf(aerobarData)
						}
					}
					if (found) {
						aeroBarDataStack.removeAt(foundPosition)
					}
					data.itemPositionInStack = aeroBarDataStack.size
					if (firstItem) {
						aeroBarDataStack.add(0, data)
					} else {
						aeroBarDataStack.push(data)
					}
				}
			}
		}
		if (aeroBarDataStack.isEmpty()) return
		notifyAeroBarObservable(addDelayTransition)
	}

	private fun notifyAeroBarObservable(addDelayTransition: Boolean) {
		if (ListUtils.isNullOrEmpty(aeroBarObservableV2s)) return
		handler.post {
			try {
				for (aeroBarObservableV2 in aeroBarObservableV2s) {
					aeroBarObservableV2?.notifyObservable(addDelayTransition)
				}
			} catch (e: Exception) {
				logAndPrintException(e)
			}
		}
	}

	fun addAeroBarObservable(aeroBarObservableV2: AeroBarObservableV2?) {
		if (!aeroBarObservableV2s.contains(aeroBarObservableV2)) {
			aeroBarObservableV2s.add(aeroBarObservableV2)
			initAeroBar()
		}
	}

	fun removeAeroBarObservables(aeroBarObservableV2: AeroBarObservableV2?) {
		if (aeroBarObservableV2s.isNotEmpty()) {
			aeroBarObservableV2s.remove(aeroBarObservableV2)
		}
		if (aeroBarObservableV2s.size == 0) {
			initiated = false
		}
	}

	fun shouldAutoScrollAeroBar(): Boolean {
		return isCartSavedForType.size == 0
	}

	fun popAeroDataFromAeroBarStack(aeroBarData: AeroBarData?) {
		if (aeroBarDataStack.contains(aeroBarData)) {
			aeroBarDataStack.remove(aeroBarData)
			notifyAeroBarObservable(true)
		}
	}

	fun removeApiDataFromDataStack() {
		refreshRunnable?.let { refreshHandler.removeCallbacks(it) }
		removeAerobarDataTypeFromDataStack(AeroBarData.TYPE_API_DATA)
	}

	private fun removeAerobarDataTypeFromDataStack(
		aerobarDataType: Int, specificTypeArray: MutableList<AeroBarData>? = null
	): Boolean {
		specificTypeArray?.clear()
		var removed = false
		try {
			// Since we now call this method from different threads. its better to move away from stack to concurrent data structures.
			val aeroBarDataStackSize = aeroBarDataStack.size
			val copyArray = arrayOfNulls<AeroBarData>(aeroBarDataStackSize)
			aeroBarDataStack.copyInto(copyArray)
			for (index in copyArray.indices) {
				val item = copyArray[index]
				//since its a concurrent operation, lets get actual size of the item.
				val actualIndex = aeroBarDataStack.indexOf(item)
				if (item != null && item.type == aerobarDataType && actualIndex != INVALID_POSITION) {
					aeroBarDataStack.removeAt(actualIndex)
					specificTypeArray?.add(item)
					removed = true
				}
			}
		} catch (error: OutOfMemoryError) {
			// log exception or error like OOM, ArrayStoreException etc
			logAndPrintException(AeroBarFailureException(error, ""))
		} catch (error: ArrayIndexOutOfBoundsException) {
			// if we still got this error then lets it and check why its happening.
			val message = "Type : $aerobarDataType and stack size is ${aeroBarDataStack.size}"
			logAndPrintException(AeroBarFailureException(error, message))
		}
		return removed
	}

	fun refreshAerobars() {
		if (initiated) {
			refreshRunnable?.let { refreshHandler.removeCallbacks(it) }
			apiDataForAeroBar
		}
	}

	val apiDataForAeroBar: Unit
		get() {
			initiated = true
			aeroBarCommunicatorV2?.getAerobarDataFromServer(object: AeroBarApiDataCommunicatorV2 {
				override fun pushApiDataToAerobar(
					aeroBarDataArrayList: ArrayList<AeroBarData?>?,
					subscriberChannel: SubscriberChannel?,
					configData: ConfigData?,
					pollingInterval: Long?
				) {
					removeApiDataFromDataStack()
					if (ListUtils.isNullOrEmpty(aeroBarDataArrayList)) {
						notifyAeroBarObservable(true)
					} else {
						pushAeroBarDataToStack(aeroBarDataArrayList, firstItem = false, addDelayTransition = true)
					}
					this@AeroBarV2.configData = configData
					if ((pollingInterval ?: 0) > 0) {
						val activity: BaseActivity<*>? = foregroundActivityContext
						if (activity?.isInResumedState() == true) {
							refreshRunnable = Runnable { apiDataForAeroBar }.apply {
								refreshHandler.postDelayed(
									this, pollingInterval ?: 0
								)
							}
						}
					}
				}

				override fun removeApiDataFromAerobar(remove: Boolean) {
					removeApiDataFromDataStack()
					notifyAeroBarObservable(true)
				}
			}) ?: run { initiated = false }
		}

	fun clearAllAerobarAndObservables() {
		removeApiDataFromDataStack()
		aeroBarObservableV2s.clear()
		initiated = false
	}
}
