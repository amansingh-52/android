package com.grofers.customerapp.ui.aerobar

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import com.grofers.customerapp.R
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.data.action.ActionItemData
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur
import java.util.*


object AeroBar {

    var hasInteractedOnce: Boolean = false

    private var aeroBarDataStack: Stack<AeroBarData?> = Stack()
    private var aeroBarObservables: ArrayList<AeroBarObservable>? = ArrayList()
    private var aeroBarCommunicator: AeroBarCommunicator? = null
    private var initiated = false
    private val handler = Handler(Looper.getMainLooper())
    var selectedPage: Int = 0
    fun handleClickActionEvent(actionItemData: ActionItemData?) {
        aeroBarCommunicator?.handleClickActionEvent(actionItemData)
    }

    fun init(communicator: AeroBarCommunicator?) {
        aeroBarCommunicator = communicator
    }

    fun shouldShowAeroBar(): Boolean {
        return aeroBarDataStack.size > 0
    }

    fun getAeroBarView(activity: Activity): View {
        val view = LayoutInflater.from(activity).inflate(
            R.layout.layout_aerobar,
            null
        )
        val blurView: BlurView = view.findViewById(R.id.aerobar_blur_view)
        val root = activity.window.decorView.rootView as ViewGroup
        blurView.setupWith(root)
            .setBlurAlgorithm(RenderScriptBlur(ResourceUtils.getContext()))
            .setBlurRadius(BLUR_RADIUS)
            .setHasFixedTransformationMatrix(false)
        val layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            aeroBarHeight
        )
        layoutParams.gravity = Gravity.BOTTOM
        view.layoutParams = layoutParams
        return view
    }

    val aeroBarHeight: Int
        get() = ResourceUtils.getDimensionPixelOffset(R.dimen.margin_64_dp)
    val aeroBarDataArrayList: ArrayList<AeroBarData?>
        get() {
            val datas = ArrayList<AeroBarData?>()
            datas.addAll(aeroBarDataStack)
            return datas
        }

    fun pushAeroBarDataToStack(aeroBarDatas: List<AeroBarData>?) {
        if (isNullOrEmpty(aeroBarDatas) || aeroBarDatas == null) return
        for (data in aeroBarDatas) {
            if (!TextUtils.isEmpty(data.aerobarId)) {
                var found = false
                var foundPosition = -1
                for (aerodata in aeroBarDataStack) {
                    if (data.aerobarId == aerodata!!.aerobarId) {
                        found = true
                        foundPosition = aeroBarDataStack.indexOf(aerodata)
                    }
                }
                if (found) {
                    aeroBarDataStack.removeAt(foundPosition)
                }
                aeroBarDataStack.push(data)
            }
        }
        if (isStackNullOrEmpty) return
        notifyAeroBarObservable()
    }

    private fun notifyAeroBarObservable() {
        if (isNullOrEmpty(aeroBarObservables)) return
        handler.post {
            try {
                for (aeroBarObservable in aeroBarObservables!!) {
                    aeroBarObservable.notifyObservable()
                }
            } catch (e: Exception) {

            }
        }
    }

    private val isStackNullOrEmpty: Boolean
        get() = aeroBarDataStack.isEmpty()

    fun addAeroBarObservable(aeroBarObservable: AeroBarObservable) {
        if (aeroBarObservables == null) {
            aeroBarObservables = ArrayList()
        }
        if (!aeroBarObservables!!.contains(aeroBarObservable)) {
            aeroBarObservables!!.add(aeroBarObservable)
        }
    }

    fun removeAeroBarObservables(aeroBarObservable: AeroBarObservable) {
        if (aeroBarObservables != null && aeroBarObservables!!.isNotEmpty()) {
            aeroBarObservables!!.remove(aeroBarObservable)
        }
        /**
         * Activity stack is empty - aerobar will be re initialized.
         */
        if (aeroBarObservables!!.size == 0) {
            initiated = false
            //            MqttClientProvider.Companion.getClient(context).unsubscribe(this);
        }
    }

    fun popAeroDataFromAeroBarStack(aeroBarData: AeroBarData?) {
        if (aeroBarDataStack.contains(aeroBarData)) {
            aeroBarDataStack.remove(aeroBarData)
            notifyAeroBarObservable()
        }
    }

    private fun clearAeroBarStack(): Boolean {
        val removed = false
        try {
            aeroBarDataStack.clear()
        } catch (error: OutOfMemoryError) {

        } catch (error: ArrayIndexOutOfBoundsException) {

        }
        return removed
    }

    val apiDataForAeroBar: Unit
        get() {
            if (aeroBarCommunicator != null) {
                aeroBarCommunicator!!.getAerobarDataFromServer(object :
                    AeroBarHelper.AeroBarApiDataCommunicator {
                    override fun pushApiDataToAerobar(
                        aeroBarDataArrayList: ArrayList<AeroBarData>?
                        /**, SubscriberChannel subscriberChannel */
                    ) {
                        this@AeroBar.clearAeroBarStack()
                        if (isNullOrEmpty(aeroBarDataArrayList)) {
                            notifyAeroBarObservable()
                        } else {
                            pushAeroBarDataToStack(
                                aeroBarDataArrayList
                            )
                        }
                    }

                    override fun removeApiDataFromAerobar(remove: Boolean) {
                        removeAerobars()
                    }
                })
            }
        }

    fun removeAerobars() {
        this@AeroBar.clearAeroBarStack()
        notifyAeroBarObservable()
    }

    private const val BLUR_RADIUS = 20f
    fun isNullOrEmpty(list: List<*>?): Boolean {
        return list == null || list.isEmpty()
    }
}