package com.grofers.customerapp.transformers

import android.view.ContextThemeWrapper
import com.grofers.customerapp.ui.screens.wallet.WalletConstants
import com.grofers.customerapp.ui.screens.wallet.WalletResponse
import com.grofers.customerapp.uikit.UIKitBridgeProviderImpl
import com.grofers.customerapp.utils.getDate
import com.grofers.quickdelivery.base.utils.Utils
import com.grofers.quickdelivery.ui.BaseItemTransformer
import com.grofers.quickdelivery.ui.snippets.walletTransaction.ImageTextSnippetTransactionData
import com.grofers.quickdelivery.ui.widgets.common.models.WidgetModel
import com.zomato.sushilib.annotations.ColorName
import com.zomato.sushilib.utils.theme.ResourceThemeResolver
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.init.AtomicUiKit
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import com.zomato.ui.lib.R
import java.util.*

class BType213TypeWalletDetailTransformer : BaseItemTransformer<WalletResponse> {
    override fun transformToRvData(data: WidgetModel<WalletResponse>): List<UniversalRvData> {
        val universalRvList = mutableListOf<UniversalRvData>()
        data.data?.transactions?.map {
            universalRvList.add(
                ImageTextSnippetTransactionData(
                    id = it?.id.toString(),
                    imageData = when (it?.typeEnum) {
                        WalletConstants.PURCHASE -> ImageData(url = "https://cdn.grofers.com/assets/ui/spent.png")
                        else -> ImageData(url = "https://cdn.grofers.com/assets/ui/earn.png")
                    },
                    titleData = TextData(
                        text = it?.typeTitle?.capitalize(Locale.getDefault()),
                        color = ColorData(ColorName.BLACK, VariationType.VARIATION_900),
                        font = TextSizeData(
                            weight = FontName.REGULAR,
                            size = VariationType.VARIATION_400
                        )
                    ),
                    subtitleData = it?.time?.let { time ->
                        TextData(
                            text = "ID: ${it.id} | ${
                                getDate(
                                    time * 1000,
                                    "dd MMM yy hh:mm a"
                                )
                            }",
                            color = ColorData(ColorName.GREY, VariationType.VARIATION_600),
                            font = TextSizeData(
                                weight = FontName.REGULAR,
                                size = VariationType.VARIATION_200
                            )
                        )
                    },
                    description = TextData(
                        text = when (it?.typeEnum) {
                            WalletConstants.PURCHASE -> "-₹${it.amount}"
                            else -> "+₹${it?.amount}"
                        },
                        color = when (it?.typeEnum) {
                            WalletConstants.PURCHASE -> ColorData(ColorName.RED,VariationType.VARIATION_500)
                            else -> Utils.getAccentColorData()
                        },
                        font = TextSizeData(
                            weight = FontName.SEMI_BOLD,
                            size = VariationType.VARIATION_500
                        )
                    ), null, null, null
                )
            )
        }
        return universalRvList
    }
}