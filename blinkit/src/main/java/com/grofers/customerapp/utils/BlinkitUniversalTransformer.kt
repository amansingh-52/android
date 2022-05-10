package com.grofers.customerapp.utils

import android.view.ContextThemeWrapper
import com.grofers.customerapp.transformers.BType213TypeWalletDetailTransformer
import com.grofers.quickdelivery.BuildConfig
import com.grofers.quickdelivery.R
import com.grofers.quickdelivery.base.action.blinkitaction.BlinkitDeeplinkActionData
import com.grofers.quickdelivery.base.utils.ColorUtil
import com.grofers.quickdelivery.base.utils.Utils
import com.grofers.quickdelivery.ui.BaseItemTransformer
import com.grofers.quickdelivery.ui.WidgetConstants
import com.grofers.quickdelivery.ui.widgets.common.models.BaseWidgetData
import com.grofers.quickdelivery.ui.widgets.common.models.WidgetModel
import com.zomato.commons.logging.ZLogger
import com.zomato.sushilib.annotations.ColorName
import com.zomato.sushilib.utils.theme.ResourceThemeResolver
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.config.LayoutConfigData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.init.AtomicUiKit
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import com.zomato.ui.lib.organisms.snippets.imagetext.v2type10.V2ImageTextSnippetDataType10

object BlinkitUniversalTransformer {
    private val map = mutableMapOf<Int, BaseItemTransformer<BaseWidgetData>>()

    init {
        addToMap(WidgetConstants.TYPE_WALLET_DETAIL, BType213TypeWalletDetailTransformer())
    }


    private fun addToMap(type: Int, itemTransformer: BaseItemTransformer<*>) {
        if (map[type] != null) {
            onError("Transformer  already register for this type$type")
        }
        (itemTransformer as? BaseItemTransformer<BaseWidgetData>)?.let {
            map[type] = it
        }
    }

    private fun onError(errorMessage: String) {
        if (BuildConfig.DEBUG) {
            throw RuntimeException(errorMessage)
        } else {
            ZLogger.eLog("UniversalTransformer", errorMessage)
        }
    }


    @Suppress("UNCHECKED_CAST")
    fun transformItems(items: List<WidgetModel<BaseWidgetData>>): List<UniversalRvData> {
        val itemList = mutableListOf<UniversalRvData>()
        items.forEach { model ->
            val baseItemTransformer = map[model.type]
            if (baseItemTransformer != null) {
                val header = getHeaderFromWidgetModel(model)
                if (header != null) {
                    itemList.add(header)
                }
                (baseItemTransformer as? BaseItemTransformer<BaseWidgetData>)?.transformToRvData(
                    model
                )?.let {
                    itemList.addAll(it)
                }
            } else {
                //  onError("no transformer exist for this file ${model.javaClass}")
            }
        }
        return itemList
    }
    private fun getHeaderFromWidgetModel(data: WidgetModel<BaseWidgetData>): UniversalRvData? {
        if (data.headerConfig?.showHeader == true && data.headerConfig?.title?.isNotEmpty() == true) {
            val buttonData = ButtonData()
            if (data.headerConfig?.showButton == true) {
                buttonData.text = data.headerConfig?.buttonText
                buttonData.font = TextSizeData(FontName.BOLD, VariationType.VARIATION_300)
                buttonData.color = Utils.getAccentColorData()
                buttonData.clickAction =
                    ActionItemData(actionData = BlinkitDeeplinkActionData(data.headerConfig?.buttonDeeplink))
            }
            val marginStart =
                data.headerConfig?.image?.let { R.dimen.qd_margin_0 } ?: run { com.zomato.ui.lib.R.dimen.sushi_spacing_mini }

            val paddingBottom = data.headerConfig?.subtitle?.let { R.dimen.qd_margin_8 }
                ?: run { R.dimen.qd_margin_6 }

            return V2ImageTextSnippetDataType10(
                imageData = data.headerConfig?.image?.let { ImageData(it, height = 56, width = 56) },
                titleData = data.headerConfig?.titleData ?: TextData(
                    text = data.headerConfig?.title,
                    color = ColorData(ColorName.GREY, VariationType.VARIATION_900),
                    font = TextSizeData(
                        weight = FontName.BOLD,
                        size = VariationType.VARIATION_500
                    )
                ),
                subtitleData = data.headerConfig?.subtitleData ?: TextData(
                    data.headerConfig?.subtitle,
                    font = TextSizeData(
                        weight = FontName.REGULAR,
                        size = VariationType.VARIATION_200
                    )
                ),
                rightButton = buttonData,
                layoutConfig = LayoutConfigData(
                    marginStart = marginStart,
                    paddingEnd = com.zomato.ui.lib.R.dimen.dimen_0,
                    paddingBottom = paddingBottom,
                    paddingTop = R.dimen.qd_margin_8
                ),
                bgColor = data.headerConfig?.bgColor?.let { ColorUtil.hexToColorData(it) },
                rightActionLayoutConfig = LayoutConfigData(
                    paddingStart = R.dimen.sushi_spacing_mini,
                    paddingTop = R.dimen.sushi_spacing_micro,
                    paddingBottom = R.dimen.sushi_spacing_micro
                )
            )
        }
        return null
    }
}