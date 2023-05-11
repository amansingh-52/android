package com.grofers.customerapp.ui.screens.address.common.viewHolders

import android.annotation.SuppressLint
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.PopupMenu
import androidx.appcompat.view.ContextThemeWrapper
import androidx.core.view.setPadding
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.google.android.gms.maps.model.LatLng
import com.grofers.customerapp.R
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.databinding.ItemLocationItemBinding
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.utils.AddressUtils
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
): ItemViewModel<Address?>() {

	private var currentData: Address? = null
	private val MIN_DISTANCE_THRESHOLD = 0.1 // in kms
	fun getData(): Address? = currentData

	override fun setItem(item_T: Address?) {
		currentData = item_T

		currentData?.let { addressDetail ->
			setClickListeners(addressDetail)

			itemBinding.delivers.setTextData(
				ZTextData.create(
					textData = TextData(
						text = addressDetail.addressTag, font = TextSizeData(
							weight = FontName.SEMI_BOLD, size = VariationType.VARIATION_200
						)
					), textColorRes = R.color.sushi_blue_200, textViewType = ZTextViewType.SEMIBOLD_200
				)
			)

			if (addressDetail.showBackground == true) {
				itemBinding.root.setPadding(ResourceUtils.getDimensionPixelSize(R.dimen.dimen_12))
				itemBinding.root.background = ResourceUtils.getDrawable(R.drawable.qd_white_rounded_12dp)
			}

			itemBinding.image.setImageDrawable(
				ResourceUtils.getDrawable(
					AddressAndLocationHelper.getAddressLabelImage(
						addressDetail.labelId
					)
				)
			)

			if (addressDetail.showDistance) {
				itemBinding.distanceInfo.visibility = View.VISIBLE
				itemBinding.distanceInfo.text = getDistance().first
			} else {
				itemBinding.distanceInfo.visibility = View.GONE
			}

			itemBinding.locationTitle.setTextData(
				ZTextData.create(
					textData = TextData(
						text = addressDetail.label?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
						font = TextSizeData(
							weight = FontName.SEMI_BOLD, size = VariationType.VARIATION_400
						)
					), textColorRes = R.color.sushi_black, textViewType = ZTextViewType.SEMIBOLD_400
				)
			)

			if (addressDetail.label.isNullOrEmpty()) {
				itemBinding.locationSubtitle.setTextData(
					ZTextData.create(
						textData = TextData(
							text = AddressUtils.getDisplayString(addressDetail), font = TextSizeData(
								weight = FontName.REGULAR, size = VariationType.VARIATION_300
							), maxLines = 3
						), textColorRes = R.color.sushi_black, textViewType = ZTextViewType.REGULAR_300
					)
				)
			} else {
				itemBinding.locationSubtitle.setTextData(
					ZTextData.create(
						textData = TextData(
							text = AddressUtils.getDisplayString(addressDetail), font = TextSizeData(
								weight = FontName.REGULAR, size = VariationType.VARIATION_200
							), maxLines = 3
						), textColorRes = R.color.sushi_grey_900, textViewType = ZTextViewType.REGULAR_200
					)
				)
			}

			itemBinding.progress.visibility = View.GONE

			itemBinding.edit.setIconData(
				ZIconData.create(
					icon = ResourceUtils.getString(R.string.icon_font_3_dot_vertical), colorRes = R.color.sushi_grey_500
				)
			)

			itemBinding.btnShare.visibility = View.GONE
		}
	}

	private fun getDistance(): Pair<String, Double> {
		if (currentData == null) return Pair("", -1.0)

		val currentLat = LocationHelper.getCurrentLat().toDoubleOrNull()
		val currentLon = LocationHelper.getCurrentLong().toDoubleOrNull()

		if (currentLat != null && currentLon != null && currentData?.lat != null && currentData?.lon != null) {
			val dist: Double = AddressUtils.distanceBetweenInKm(
				LatLng(currentLat, currentLon), LatLng(currentData?.lat ?: 0.0, currentData?.lon ?: 0.0)
			)

			return if (dist >= MIN_DISTANCE_THRESHOLD) {
				Pair(
					first = String.format(
						ResourceUtils.getString(R.string.dist_km), dist.toString()
					), second = dist
				)
			} else {
				Pair(ResourceUtils.getString(R.string.current_location_text), dist)
			}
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
						if (isAddressItem) ResourceUtils.getString(R.string.address_delete_ask) else ResourceUtils.getString(
							R.string.location_delete_ask
						)
					).setPositiveButtonProperties(
						ResourceUtils.getString(R.string.yes), ResourceUtils.getColor(R.color.sushi_green_700)
					).setNegativeButtonProperties(
						ResourceUtils.getString(R.string.no), ResourceUtils.getColor(R.color.sushi_green_700)
					).setDialogClickListener(object: ZCustomDialog.DialogClickListener {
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
			popupMenu.menu.findItem(R.id.action_delete).isVisible =
				addressDetail.id != LocationHelper.getCurrentAddressId()
			popupMenu.show()
		}

		itemBinding.btnShare.setOnClickListener {
			interaction?.onShareAddressClicked(addressDetail)
		}

		itemBinding.root.setOnTouchListener { v, event ->
			if (v == null) true
			when (event.action) {

				MotionEvent.ACTION_DOWN -> animateFadeOut()
				MotionEvent.ACTION_UP -> {
					animateFadeIn()
					v.performClick()
				}
				MotionEvent.ACTION_MOVE, MotionEvent.ACTION_CANCEL -> animateFadeIn()
			}
			true
		}

		itemBinding.root.setOnClickListener {
			interaction?.onAddressClick(addressDetail)
		}
	}

	private fun animateFadeOut() {
		itemBinding.root.alpha = 0.7f
	}

	private fun animateFadeIn() {
		itemBinding.root.alpha = 1.0f
	}
}
