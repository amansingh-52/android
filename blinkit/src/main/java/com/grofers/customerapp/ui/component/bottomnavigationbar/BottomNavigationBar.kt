package com.grofers.customerapp.ui.component.bottomnavigationbar

import android.annotation.SuppressLint
import android.content.Context
import android.database.DataSetObserver
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.transition.TransitionManager
import android.util.AttributeSet
import android.util.Base64
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.widget.LinearLayout
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.adapter.FragmentViewHolder
import androidx.viewpager2.widget.ViewPager2
import com.grofers.customerapp.R
import com.grofers.customerapp.ui.component.bottomnavigationbar.TabHighlightNetworkData.Companion.HIGHLIGHT_TYPE_DOT
import com.grofers.customerapp.ui.component.bottomnavigationbar.TabHighlightNetworkData.Companion.HIGHLIGHT_TYPE_TAG
import com.grofers.quickdelivery.quickDeliveryCrystalPage.util.ViewUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.animation.ZLottieAnimationView
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.atom.ZIconFontTextView
import com.zomato.ui.atomiclib.atom.ZRoundedImageView
import com.zomato.ui.atomiclib.atom.ZTag
import com.zomato.ui.atomiclib.atom.ZTextView
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.TagData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTagData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.init.AtomicUiKit
import com.zomato.ui.atomiclib.utils.getColorFromAttr
import com.zomato.ui.atomiclib.utils.getColorFromData
import com.zomato.ui.atomiclib.utils.getTextBounds
import com.zomato.ui.atomiclib.utils.setIconData
import com.zomato.ui.atomiclib.utils.setPartiallyRoundedRectangleBackgroundDrawableWithStroke
import com.zomato.ui.atomiclib.utils.setTextDataWithMarkdown
import com.zomato.zimageloader.ZImageLoader
import java.lang.ref.WeakReference

class BottomNavigationBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(
    context, attrs, defStyleAttr
), TabHighlighter, ITabTag {

    private var viewPager: ViewPager2? = null
    private var adapter: RecyclerView.Adapter<FragmentViewHolder>? = null
    private var tabDataProvider: BottomTabData.Provider? = null
    private var selectedListener: OnTabSelectedListener? = null
    private var tabAnimationLogicProvider: WeakReference<BottomTabData.TabAnimationLogicProvider?>? =
        null
    private var tabClickListener: OnTabClickListener? = null
    private val selectedListeners = ArrayList<OnTabSelectedListener>()
    private val reselectedListeners = ArrayList<OnTabReselectedListener>()
    private var selectedPosition = -1
    private var isDrawn: MutableLiveData<Boolean> = MutableLiveData()

    private val textDimen = ZTextView.resolveZTextType(ZTextViewType.EXTRABOLD_600)
    private val fontSizeInPx = context.resources.getDimensionPixelOffset(textDimen).toFloat()

    init {
        orientation = HORIZONTAL
        isDrawn.value = false
    }

    companion object {
        const val TAB_VIEW_INFLATE_DURATION = 300L
    }

    override fun dispatchDraw(canvas: Canvas?) {
        super.dispatchDraw(canvas)
        if (childCount > 0) {
            isDrawn.value = true
        }
    }

    fun setupWithViewPager(
        viewPager: ViewPager2,
        defaultSelectedTab: Int = 0,
        animLogicProvider: BottomTabData.TabAnimationLogicProvider? = null
    ) {
        this.viewPager = viewPager
        (viewPager.adapter as? FragmentStateAdapter)?.let { setAdapter(it) }
        viewPager.registerOnPageChangeCallback(OnPageChangeListener())
        addOnTabSelectedListener(ViewPagerOnTabSelectedListener())
        populateFromPagerAdapter(defaultSelectedTab)
    }

    fun setOnTabClickListener(listener: OnTabClickListener) {
        tabClickListener = listener
    }

    fun setOnTabSelectedListener(listener: OnTabSelectedListener) {
        selectedListener = listener
    }

    fun addOnTabSelectedListener(listener: OnTabSelectedListener) {
        if (!selectedListeners.contains(listener)) {
            selectedListeners.add(listener)
        }
    }

    fun removeOnTabSelectedListener(listener: OnTabSelectedListener) {
        selectedListeners.remove(listener)
    }

    fun addOnTabReselectedListener(listener: OnTabReselectedListener) {
        if (!reselectedListeners.contains(listener)) {
            reselectedListeners.add(listener)
        }
    }

    fun removeOnTabReselectedListener(listener: OnTabReselectedListener) {
        reselectedListeners.remove(listener)
    }

    fun setIsDrawnListener(lifecycleOwner: LifecycleOwner, listener: () -> Unit) {
        if (isDrawn.value != false) listener.invoke()
        else {
            isDrawn.removeObservers(lifecycleOwner)
            isDrawn.observe(lifecycleOwner, Observer {
                if (it != true) return@Observer
                isDrawn.removeObservers(lifecycleOwner)
                listener.invoke()
            })
        }
    }

    fun selectTab(position: Int) {
        // check if tab is reselected
        if (selectedPosition == position) {
            // dispatch tab reselected event
            dispatchTabReselectedEvent(position)
        } else {
            // un-select previous tab
            if (selectedPosition != -1) {
                getChildAt(selectedPosition)?.isSelected = false
            }

            // select tab at new position
            getChildAt(position)?.isSelected = true

            // update selected position
            selectedPosition = position

            // dispatch tab selected event
            dispatchTabSelectedEvent(position)
        }
    }

    private fun dispatchTabSelectedEvent(position: Int) {
        for (listener in selectedListeners) {
            listener.onTabSelected(position, tabDataProvider?.getTabData(position)?.tabId)
        }
    }

    private fun dispatchTabReselectedEvent(position: Int) {
        for (listener in reselectedListeners) {
            listener.onTabReselected(position, tabDataProvider?.getTabData(position)?.tabId)
        }
    }

    private fun populateFromPagerAdapter(defaultSelectedTab: Int = 0) {
        removeAllViews()
        selectedPosition = -1

        val adapterCount = adapter?.itemCount
        if (adapterCount == null || adapterCount == 0) return

        val uniformTabViewTextViewLength =
            AtomicUiKit.getDimensionPixelSize(com.zomato.ui.lib.R.dimen.sushi_textsize_200)
        val bottomTabsUIType = getBottomTabsUIType(adapterCount)

        for (i in 0 until adapterCount) {
            tabDataProvider?.getTabData(i)?.let {
                val tabView = TabView(
                    it,
                    uniformTabViewTextViewLength,
                    tabWidth = 0,
                    bottomTabsUIType
                )
                addView(tabView)
                (tabView.layoutParams as LayoutParams).weight =
                    if (it.rightTitle?.text != null && tabDataProvider?.getShowPriorityTab() == true &&
                        bottomTabsUIType == BottomTabsUIType.VERSION_2
                    ) 2f else 1f
            }
        }

        // let all tab views be drawn and then call onTabSelected() so that bottom indicator get the inflated tab view
        postDelayed({
            viewPager?.currentItem?.takeIf { it < adapterCount }?.let {
                /**
                 * Sometimes after rendering tabs,we may need to open specific tab. So if it's not a non-zero value, select that tab.
                 */
                val tabIndexForSelection =
                    if (defaultSelectedTab < adapterCount && defaultSelectedTab > 0) defaultSelectedTab else it
                onTabSelected(
                    tabIndexForSelection,
                    tabDataProvider?.getTabData(tabIndexForSelection)?.tabId
                )
            }
        }, TAB_VIEW_INFLATE_DURATION)
    }

    private fun getBottomTabsUIType(adapterCount: Int): BottomTabsUIType {
        val screenWidth = ViewUtils.screenWidth
        val largerTabWidth: Float = (screenWidth / 3).toFloat()
        val largerPaddingWidth: Float = largerTabWidth / 4
        val iconWidth = AtomicUiKit.getDimensionPixelSize(com.zomato.ui.lib.R.dimen.size22)
        val availableSpaceForText = largerTabWidth - iconWidth - largerPaddingWidth

        var canShowPriorityTab: Boolean
        for (i in 0 until adapterCount) {
            tabDataProvider?.getTabData(i)?.let {
                // For Smaller Tabs - Offers/Wallet
                canShowPriorityTab = if (it.rightTitle?.text == null) {
                    tabDataProvider?.getShowPriorityTab() == true
                }
                // For Larger Tabs - Delivery/Dining
                else {
                    getTextBounds(
                        it.rightTitle?.text!!,
                        fontSizeInPx
                    ).width() < availableSpaceForText
                }

                if (!canShowPriorityTab)
                    return BottomTabsUIType.VERSION_1
            }
        }

        return BottomTabsUIType.VERSION_2
    }

    @SuppressLint("ResourceAsColor")
    fun changeTabsColor(isDark: Boolean = false) {
        if (isDark) {
            setBackgroundColor(context.getColorFromData(ColorData(ColorName.BLACK, null)) ?: 0)
        } else {
            setBackgroundColor(AtomicUiKit.context.getColorFromAttr(android.R.attr.windowBackground))
        }
        for (i in 0 until childCount) {
            (getChildAt(i) as? TabView)?.let {
                if (isDark) {
                    it.textView.setTextColor(
                        context.getColorFromData(
                            ColorData(
                                ColorName.WHITE,
                                null
                            )
                        ) ?: 0
                    )
                } else {
                    it.textView.setTextColor(
                        if (isSelected) AtomicUiKit.getColor(com.zomato.ui.lib.R.color.sushi_black) else AtomicUiKit.getColor(
                            com.zomato.ui.lib.R.color.sushi_grey_500
                        )
                    )
                }
            }
        }
    }

    private fun onTabSelected(position: Int, tabId: String?) {
        selectedListener?.onTabSelected(position, tabId) ?: selectTab(position)
    }

    private inner class OnPageChangeListener : ViewPager2.OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            if (position != selectedPosition) {
                onTabSelected(position, tabDataProvider?.getTabData(position)?.tabId)
            }
        }
    }

    private inner class ViewPagerOnTabSelectedListener : OnTabSelectedListener {
        override fun onTabSelected(position: Int, tabId: String?) {
            viewPager?.currentItem = position
        }
    }

    private inner class ViewPagerAdapterObserver : DataSetObserver() {
        override fun onChanged() {
            populateFromPagerAdapter()
        }

        override fun onInvalidated() {
            populateFromPagerAdapter()
        }
    }

    override fun setTabHighlighted(index: Int, highlightData: TabHighlightData) {
        if (index > -1 && index < childCount) {
            (getChildAt(index) as? Highlightable)?.setHighlighted(highlightData)
        }
    }

    override fun setTabTag(
        index: Int,
        data: TabTagData
    ) {
        if (index > -1 && index < childCount) {
            (getChildAt(index) as? ITabTagData)?.setTagData(data)
        }
    }

    fun getTabAtPosition(position: Int): TabView? {
        return if (position > -1 && position < childCount) {
            (getChildAt(position) as? TabView)
        } else null
    }

    fun setAdapter(newAdapter: FragmentStateAdapter) {
        if (newAdapter is BottomTabData.Provider) {
            adapter = newAdapter
            tabDataProvider = newAdapter
        } else {
            throw RuntimeException("Adapter must be an instance of " + BottomTabData.Provider::class.java.name)
        }
    }

    inner class TabView(
        private val tabData: BottomTabData,
        uniformTextViewSize: Int? = null,
        tabWidth: Int,
        private val bottomTabsUIType: BottomTabsUIType
    ) :
        ConstraintLayout(context), Highlightable, ITabTagData {

        val textView: ZTextView
        private val endTextView: ZTextView
        private val iconTextView: ZIconFontTextView
        private val highlight: View
        private val tagView: ZTag
        private val lottieAnimationView: ZLottieAnimationView

        private var highlightData: TabHighlightData? = null
        private var tabTagData: TabTagData? = null

        init {
            isClickable = true
            layoutParams = LayoutParams(tabWidth, LayoutParams.WRAP_CONTENT)
            contentDescription = tabData.contentDescription
            View.inflate(context, R.layout.layout_bottom_navigation_bar_tab_view, this)

            if (bottomTabsUIType == BottomTabsUIType.VERSION_2) {
                setPadding(
                    0,
                    AtomicUiKit.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.dimen_12),
                    0,
                    AtomicUiKit.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.dimen_12)
                )
            } else {
                // Setting 0 padding for Normal Tabs UI
                setPadding(0, 0, 0, 0)
            }

            textView = findViewById(R.id.text_view)
            iconTextView = findViewById(R.id.icon_text)
            highlight = findViewById(R.id.highlight)
            tagView = findViewById(R.id.tagView)
            lottieAnimationView = findViewById(R.id.lottie_view)
            endTextView = findViewById(R.id.end_text_view)

            val corner =
                resources.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_base)
                    .toFloat()
            highlight.setPartiallyRoundedRectangleBackgroundDrawableWithStroke(
                resources.getColor(com.zomato.ui.lib.R.color.sushi_red_500),
                floatArrayOf(corner, corner, corner, corner, corner, corner, corner, corner),
                resources.getColor(com.zomato.ui.lib.R.color.sushi_white),
                resources.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.sushi_spacing_nano)
            )

            uniformTextViewSize?.takeIf { it != 0 && it != Int.MAX_VALUE }?.let {
                textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, it.toFloat())
            }

            setData()
        }

        override fun setTagData(data: TabTagData) {
            tabData ?: return
            tabTagData = data

            TransitionManager.beginDelayedTransition(this)
            tagView.setZTagDataWithVisibility(
                ZTagData.create(
                    TagData(
                        tagText = TextData(
                            data.titleText, color = data.titleColorData,
                            font = data.titleFontData
                        ),
                        tagColorData = data.titleBgColorData
                    )
                )
            )
        }

        override fun setHighlighted(highlightData: TabHighlightData) {
            this.highlightData = highlightData
            TransitionManager.beginDelayedTransition(this)
            setHighlightState()
        }

        override fun performClick(): Boolean {
            super.performClick()
            tabClickListener?.onTabClicked(tabData.position, tabData.tabId, tabData.trackId)
            onTabSelected(tabData.position, tabData.tabId)
            return true
        }

        private fun setHighlightState() {
            tabTagData?.titleText?.takeIf { it.isNullOrEmpty() }?.let {
                if (highlightData?.showHighlight == true) {
                    resetHighlightViews()
                    val highlightNetworkData = highlightData?.highlightNetworkData
                    when (highlightNetworkData?.highlightType) {
                        HIGHLIGHT_TYPE_DOT -> {
                            highlight.visibility = View.VISIBLE
                        }
                        HIGHLIGHT_TYPE_TAG -> {
                            tagView.setZTagDataWithVisibility(ZTagData.create(highlightNetworkData.tag))
                        }
                    }
                } else {
                    resetHighlightViews()
                }
            }
        }

        private fun resetHighlightViews() {
            highlight.visibility = GONE
            tagView.visibility = GONE
        }

        override fun setSelected(selected: Boolean) {
            super.setSelected(selected)
            setData()
        }

        fun setData() {
            setTabTitle()
            if (shouldProceedWithLottieAnim(tabId = tabData.tabId, tabData?.lottieAnim?.url)) {
                lottieAnimationView.visibility = VISIBLE
                iconTextView.visibility = INVISIBLE
                lottieAnimationView.setAnimationFromUrl(tabData?.lottieAnim?.url)
                lottieAnimationView.repeatCount = tabData?.lottieAnim?.repeatCount ?: 1
                lottieAnimationView.playAnimation()
            } else {
                lottieAnimationView.visibility = GONE
                iconTextView.visibility = VISIBLE
            }
            setupImageSize()
            setupLottieImageViewSize()
            setupImageAndTextView()
            setHighlightState()
        }

        private fun setTabTitle() {
            tabData.title.takeIf { it.isNotEmpty() }?.run {
                textView.visibility = View.VISIBLE
                endTextView.visibility = View.GONE
                textView.text = tabData.title
            } ?: run {
                textView.visibility = View.GONE
                endTextView.visibility = View.GONE
            }

            if (tabDataProvider?.getShowPriorityTab() == true && bottomTabsUIType == BottomTabsUIType.VERSION_2) {
                // For Larger Tabs
                if (tabData.rightTitle?.text != null) {
                    endTextView.visibility = View.VISIBLE
                    textView.visibility = View.GONE
                    endTextView.setTextDataWithMarkdown(
                        ZTextData.create(
                            textData = tabData.rightTitle,
                            textViewType = ZTextViewType.EXTRABOLD_600
                        )
                    )
                }
                // For Smaller Tabs
                else {
                    textView.visibility = View.GONE
                    endTextView.visibility = View.GONE
                }
            }
        }

        fun updateTabText(tabText: String?) {
            tabText?.takeIf { it.isNotEmpty() }?.run {
                textView.visibility = View.VISIBLE
                textView.text = this
            } ?: run {
                tabData.title.takeIf { it.isNotEmpty() }?.run {
                    textView.visibility = View.VISIBLE
                    textView.text = tabData.title
                } ?: run {
                    textView.visibility = View.GONE
                }
            }
        }

        private fun setupImageSize() {
            iconTextView.layoutParams.height =
                AtomicUiKit.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.size22)
            iconTextView.layoutParams.width =
                AtomicUiKit.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.size22)
        }

        private fun setupLottieImageViewSize() {
            lottieAnimationView.layoutParams.height =
                AtomicUiKit.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.size22)
            lottieAnimationView.layoutParams.width =
                AtomicUiKit.getDimensionPixelOffset(com.zomato.ui.lib.R.dimen.size22)
        }

        private fun setupImageAndTextView() {
            iconTextView.setIconData(
                ZIconData.create(
                    IconData(
                        tabData.activeIcon
                    )
                )
            )
            if (isSelected) {
                iconTextView.setTextColor(AtomicUiKit.getColor(com.zomato.sushilib.R.color.sushi_avacado_500))
                textView.setTextColor(AtomicUiKit.getColor(com.zomato.sushilib.R.color.sushi_avacado_500))
            } else {
                iconTextView.setTextColor(AtomicUiKit.getColor(com.zomato.ui.lib.R.color.sushi_grey_500))
                textView.setTextColor(AtomicUiKit.getColor(com.zomato.ui.lib.R.color.sushi_grey_500))
            }
        }

    }

    /**
     * there can be cases where we want to show lottie view only once.
     * tabAnimationLogicProvider helps in deciding that.
     * @return returns true if we want to show lottie view else false.
     */
    private fun shouldProceedWithLottieAnim(tabId: String?, animUrl: String?): Boolean {

        if (tabAnimationLogicProvider?.get() == null)
            return false
        else return tabAnimationLogicProvider?.get()?.shouldShowTabAnimation(tabId, animUrl)
            ?: false
    }

    interface OnTabClickListener {
        fun onTabClicked(position: Int, tabId: String?, trackId: String?)
    }

    interface OnTabSelectedListener {
        fun onTabSelected(position: Int, tabId: String?)
    }

    interface OnTabReselectedListener {
        fun onTabReselected(position: Int, tabId: String?)
    }

    /**
     * VERSION_1 - Normal Bottom Tabs - Title below icon
     * VERSION_2 - Priority Bottom Tabs - Title on Right side of icon - only for dining and delivery
     */
    enum class BottomTabsUIType {
        VERSION_1,
        VERSION_2
    }
}
