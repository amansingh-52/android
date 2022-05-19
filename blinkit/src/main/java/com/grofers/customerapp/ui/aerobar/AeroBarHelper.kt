package com.grofers.customerapp.ui.aerobar

import android.animation.Animator
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.FrameLayout
import androidx.lifecycle.LifecycleOwner
import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.base.BaseActivity
import com.grofers.customerapp.common.CommonLib.BundleConstants.ORDER_ID
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.base.utils.Utils.checkIfActivityIsDestroyed
import com.grofers.quickdelivery.common.preferences.PreferencesManager.CART_ID
import com.grofers.quickdelivery.quickDeliveryCrystalPage.view.CrystalActivityV2
import com.grofers.quickdelivery.quickDeliveryCrystalPage.viewmodel.CrystalAerobarProvider
import com.zomato.ui.atomiclib.data.action.ActionItemData


object AeroBarHelper {
    const val AEROBAR_API_DATA_DISMISSED_PERSISTENT = "AEROBAR_API_DATA_DISMISSED_PERSISTENT"
    private const val AEROBAR_API_DATA_DISMISSED_NON_PERSISTENT =
        "AEROBAR_API_DATA_DISMISSED_NON_PERSISTENT"
    private const val DEFAULT_DELAY = 150L
    private const val QUERY_PARAM_RATING = "rating"

    /**
     * Need helper functions for deeplinks
     */
    @JvmOverloads
    fun showAeroBar(
        activity: BaseActivity<*>,
        notified: Boolean = false,
        lifecycleOwner: LifecycleOwner
    ) {
        val rootView = getRootView(activity)
        var aerobarView: View? = findAeroBarFromRootview(activity, rootView)
        if (aerobarView != null) {
            aerobarView.visibility = View.VISIBLE
        }
        if (AeroBar.shouldShowAeroBar()) {
            if (aerobarView == null) {
                aerobarView = AeroBar.getAeroBarView(activity)
                aerobarView.tag = activity.hashCode()
                for (i in 0 until rootView.childCount) {
                    if (i != 0) {
                        rootView.removeViewAt(i)
                    }
                }
                rootView.addView(aerobarView, 1)
            }
            val aeroBarViewHolder = AeroBarViewHolder(
                aerobarView,
                object : AeroBarClickListener {
                    override fun onAeroBarClick(
                        aeroBarData: AeroBarData?,
                        actionItemData: ActionItemData?
                    ) {
                        //TODO: Remove hard coded action use apiDataAction
                        val intent = Intent(
                            activity,
                            CrystalActivityV2::class.java
                        )
                        intent.putExtra(CART_ID, aeroBarData?.cartId)
                        intent.putExtra(ORDER_ID, aeroBarData?.orderId)
                        activity.startActivity(intent)
                        //   actionItemData?.let { apiDataAction(aeroBarData, it) }
                    }

                    override fun onAeroBarRightIconClick(aeroBarData: AeroBarData?, rating: Int?) {
                        AeroBar.popAeroDataFromAeroBarStack(aeroBarData)
                    }
                })
                aeroBarViewHolder.bind(
                    activity,
                    activity.notShownYet,
                    object : Animator.AnimatorListener {
                        override fun onAnimationStart(animation: Animator) {
                            fireAeroBarAboutToBeShownCallback(
                                activity,
                                DEFAULT_DELAY
                            )
                        }

                        override fun onAnimationEnd(animation: Animator?) {
                            val view = rootView.getChildAt(0)
                            if (view != null) {
                                val layoutParams = view.layoutParams as FrameLayout.LayoutParams
                                layoutParams.setMargins(
                                    0,
                                    0,
                                    0,
                                    AeroBar.aeroBarHeight
                                )
                                view.layoutParams = layoutParams
                            }
                            fireAeroBarCallback(
                                activity,
                                true,
                                50
                            )
                        }

                        override fun onAnimationCancel(animation: Animator) {}
                        override fun onAnimationRepeat(animation: Animator) {}
                    },
                    notified
                )
            if (activity.notShownYet) {
                activity.notShownYet = false
            }
        } else {
            removeAeroBarView(rootView, aerobarView, activity)
            fixMarginForContainerView(rootView)
            fireAeroBarCallback(activity, false, 50)
        }
    }

    fun hideAerobar(activity: BaseActivity<*>?) {
        val rootView = activity?.let { getRootView(it) } ?: return
        val aerobarView = findAeroBarFromRootview(activity, rootView)
        if (aerobarView != null) {
            removeAeroBarView(rootView, aerobarView, activity)
            fixMarginForContainerView(rootView)
            fireAeroBarCallback(activity, false, 50)
        }
    }

