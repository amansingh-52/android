package com.grofers.customerapp.ui.screens.address.common.viewHolders

import android.annotation.SuppressLint
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.PopupMenu
import androidx.appcompat.view.ContextThemeWrapper
import androidx.core.view.setPadding
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.models.CheckboxState.CHECKED
import com.blinkit.blinkitCommonsKit.models.CheckboxState.UNCHECKED
import com.blinkit.blinkitCommonsKit.ui.animation.AnimationType
import com.blinkit.blinkitCommonsKit.utils.extensions.getAnimationStateListener
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.blinkit.blinkitCommonsKit.utils.extensions.setClickability
import com.grofers.customerapp.R
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.databinding.AddressWarningLayoutBinding
import com.grofers.customerapp.databinding.ItemLocationItemBinding
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.utils.AddressUtils
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.GradientColorData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.image.ZImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.snippets.dialog.ZCustomDialog
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel
import com.zomato.ui.atomiclib.utils.setIconData
import com.zomato.ui.atomiclib.utils.setImageData
import com.zomato.ui.atomiclib.utils.setPartiallyRoundedRectangleBackgroundDrawable
import com.zomato.ui.atomiclib.utils.setRoundedShape
import com.zomato.ui.atomiclib.utils.setTextData
import com.zomato.ui.lib.utils.setRoundedRectangleBackgroundDrawable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import payments.zomato.setVisibility
import java.util.*

/**
 * Created by Himanshu Yadav
 */

