package com.grofers.customerapp.ui.screens.address.locationPicker

import android.view.View
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IdentificationData
import com.zomato.ui.atomiclib.data.IdentityProvider
import com.zomato.ui.atomiclib.data.interfaces.BackgroundColorProvider
import com.zomato.ui.atomiclib.data.interfaces.DiffUtilDataInterface
import com.zomato.ui.atomiclib.data.text.ZColorData
import com.zomato.ui.atomiclib.utils.UNSET
import com.zomato.ui.atomiclib.utils.rv.data.InactivableItem
import com.zomato.ui.atomiclib.utils.rv.data.SpacingConfiguration
import com.zomato.ui.atomiclib.utils.rv.data.SpacingConfigurationHolder
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import com.zomato.ui.atomiclib.utils.rv.helper.SingleItem
import java.io.Serializable

open class ZTextViewItemRendererData(
    var textViewItemData: ZTextItemData,
    var visiblity: Int? = View.VISIBLE,
    var subtitleTextViewItemData: ZTextItemData? = null,
    val snippetBgColour: ZColorData? = null,
    override var bgColor: ColorData? = null,
    override var spacingConfiguration: SpacingConfiguration? = null,
    override var isInactive: Boolean = false,
    var maxLines: Int = UNSET,
    override val id: String? = null,
    override val comparisonHash: String? = null,
    override val identificationData: IdentificationData? = null
) : UniversalRvData, BackgroundColorProvider, Serializable, SpacingConfigurationHolder, SingleItem, InactivableItem,
     DiffUtilDataInterface,
    IdentityProvider
