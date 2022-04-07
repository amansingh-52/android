package com.grofers.customerapp.ui.screens.address.locationPicker

import android.util.TypedValue
import android.view.View
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import com.grofers.customerapp.R
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.atom.ZIconFontTextView
import com.zomato.ui.atomiclib.atom.ZTextView
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.DebouncedOnClickListener
import com.zomato.ui.atomiclib.utils.UNSET
import com.zomato.ui.atomiclib.utils.getDimensionPixelOffset
import com.zomato.ui.atomiclib.utils.nonNull
import com.zomato.ui.atomiclib.utils.rv.helper.DataBindable
import com.zomato.ui.atomiclib.utils.setTextData

class BLocationItemView(
        itemView: View,
        var interaction: LocationItemClickListener? = null
) : RecyclerView.ViewHolder(itemView), DataBindable<BLocationItemViewRendererData> {

    private val titleView = itemView.findViewById<ZTextView>(R.id.title)
    private val subTitleView = itemView.findViewById<ZTextView>(R.id.subtitle)
    private val iconView = itemView.findViewById<ZIconFontTextView>(R.id.icon)
    private var itemData: BLocationItemViewRendererData? = null

    override fun setData(t: BLocationItemViewRendererData?) {
        t?.let {
            itemData = it
            setLocationItemVH(it)
        } ?: return
    }

    init {
        itemView.setOnClickListener(object : DebouncedOnClickListener() {
            override fun onDebouncedClick(v: View?) {
                interaction?.onLocationSelected(itemData, itemData?.action)
            }
        })
    }

    private fun setLocationItemVH(locationItemData: BLocationItemViewRendererData) {
        if (locationItemData.visiblity != View.GONE
                && locationItemData.titleTextViewItemData.textData?.text?.isNotBlank() == true
                && locationItemData.subtitleTextViewItemData.textData?.text?.isNotBlank() == true) {
            locationItemData.titleTextViewItemData.let {
                titleView.apply {
                    val resolvedTextData = it.textData ?: ZTextData.create(
                            textData = it.text,
                            textColorAttr = it.textColorAttr,
                            textColorRes = it.staticColor,
                            textViewType = ZTextViewType.REGULAR_300,
                            iconStart = it.drawableLeft?.code.nonNull(),
                            iconEnd = it.drawableRight?.code.nonNull()
                    )
                    setTextData(resolvedTextData)
                    if (resolvedTextData.getTextColor(
                                    context,
                                    UNSET
                            ) == UNSET && it.resolvedColor != UNSET
                    ) {
                        setTextColor(it.resolvedColor)
                    }
                    setPaddingRelative(
                            context.getDimensionPixelOffset(it.layoutConfigData.paddingStart),
                            context.getDimensionPixelOffset(it.layoutConfigData.paddingTop),
                            context.getDimensionPixelOffset(it.layoutConfigData.paddingEnd),
                            context.getDimensionPixelOffset(it.layoutConfigData.paddingBottom)
                    )
                    layoutParams = LinearLayout.LayoutParams(
                            it.widthType ?: LinearLayout.LayoutParams.WRAP_CONTENT,
                            it.heightType ?: LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin =
                                context.getDimensionPixelOffset(it.layoutConfigData.marginBottom)
                        topMargin = context.getDimensionPixelOffset(it.layoutConfigData.marginTop)
                        marginStart =
                                context.getDimensionPixelOffset(it.layoutConfigData.marginStart)
                        marginEnd = context.getDimensionPixelOffset(it.layoutConfigData.marginEnd)
                        gravity = it.layoutConfigData.layoutGravity
                    }
                    gravity = it.layoutConfigData.gravity
                }
            }

            locationItemData.subtitleTextViewItemData.let {
                subTitleView.apply {
                    val resolvedTextData = it.textData ?: ZTextData.create(
                            textData = it.text,
                            textColorAttr = it.textColorAttr,
                            textColorRes = it.staticColor,
                            textViewType = ZTextViewType.REGULAR_300,
                            iconStart = it.drawableLeft?.code.nonNull(),
                            iconEnd = it.drawableRight?.code.nonNull()
                    )
                    setTextData(resolvedTextData)
                    if (resolvedTextData.getTextColor(
                                    context,
                                    UNSET
                            ) == UNSET && it.resolvedColor != UNSET
                    ) {
                        setTextColor(it.resolvedColor)
                    }
                    setPaddingRelative(
                            context.getDimensionPixelOffset(it.layoutConfigData.paddingStart),
                            context.getDimensionPixelOffset(it.layoutConfigData.paddingTop),
                            context.getDimensionPixelOffset(it.layoutConfigData.paddingEnd),
                            context.getDimensionPixelOffset(it.layoutConfigData.paddingBottom)
                    )
                    layoutParams = LinearLayout.LayoutParams(
                            it.widthType ?: LinearLayout.LayoutParams.WRAP_CONTENT,
                            it.heightType ?: LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin =
                                context.getDimensionPixelOffset(it.layoutConfigData.marginBottom)
                        topMargin = context.getDimensionPixelOffset(it.layoutConfigData.marginTop)
                        marginStart =
                                context.getDimensionPixelOffset(it.layoutConfigData.marginStart)
                        marginEnd = context.getDimensionPixelOffset(it.layoutConfigData.marginEnd)
                        gravity = it.layoutConfigData.layoutGravity
                    }
                    gravity = it.layoutConfigData.gravity
                }
            }

            locationItemData.iconTextViewItemData.let {
                iconView.apply {
                    val iconData = it.iconData
                    text = iconData.icon
                    setTextColor(resources.getColor(it.iconColor ?: R.color.black))
                    setTextSize(TypedValue.COMPLEX_UNIT_PX, resources.getDimension(iconData.size ?: com.grofers.quickdelivery.R.dimen.font_size_xmedium))
                    setBackgroundResource(it.bgDrawable ?: 0)
                    setPaddingRelative(
                            context.getDimensionPixelOffset(it.layoutConfigData.paddingStart),
                            context.getDimensionPixelOffset(it.layoutConfigData.paddingTop),
                            context.getDimensionPixelOffset(it.layoutConfigData.paddingEnd),
                            context.getDimensionPixelOffset(it.layoutConfigData.paddingBottom)
                    )
                    layoutParams = LinearLayout.LayoutParams(
                            it.widthType ?: LinearLayout.LayoutParams.WRAP_CONTENT,
                            it.heightType ?: LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin =
                                context.getDimensionPixelOffset(it.layoutConfigData.marginBottom)
                        topMargin = context.getDimensionPixelOffset(it.layoutConfigData.marginTop)
                        marginStart =
                                context.getDimensionPixelOffset(it.layoutConfigData.marginStart)
                        marginEnd = context.getDimensionPixelOffset(it.layoutConfigData.marginEnd)
                        gravity = it.layoutConfigData.layoutGravity
                    }
                    gravity = it.layoutConfigData.gravity
                }
            }

        } else {
            itemView.visibility = View.GONE
        }
    }


    interface LocationItemClickListener {
        fun onLocationSelected(data: BLocationItemViewRendererData?, clickAction: ActionItemData?)
    }
}