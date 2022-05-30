package com.grofers.customerapp.ui.screens.address.common.viewHolders

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.widget.PopupMenu
import androidx.appcompat.view.ContextThemeWrapper
import com.google.android.gms.maps.model.LatLng
import com.grofers.customerapp.R
import com.grofers.customerapp.base.roundedRectBgDrawableWithStrokeAndFeedback
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.preferences.PreferencesManager
import com.grofers.customerapp.common.visibleGoneIf
import com.grofers.customerapp.databinding.ItemLocationItemBinding
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.quickdelivery.quickDeliveryCrystalPage.util.getRadiusForImageType
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.snippets.dialog.ZCustomDialog
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel
import com.zomato.ui.atomiclib.utils.setIconData
import com.zomato.ui.atomiclib.utils.setTextData
import java.util.*


/**
 * Created by Himanshu Yadav
 */

class LocationDetailVH(
    private val itemBinding: ItemLocationItemBinding,
    private val interaction: LocationSearchAdapter.LocationInteraction?
) :
    ItemViewModel<Address?>() {

    private var currentData: Address? = null
    fun getData(): Address? = currentData

    override fun setItem(item_T: Address?) {
        currentData = item_T

        currentData?.let { addressDetail ->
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
                    icon = AddressUtils.getAddressLabelIcon(addressDetail),
                    colorRes = R.color.sushi_black,
                    size = ResourceUtils.getDimension(R.dimen.dimen_16).toInt()
                )
            )

            itemBinding.distance.setTextData(
                ZTextData.create(
                    textData = TextData(
                        text = getDistance().first,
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

            if (addressDetail.label.isNullOrEmpty()) {
                itemBinding.locationSubtitle.setTextData(
                    ZTextData.create(
                        textData = TextData(
                            text = AddressUtils.getDisplayString(addressDetail),
                            font = TextSizeData(
                                weight = FontName.REGULAR,
                                size = VariationType.VARIATION_400
                            )
                        ),
                        textColorRes = R.color.sushi_black,
                        textViewType = ZTextViewType.REGULAR_400
                    )
                )
            } else {
                itemBinding.locationSubtitle.setTextData(
                    ZTextData.create(
                        textData = TextData(
                            text = AddressUtils.getDisplayString(addressDetail),
                            font = TextSizeData(
                                weight = FontName.REGULAR,
                                size = VariationType.VARIATION_300
                            )
                        ),
                        textColorRes = R.color.sushi_grey_900,
                        textViewType = ZTextViewType.REGULAR_300
                    )
                )
            }

            itemBinding.progress.visibility = View.GONE

            itemBinding.edit.setIconData(
                ZIconData.create(
                    icon = ResourceUtils.getString(R.string.icon_font_3_dot_horizontal),
                    colorRes = R.color.sushi_green_700
                )
            )

            itemBinding.edit.roundedRectBgDrawableWithStrokeAndFeedback(
                backgroundColor = ResourceUtils.getColor(R.color.sushi_white),
                cornerRadius = ResourceUtils.getDimension(R.dimen.size_100),
                strokeColor = ResourceUtils.getColor(R.color.sushi_grey_300),
                rippleColor = ResourceUtils.getColor(R.color.sushi_grey_300)
            )

            itemBinding.btnShare.visibility = View.GONE

            itemBinding.bottomSeparator.visibleGoneIf(addressDetail.showBottomSeparator == true)
        }
    }

    private fun getDistance(): Pair<String, Double> {
        if (currentData == null) return Pair("", -1.0)

        val currentLat =
            PreferencesManager.get(CommonLib.SharedPrefsKeys.LATITUDE, "").toDoubleOrNull()
        val currentLon =
            PreferencesManager.get(CommonLib.SharedPrefsKeys.LONGITUDE, "").toDoubleOrNull()

        if (currentLat != null && currentLon != null && currentData?.lat != null && currentData?.lon != null) {
            val dist: Double = AddressUtils.distanceBetweenInKm(
                LatLng(currentLat, currentLon),
                LatLng(currentData?.lat ?: 0.0, currentData?.lon ?: 0.0)
            )

            return Pair(
                first = String.format(
                    ResourceUtils.getString(R.string.dist_km),
                    dist.toString()
                ), second = dist
            )
        }

        return Pair("", -1.0)
    }

    @SuppressLint("ResourceAsColor")
    private fun setClickListeners(addressDetail: Address) {
        itemBinding.edit.setOnClickListener { view ->
            val isAddressItem = addressDetail.id != 0
            val wrapper = ContextThemeWrapper(itemBinding.root.context, R.style.CustomPopupMenuBackground)
            val popupMenu = PopupMenu(wrapper, view, Gravity.END)
            popupMenu.inflate(R.menu.address_edit_options)
            popupMenu.setOnMenuItemClickListener { item ->
                val i = item.itemId
                if (i == R.id.action_edit) {
                    interaction?.onEditLocationClicked(addressDetail)
                } else if (i == R.id.action_delete) {
                    ZCustomDialog.Builder(view.context).setMessage(
                        if (isAddressItem)
                            ResourceUtils.getString(R.string.address_delete_ask) else ResourceUtils.getString(
                            R.string.location_delete_ask
                        )
                    )
                        .setPositiveButtonProperties(ResourceUtils.getString(R.string.yes), ResourceUtils.getColor(R.color.sushi_green_700))
                        .setNegativeButtonProperties(ResourceUtils.getString(R.string.no), ResourceUtils.getColor(R.color.sushi_green_700))
                        .setDialogClickListener(object : ZCustomDialog.DialogClickListener {
                            override fun onPositiveButtonClicked(zCustomDialog: ZCustomDialog) {
                                zCustomDialog.dismiss()
                                interaction?.onDeleteLocationClicked(addressDetail)
                            }

                            override fun onNegativeButtonClicked(zCustomDialog: ZCustomDialog) {
                                zCustomDialog.cancel()
                            }
                        }).show().setCancelable(true)
                }
                false
            }
            popupMenu.menu.findItem(R.id.action_delete).isVisible = addressDetail.id != PreferencesManager.getInt(CommonLib.SharedPrefsKeys.CURRENT_ADDRESS_ID, -1)
            popupMenu.show()
        }

        itemBinding.btnShare.setOnClickListener {
            interaction?.onShareAddressClicked(addressDetail)
        }

        itemBinding.root.setOnClickListener {
            interaction?.onAddressClick(addressDetail)
        }
    }
}