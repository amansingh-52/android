package com.grofers.customerapp.ui.aerobar

import com.grofers.customerapp.R
import com.zomato.ui.atomiclib.annotations.ZTextViewType.MEDIUM_300
import com.zomato.ui.atomiclib.annotations.ZTextViewType.REGULAR_200
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.image.ZImageData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.uitracking.BaseTrackingData
import java.io.Serializable

class AeroBarData private constructor(
    var image: ZImageData? = null,
    var title: ZTextData? = null,
    var subtitle: ZTextData? = null,
    var aerobarId: String? = null,
    val aeroBarType: AeroBarType? = null,
    var button: ButtonData? = null,
    var rightIcon: ZIconData? = null,
    var clickAction: ActionItemData? = null,
    var isRatingSnippetVisible: Boolean = false,
    var lottieUrl: String? = null,
    var cartId: String? = null,
    var orderId: String? = null,
    var orderState: String? = null,
    var position: Int? = null
) : Serializable, BaseTrackingData() {
    constructor(aeroBarApiData: AeroBarApiData) : this(
        ZImageData.create(aeroBarApiData.image),
        ZTextData.create(MEDIUM_300, aeroBarApiData.title),
        ZTextData.create(REGULAR_200, aeroBarApiData.subtitle),
        aeroBarApiData.aerobarId,
        aeroBarApiData.aeroBarType,
        aeroBarApiData.button,
        ZIconData.create(aeroBarApiData.rightIcon, colorRes = R.color.sushi_grey_400),
        aeroBarApiData.clickAction,
        aeroBarApiData.isRatingSnippetVisible == true,
        aeroBarApiData.lottieUrl,
        aeroBarApiData.cartId,
        aeroBarApiData.orderId,
        aeroBarApiData.orderState,
        aeroBarApiData.position
    ) {
        extractAndSaveBaseTrackingData(aeroBarApiData)
    }
}