package com.grofers.customerapp.ui.screens.address.locationPicker

import android.text.TextUtils
import android.view.View
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import com.grofers.customerapp.R
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.atom.ZIconSupportTextView
import com.zomato.ui.atomiclib.atom.ZTextView
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.DebouncedOnClickListener
import com.zomato.ui.atomiclib.utils.TextIconSupportUtils
import com.zomato.ui.atomiclib.utils.UNSET
import com.zomato.ui.atomiclib.utils.getDimensionPixelOffset
import com.zomato.ui.atomiclib.utils.nonNull
import com.zomato.ui.atomiclib.utils.rv.helper.DataBindable
import com.zomato.ui.atomiclib.utils.setTextData

class ZTextViewItemView(
        itemView: View,
        var interaction: TextViewItemClickListener? = null
) :
        RecyclerView.ViewHolder(itemView), DataBindable<ZTextViewItemRendererData> {

    val root = itemView
    private val zTitleTextView = itemView.findViewById<ZTextView>(R.id.title)
    private val zSubtitle1TextView = itemView.findViewById<ZTextView>(R.id.subtitle)
    private var currentData: ZTextViewItemRendererData? = null

    private val resources = itemView.context.resources

    override fun setData(t: ZTextViewItemRendererData?) {
        if (t == null) return
        currentData = t
        setTextViewDecoration(t)
    }

    init {
        zTitleTextView.apply {
            setOnClickListener(object : DebouncedOnClickListener() {
                override fun onDebouncedClick(v: View?) {
                    interaction?.onTextClicked(
                            this@ZTextViewItemView.currentData,
                            this@ZTextViewItemView.currentData?.textViewItemData?.action
                    )
                }
            })
        }
        zSubtitle1TextView.apply {
            setOnClickListener(object : DebouncedOnClickListener() {

                override fun onDebouncedClick(v: View?) {
                    interaction?.onTextClicked(
                            this@ZTextViewItemView.currentData,
                            this@ZTextViewItemView.currentData?.subtitleTextViewItemData?.action
                    )
                }
            }
            )
        }
    }

    // Set the basic decorations and essentials of the ZTextView
    private fun setTextViewDecoration(textRendererData: ZTextViewItemRendererData) {
        if (textRendererData.visiblity == View.GONE ||
                (textRendererData.textViewItemData.text?.text.isNullOrBlank() && textRendererData.textViewItemData.textData?.text.isNullOrBlank())
        ) {
            zTitleTextView.visibility = View.GONE
            zSubtitle1TextView.visibility = View.GONE
            return
        }

        textRendererData.textViewItemData.let { textData ->
            zTitleTextView.apply {
                val resolvedTextData = textData.textData ?: ZTextData.create(
                        textData = textData.text,
                        textColorAttr = textData.textColorAttr,
                        textColorRes = textData.staticColor,
                        textViewType = ZTextViewType.REGULAR_300,
                        iconStart = textData.drawableLeft?.code.nonNull(),
                        iconEnd = textData.drawableRight?.code.nonNull()
                )
                if (resolvedTextData.getIconStart().isEmpty() && resolvedTextData.getIconEnd()
                                .isEmpty()
                ) {
                    setTextData(resolvedTextData)
                    if (resolvedTextData.getTextColor(
                                    context,
                                    UNSET
                            ) == UNSET && textData.resolvedColor != UNSET
                    ) {
                        setTextColor(textData.resolvedColor)
                    }
                } else {
                    setUpContinuousIconView(
                            resolvedTextData.text.toString(),
                            if (resolvedTextData.getIconStart()
                                            .isNotEmpty()
                            ) resolvedTextData.getIconStartColor(context) else resolvedTextData.getIconEndColor(
                                    context
                            ),
                            resolvedTextData.getIconEnd(),
                            resolvedTextData.getIconStart(),
                            this,
                            textData.spacingEnd,
                            textData.startIconSize
                                    ?: resources.getDimensionPixelOffset(com.grofers.quickdelivery.R.dimen.font_size_small),
                            textData.endIconSize
                                    ?: resources.getDimensionPixelOffset(com.grofers.quickdelivery.R.dimen.font_size_small)
                    )
                    setTextViewType(resolvedTextData.type ?: ZTextViewType.REGULAR_300)
                    setTextColor(resolvedTextData.getTextColor(context))
                    letterSpacing = resolvedTextData.letterSpacing ?: 0f
                }
                compoundDrawablePadding =
                        context.getDimensionPixelOffset(com.grofers.quickdelivery.R.dimen.qd_margin_4)
                setPaddingRelative(
                        context.getDimensionPixelOffset(textData.layoutConfigData.paddingStart),
                        context.getDimensionPixelOffset(textData.layoutConfigData.paddingTop),
                        context.getDimensionPixelOffset(textData.layoutConfigData.paddingEnd),
                        context.getDimensionPixelOffset(textData.layoutConfigData.paddingBottom)
                )
                layoutParams = LinearLayout.LayoutParams(
                        textData.widthType ?: LinearLayout.LayoutParams.WRAP_CONTENT,
                        textData.heightType ?: LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin =
                            context.getDimensionPixelOffset(textData.layoutConfigData.marginBottom)
                    topMargin = context.getDimensionPixelOffset(textData.layoutConfigData.marginTop)
                    marginStart =
                            context.getDimensionPixelOffset(textData.layoutConfigData.marginStart)
                    marginEnd = context.getDimensionPixelOffset(textData.layoutConfigData.marginEnd)
                    gravity = textData.layoutConfigData.layoutGravity
                }
                gravity = textData.layoutConfigData.gravity
            }
        }
        textRendererData.subtitleTextViewItemData?.let { textData ->
            zSubtitle1TextView.apply {
                visibility = View.VISIBLE
                val resolvedTextData = textData.textData ?: ZTextData.create(
                        textData = textData.text,
                        textColorAttr = textData.textColorAttr,
                        textColorRes = textData.staticColor,
                        textViewType = ZTextViewType.REGULAR_300,
                        iconStart = textData.drawableLeft?.code.nonNull(),
                        iconEnd = textData.drawableRight?.code.nonNull()
                )
                setTextData(resolvedTextData)
                if (resolvedTextData.getTextColor(
                                context,
                                UNSET
                        ) == UNSET && textData.resolvedColor != UNSET
                ) {
                    setTextColor(textData.resolvedColor)
                }
                compoundDrawablePadding =
                        context.getDimensionPixelOffset(com.grofers.quickdelivery.R.dimen.qd_margin_4)
                setPaddingRelative(
                        context.getDimensionPixelOffset(textData.layoutConfigData.paddingStart),
                        context.getDimensionPixelOffset(textData.layoutConfigData.paddingTop),
                        context.getDimensionPixelOffset(textData.layoutConfigData.paddingEnd),
                        context.getDimensionPixelOffset(textData.layoutConfigData.paddingBottom)
                )
                layoutParams = LinearLayout.LayoutParams(
                        textData.widthType ?: LinearLayout.LayoutParams.WRAP_CONTENT,
                        textData.heightType ?: LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin =
                            context.getDimensionPixelOffset(textData.layoutConfigData.marginBottom)
                    topMargin = context.getDimensionPixelOffset(textData.layoutConfigData.marginTop)
                    marginStart =
                            context.getDimensionPixelOffset(textData.layoutConfigData.marginStart)
                    marginEnd = context.getDimensionPixelOffset(textData.layoutConfigData.marginEnd)
                    gravity = textData.layoutConfigData.layoutGravity
                }
                gravity = textData.layoutConfigData.gravity
            }
        } ?: kotlin.run {
            zSubtitle1TextView.visibility = View.GONE
        }

        textRendererData.maxLines.takeIf { it != UNSET }?.let {
            zTitleTextView.maxLines = it
            zTitleTextView.ellipsize = TextUtils.TruncateAt.END
        }
        textRendererData.snippetBgColour?.getColor(zTitleTextView.context)?.let {
            root.setBackgroundColor(it)
        } ?: run {
            root.background = null
        }
    }

    private fun setUpContinuousIconView(
            text: String?,
            color: Int,
            suffixIcon: String?,
            prefixIcon: String?,
            zTextView: ZTextView,
            spacingEnd: Int = 2,
            suffixIconSize: Int = resources.getDimensionPixelOffset(com.grofers.quickdelivery.R.dimen.font_size_small),
            prefixIconSize: Int = resources.getDimensionPixelOffset(com.grofers.quickdelivery.R.dimen.font_size_small)
    ) {
        val modifiedText = StringBuilder()
        val iconsArray = mutableListOf<String>()
        if (!prefixIcon.isNullOrEmpty()) {
            modifiedText.append(ZIconSupportTextView.ICON_IDENTIFIER)
            modifiedText.append(ZIconSupportTextView.ICON_SINGLE_SPACE)
            modifiedText.append(ZIconSupportTextView.ICON_SINGLE_SPACE)
            iconsArray.add(prefixIcon)
        }
        modifiedText.append(text)
        if (!suffixIcon.isNullOrEmpty()) {
            for (i in 1..spacingEnd) {
                modifiedText.append(ZIconSupportTextView.ICON_SINGLE_SPACE)
            }
            modifiedText.append(ZIconSupportTextView.ICON_IDENTIFIER)
            iconsArray.add(suffixIcon)
        }

        val modifiedCharSequence = modifiedText as? CharSequence

        modifiedCharSequence?.let {
            val iconDecoratedSequence = TextIconSupportUtils.getTextForTV(
                    zTextView.context,
                    it,
                    iconsArray.toTypedArray(),
                    null,
                    floatArrayOf(prefixIconSize.toFloat(), suffixIconSize.toFloat()),
                    false,
                    zTextView.context.getDimensionPixelOffset(com.grofers.quickdelivery.R.dimen.font_size_small).toFloat(),
                    color
            )
            zTextView.text = iconDecoratedSequence
        }
    }

    /* *
    * Use only in case of scenarios where feedback is not required
    * Gives the click listeners of prefix/suffix/text
    **/
    interface TextViewItemClickListener {
        fun onTextClicked(data: ZTextViewItemRendererData?, clickAction: ActionItemData?)
    }
}