class LocationDetailVH(
	private val itemBinding: ItemLocationItemBinding,
	private val interaction: LocationSearchAdapter.LocationInteraction?
): ItemViewModel<Address?>() {

	private var currentData: Address? = null
	private val maxAnimCount = 4
	private val animationDelay = 250L
	private val strokeWidth = 2
	private val INVALID_KEY = "is_invalid"
	private var warningLayoutBinding: AddressWarningLayoutBinding? = null

	init {
		setListeners()
	}

	override fun setItem(item_T: Address?) {
		item_T ?: return
		currentData = item_T

		currentData?.let { addressDetail ->

			if (addressDetail.showBackground == true) {
				itemBinding.root.setPadding(ResourceUtils.getDimensionPixelSize(R.dimen.dimen_12))
				itemBinding.root.background = ResourceUtils.getDrawable(R.drawable.qd_white_rounded_12dp)
			}

			if (addressDetail.uiData?.animateOnTouch == true) {
				itemBinding.root.stateListAnimator =
					AnimationType.ALPHA_EFFECT.getAnimationStateListener(itemBinding.root.context)
			} else {
				itemBinding.root.stateListAnimator = null
			}

			val cornerRadius = ResourceUtils.getDimension(R.dimen.size_12)
			addressDetail.uiData?.leftImage?.let {
				itemBinding.image.setImageData(
					ZImageData.create(
						ImageData(url = it)
					)
				)
				itemBinding.image.setRoundedRectangleBackgroundDrawable(
					gradientColorData = GradientColorData(
						colors = listOf(
							ColorData(type = ColorName.WHITE, tint = VariationType.VARIATION_900)
						)
					), cornerRadius = cornerRadius
				)
			}
			if (addressDetail.uiData?.showBorderAnimation == true) {
				setBorderColorAnimation()
			}

			updateTitleLabel(addressDetail)

			val titleData = TextData(
				text = addressDetail.label?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
				font = TextSizeData(
					weight = FontName.SEMI_BOLD, size = VariationType.VARIATION_400
				)
			)

			if (isInvalid(addressDetail)) {
				showWarningTooltip(addressDetail)
				titleData.color = ColorData(ColorName.GREY, VariationType.VARIATION_600)
				itemBinding.root.setClickability(false)
			} else {
				titleData.color = ColorData(ColorName.BLACK, VariationType.VARIATION_900)
				warningLayoutBinding?.root?.setVisibility(false)
				itemBinding.root.setClickability(true)
			}

			itemBinding.locationTitle.setTextData(titleData)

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

			addressDetail.uiData?.checkboxState?.let {
				itemBinding.edit.visibility = View.GONE
				itemBinding.checkBox.visibility = View.VISIBLE
				when (it) {
					CHECKED.name -> itemBinding.checkBox.isChecked = true
					UNCHECKED.name -> itemBinding.checkBox.isChecked = false
				}
			} ?: kotlin.run {
				itemBinding.checkBox.visibility = View.GONE
				itemBinding.edit.visibility = View.VISIBLE
				itemBinding.edit.setIconData(
					ZIconData.create(
						icon = ResourceUtils.getString(R.string.icon_font_3_dot_vertical),
						colorRes = R.color.sushi_grey_500
					)
				)
			}
		}
	}

	private fun showWarningTooltip(addressDetail: Address) {
		warningLayoutBinding?.root?.also {
			warningLayoutBinding?.bottomContainerText?.text = addressDetail.uiData?.cancellationWarningText
		} ?: kotlin.run {
			val view = itemBinding.viewStubBottomContainer.inflate()
			val radius = ResourceUtils.getDimension(R.dimen.size_8)
			warningLayoutBinding?.bottomContainerBg?.apply {
				setPartiallyRoundedRectangleBackgroundDrawable(
					ResourceUtils.getColor(R.color.sushi_red_100),
					floatArrayOf(radius, radius, radius, radius, radius, radius, radius, radius)
				)
			}
			view.apply {
				setOnClickListener {
					interaction?.onEditLocationClicked(addressDetail)
				}
			}
		}
		warningLayoutBinding?.root?.setVisibility(true)
	}

	private fun updateTitleLabel(addressDetail: Address) {
		addressDetail.uiData?.cancellationWarningText?.let {
			itemBinding.titleLabel.setTextData(
				textData = TextData(
					text = ResourceUtils.getString(R.string.inactive),
					color = ColorData(ColorName.GREY, VariationType.VARIATION_500),
					font = TextSizeData(FontName.BOLD, VariationType.VARIATION_50)
				)
			)
			itemBinding.titleLabel.setPadding(
				ResourceUtils.getDimensionPixelSize(R.dimen.dimen_4),
				ResourceUtils.getDimensionPixelSize(R.dimen.dimen_4),
				ResourceUtils.getDimensionPixelSize(R.dimen.dimen_4),
				ResourceUtils.getDimensionPixelSize(R.dimen.dimen_4)
			)
			itemBinding.titleLabel.setRoundedShape(
				ResourceUtils.getColor(R.color.sushi_grey_200),
				ResourceUtils.getDimension(R.dimen.dimen_4),
				ResourceUtils.getDimension(R.dimen.dimen_4)
			)
		} ?: addressDetail.uiData?.distance?.let {
			itemBinding.titleLabel.setTextData(
				textData = TextData(
					text = it,
					color = ColorData(ColorName.TEAL, VariationType.VARIATION_600),
					font = TextSizeData(FontName.MEDIUM, VariationType.VARIATION_100)
				)
			)
			itemBinding.titleLabel.setPadding(0, ResourceUtils.getDimensionPixelSize(R.dimen.dimen_4), 0, 0)
			itemBinding.titleLabel.background = null
		} ?: kotlin.run {
			itemBinding.titleLabel.visibility = View.GONE
		}
	}

	private fun setBorderColorAnimation() {
		(itemBinding.image.background as? GradientDrawable)?.let {
			CoroutineScope(Dispatchers.Main).launch {
				for (i in 0 until maxAnimCount) {
					delay(animationDelay)
					it.setStroke(strokeWidth, ResourceUtils.getColor(R.color.red))
					delay(animationDelay)
					it.setStroke(strokeWidth, ResourceUtils.getColor(R.color.white))
				}
				currentData?.uiData?.showBorderAnimation = false
			}
		}
	}

	@SuppressLint("ResourceAsColor")
	private fun setListeners() {
		itemBinding.edit.setOnClickListener { view ->
			val isAddressItem = currentData?.id != 0
			val wrapper = ContextThemeWrapper(itemBinding.root.context, R.style.CustomPopupMenuBackground)
			val popupMenu = PopupMenu(wrapper, view, Gravity.END)
			popupMenu.inflate(R.menu.address_edit_options)
			popupMenu.setOnMenuItemClickListener { item ->
				val i = item.itemId
				if (i == R.id.action_edit) {
					safeLet(currentData, interaction) { data, handler ->
						handler.onEditLocationClicked(data)
					}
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
							safeLet(currentData, interaction) { data, handler ->
								handler.onDeleteLocationClicked(data)
							}
						}

						override fun onNegativeButtonClicked(zCustomDialog: ZCustomDialog) {
							zCustomDialog.cancel()
						}
					}).show().setCancelable(true)
				}
				false
			}
			popupMenu.menu.findItem(R.id.action_delete).isVisible =
				currentData?.id != LocationHelper.getCurrentAddressId()
			popupMenu.show()
		}

		itemBinding.root.setOnClickListener {
			currentData?.uiData?.checkboxState?.let {
				itemBinding.checkBox.performClick()
			} ?: currentData?.takeIf { isInvalid(it) }?.let {
				return@setOnClickListener
			} ?: kotlin.run {
				safeLet(currentData, interaction) { data, handler ->
					handler.onAddressClick(data)
				}
			}
		}

		itemBinding.checkBox.setOnClickListener {
			currentData?.uiData?.checkboxState?.let {
				when (it) {
					CHECKED.name -> {
						interaction?.onImportCheckboxClicked(UNCHECKED, currentData)
						currentData?.uiData?.checkboxState = UNCHECKED.name
					}
					UNCHECKED.name -> {
						interaction?.onImportCheckboxClicked(CHECKED, currentData)
						currentData?.uiData?.checkboxState = CHECKED.name
					}
				}
			}
		}

		itemBinding.viewStubBottomContainer.setOnInflateListener { _, inflated ->
			warningLayoutBinding = AddressWarningLayoutBinding.bind(inflated)
			warningLayoutBinding?.bottomContainerText?.text = currentData?.uiData?.cancellationWarningText
		}
	}

	private fun isInvalid(addressDetail: Address): Boolean {
		return addressDetail.addressMeta?.get(INVALID_KEY) == true
	}
}
