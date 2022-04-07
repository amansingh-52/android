package com.grofers.customerapp.ui.screens.address.common.viewHolders

import android.view.View
import com.google.android.gms.maps.model.LatLng
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.common.visibleGoneIf
import com.grofers.customerapp.databinding.ItemLocationItemBinding
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.utils.AddressUtils
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel
import com.zomato.ui.atomiclib.utils.setIconData
import com.zomato.ui.atomiclib.utils.setTextData
import com.zomato.ui.lib.R
import java.util.*

class RecentLocationVH(
    private val itemBinding: ItemLocationItemBinding,
    private val interaction: LocationSearchAdapter.LocationInteraction?
) :
    ItemViewModel<Address?>() {

    private var currentData: Address? = null

    override fun setItem(item_T: Address?) {
        currentData = item_T

        item_T?.let { addressDetail ->
            setClickListeners(addressDetail)

            itemBinding.delivers.setTextData(
                ZTextData.create(
                    textData = TextData(
                        text = addressDetail.addressTag,
                        font = TextSizeData(
                            weight = FontName.SEMI_BOLD,
                            size = VariationType.VARIATION_200
                        )
                    ),
                    textColorRes = R.color.sushi_blue_200,
                    textViewType = ZTextViewType.SEMIBOLD_200
                )
            )

            itemBinding.iconLayout.visibility = View.VISIBLE

            itemBinding.icon.setIconData(
                ZIconData.create(
                    icon = ResourceUtils.getString(R.string.icon_font_time),
                    colorRes = R.color.sushi_black,
                    size = ResourceUtils.getDimension(R.dimen.dimen_16).toInt()
                )
            )

            itemBinding.distance.setTextData(
                ZTextData.create(
                    textData = TextData(
                        text = getDistance(),
                        font = TextSizeData(
                            weight = FontName.MEDIUM,
                            size = VariationType.VARIATION_100
                        )
                    ),
                    textColorRes = R.color.sushi_black,
                    textViewType = ZTextViewType.MEDIUM_100
                )
            )

            itemBinding.locationTitle.setTextData(
                ZTextData.create(
                    textData = TextData(
                        text = addressDetail.label?.capitalize(Locale.getDefault()),
                        font = TextSizeData(
                            weight = FontName.SEMI_BOLD,
                            size = VariationType.VARIATION_400
                        )
                    ),
                    textColorRes = R.color.sushi_black,
                    textViewType = ZTextViewType.SEMIBOLD_400
                )
            )

            itemBinding.locationSubtitle.setTextData(
                ZTextData.create(
                    textData = TextData(
                        text = AddressUtils.getDisplayString(addressDetail),
                        font = TextSizeData(
                            weight = FontName.REGULAR,
                            size = VariationType.VARIATION_300
                        )
                    ),
                    textColorRes = R.color.sushi_black,
                    textViewType = ZTextViewType.REGULAR_300
                )
            )

            itemBinding.progress.visibility = View.GONE
            itemBinding.btnShare.visibility = View.GONE
            itemBinding.edit.visibility = View.GONE
            itemBinding.bottomSeparator.visibleGoneIf(addressDetail.showBottomSeparator == true)
        }
    }

    private fun getDistance(): String {
        if (currentData == null) return ""

        val currentLat =
            PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "").toDoubleOrNull()
        val currentLon =
            PreferencesManager.get(CommonLib.SharedPrefsKeys.LONGITUDE, "").toDoubleOrNull()

        if (currentLat != null && currentLon != null && currentData?.lat != null && currentData?.lon != null) {
            val dist = AddressUtils.distanceBetweenInKm(
                LatLng(currentLat, currentLon),
                LatLng(currentData?.lat ?: 0.0, currentData?.lon ?: 0.0)
            )

            return if(dist > 0.0) {
                String.format(
                    ResourceUtils.getString(com.grofers.customerapp.R.string.dist_km),
                    dist.toString()
                )
            } else {
                ""
            }
        }

        return ""
    }

    private fun setClickListeners(addressDetail: Address) {
        itemBinding.root.setOnClickListener {
            interaction?.onAddressClick(addressDetail)
        }
    }
}