    private fun fireAeroBarCallback(activity: BaseActivity<*>, shown: Boolean, delay: Long) {
        Handler(Looper.getMainLooper()).postDelayed(
            Runnable {
                if (checkIfActivityIsDestroyed(activity)) return@Runnable
                if (activity is AerobarLayoutListener) {
                    val listener = activity as AerobarLayoutListener
                    if (shown) {
                        listener.onAeroBarShown()
                    } else {
                        listener.onAeroBarHidden()
                    }
                }
            },
            delay
        )
    }

    private fun fireAeroBarAboutToBeShownCallback(activity: BaseActivity<*>, delay: Long) {
        Handler(Looper.getMainLooper()).postDelayed(
            Runnable {
                if (checkIfActivityIsDestroyed(activity)) return@Runnable
                if (activity is AerobarLayoutListener) {
                    val listener = activity as AerobarLayoutListener
                    listener.onAeroBarAboutToBeShown()
                }
            },
            delay
        )
    }

    private fun findAeroBarFromRootview(
        activity: BaseActivity<*>,
        rootView: FrameLayout
    ): View? {
        return rootView.findViewWithTag(activity.hashCode())
    }

    private fun getRootView(activity: BaseActivity<*>): FrameLayout {
        return activity.findViewById<View>(activity.getContainerIdForAeroBar()) as FrameLayout
    }

    private fun fixMarginForContainerView(rootView: FrameLayout) {
        val view = rootView.getChildAt(0)
        if (view != null) {
            val layoutParams = view.layoutParams as FrameLayout.LayoutParams
            if (layoutParams.bottomMargin != 0) {
                layoutParams.setMargins(
                    0,
                    0,
                    0,
                    0
                )
                view.layoutParams = layoutParams
            }
        }
    }

    private fun removeAeroBarView(
        rootView: FrameLayout,
        aerobarView: View?,
        activity: BaseActivity<*>
    ) {
        if (aerobarView != null) {
            rootView.removeView(aerobarView)
            activity.notShownYet = true
        }
    }

    fun getAeroBarDataFromApiData(aerobarList: ArrayList<AeroBarApiData?>): ArrayList<AeroBarData> {
        val dataArrayList = ArrayList<AeroBarData>()
        val set = (aeroBarStringSetPersistent ?: HashSet()).apply {
            addAll(aeroBarStringSetNonPersistent?.filterNotNull() ?: HashSet())
        }
        for (apiData in aerobarList) {
            if (apiData != null && (!set.contains(apiData.aerobarId))) {
                dataArrayList.add(AeroBarData(apiData))
            }
        }
        return dataArrayList
    }

    fun apiDataAction(aeroBarData: AeroBarData?, actionItemData: ActionItemData) {
        AeroBar.handleClickActionEvent(actionItemData)
        handleVisibilityAfterClick(aeroBarData, actionItemData)
    }

    private fun handleVisibilityAfterClick(
        aeroBarData: AeroBarData?,
        actionItemData: ActionItemData?
    ) {
        if (aeroBarData != null && aeroBarData.aeroBarType?.dismissable == true && actionItemData?.actionType == "type_dismiss_aerobar") {
            AeroBar.popAeroDataFromAeroBarStack(aeroBarData)
            putAeroBarIdInPrefs(
                aeroBarData,
                aeroBarData.aeroBarType.persistent
            )
        }
    }

    private fun putAeroBarIdInPrefs(aeroBarData: AeroBarData, isPersistent: Boolean) {
        val set = if (isPersistent) aeroBarStringSetPersistent else aeroBarStringSetNonPersistent
        val set1 = if (set != null) {
            HashSet(set)
        } else {
            HashSet()
        }
        set1.add(aeroBarData.aerobarId)
        PreferencesManager.putStringSet(
            if (isPersistent) AEROBAR_API_DATA_DISMISSED_PERSISTENT
            else AEROBAR_API_DATA_DISMISSED_NON_PERSISTENT,
            set1
        )
    }

    private val aeroBarStringSetPersistent: HashSet<String?>?
        get() = PreferencesManager.getStringSet(
            AEROBAR_API_DATA_DISMISSED_PERSISTENT,
            null
        ) as HashSet<String?>?

    private val aeroBarStringSetNonPersistent: HashSet<String?>?
        get() = PreferencesManager.getStringSet(
            AEROBAR_API_DATA_DISMISSED_NON_PERSISTENT,
            null
        ) as HashSet<String?>?


    interface AeroBarApiDataCommunicator {
        fun pushApiDataToAerobar(aeroBarDataArrayList: ArrayList<AeroBarData>?)
        fun removeApiDataFromAerobar(remove: Boolean)
    }
}