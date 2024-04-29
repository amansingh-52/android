package com.grofers.customerapp.ui.screens.address.common.itemViewModels

import android.annotation.SuppressLint
import android.graphics.drawable.GradientDrawable
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.MenuItem
import android.view.View
import android.widget.PopupMenu
import androidx.core.view.setPadding
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.UpdateLoaderButtonData
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.base.data.AddressTooltipType.INVALID
import com.blinkit.blinkitCommonsKit.base.data.AddressTooltipType.SHARE
import com.blinkit.blinkitCommonsKit.ui.animation.AnimationType
import com.blinkit.blinkitCommonsKit.ui.animation.common.animateSlideOutHeight
import com.blinkit.blinkitCommonsKit.utils.extensions.getAnimationStateListenerV2
import com.blinkit.blinkitCommonsKit.utils.extensions.increaseHitArea
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.blinkit.blinkitCommonsKit.utils.extensions.setCircleShape
import com.blinkit.blinkitCommonsKit.utils.extensions.setClickability
import com.blinkit.blinkitCommonsKit.utils.extensions.setVerticalBias
import com.grofers.customerapp.R
import com.grofers.customerapp.R.string
import com.grofers.customerapp.R.style
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.databinding.AddressTooltipLayoutBinding
import com.grofers.customerapp.databinding.ItemLocationItemBinding
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.utils.AddressUtils
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.CornerRadiusData
import com.zomato.ui.atomiclib.data.GradientColorData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.image.ZImageData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.snippets.dialog.ZCustomDialog
import com.zomato.ui.atomiclib.utils.getCornerArray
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
import payments.zomato.paymentkit.ui.setVisibility
import java.util.*

/**
 * Created by Himanshu Yadav
 */

class LocationDetailVM(
	private val itemBinding: ItemLocationItemBinding,
	private val interaction: LocationSearchAdapter.LocationInteraction?
): ItemViewModel<Address?>() {

	private var currentData: Address? = null
	private val maxAnimCount = 4
	private val animationDelay = 250L
	private val strokeWidth = 2
	private var tooltipLayoutBinding: AddressTooltipLayoutBinding? = null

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
					AnimationType.SCALE_EFFECT.getAnimationStateListenerV2(itemBinding.root.context)
			} else {
				itemBinding.root.stateListAnimator = null
			}

			setImage()
			if (addressDetail.uiData?.showBorderAnimation == true) {
				setBorderColorAnimation()
			}
			if (addressDetail.uiData?.hideAllIcons == true) {
				hideAllIcons()
			} else {
				setIcons()
			}
			updateTitleLabel(addressDetail)
			setClickability()
			setTitle(addressDetail)
			setSubtitle(addressDetail)
			setTooltip(addressDetail)
		}
	}

	private fun setClickability() {
		currentData?.uiData?.tooltipType?.takeIf { it == INVALID }?.let {
			itemBinding.root.setClickability(false)
		} ?: kotlin.run {
			itemBinding.root.setClickability(true)
		}
	}

	private fun setTitle(addressDetail: Address) {
		itemBinding.locationTitle.setTextData(
			TextData(
				text = addressDetail.label?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
				font = TextSizeData(
					weight = FontName.SEMI_BOLD, size = VariationType.VARIATION_400
				),
				color = when (addressDetail.uiData?.tooltipType) {
					INVALID -> ColorData(ColorName.GREY, VariationType.VARIATION_600)
					else -> ColorData(ColorName.BLACK, VariationType.VARIATION_900)
				}
			)
		)
	}

	private fun setTooltip(addressDetail: Address) {
		addressDetail.uiData?.tooltipType?.let {
			showTooltip()
		} ?: kotlin.run {
			tooltipLayoutBinding?.root?.setVisibility(false)
		}
	}

	private fun setSubtitle(addressDetail: Address) {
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
	}

	private fun hideAllIcons() {
		itemBinding.firstIcon.setVisibility(false)
		itemBinding.secondIcon.setVisibility(false)
		itemBinding.rightIcon.setVisibility(false)
	}

	private fun setIcons() {
		currentData?.uiData?.takeIf { it.isShareAddressEnabled == true }?.let {
			when (it.tooltipType) {
				INVALID -> {
					itemBinding.firstIcon.setVisibility(false)
					itemBinding.secondIcon.setVisibility(false)
					itemBinding.rightIcon.setVisibility(false)
				}
				else -> {
					itemBinding.firstIcon.apply {
						setVisibility(true)
						this.setCircleShape(
							ResourceUtils.getColor(R.color.white),
							ResourceUtils.getDimension(R.dimen.dimen_0),
							ResourceUtils.getDimensionPixelSize(R.dimen.dimen_point_five),
							ResourceUtils.getColor(R.color.sushi_grey_300),
						)
						increaseHitArea(6f)
						contentDescription = ResourceUtils.getString(string.more_options)
					}
					itemBinding.secondIconContainer.apply {
						setVisibility(true)
						this.setCircleShape(
							ResourceUtils.getColor(R.color.white),
							ResourceUtils.getDimension(R.dimen.dimen_0),
							ResourceUtils.getDimensionPixelSize(R.dimen.dimen_point_five),
							ResourceUtils.getColor(R.color.sushi_grey_300),
						)
						itemBinding.secondIcon.setIconData(
							IconData(
								_code = ResourceUtils.getString(R.string.ic_code_share),
								fontSize = VariationType.VARIATION_300,
							)
						).apply {
							contentDescription = ResourceUtils.getString(string.share_address)
						}
						increaseHitArea(6f)
					}
					itemBinding.rightIcon.setVisibility(false)
				}
			}
		} ?: kotlin.run {
			itemBinding.firstIcon.setVisibility(false)
			itemBinding.secondIconContainer.setVisibility(false)
			itemBinding.rightIcon.setVisibility(true)
		}
	}

	fun updateShareLoaderState(data: UpdateLoaderButtonData) {
		itemBinding.secondIconProgress.setVisibility(data.showLoader)
		itemBinding.secondIcon.setVisibility(data.showLoader?.not())
	}

	private fun setImage() {
		itemBinding.image.setVerticalBias(
			if (currentData?.uiData?.isShareAddressEnabled == true) {
				0f
			} else {
				0.5f
			}
		)
		currentData?.uiData?.leftImage?.let {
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
				), cornerRadius = ResourceUtils.getDimension(R.dimen.size_12)
			)
		}
	}

	private fun showTooltip() {
		tooltipLayoutBinding?.root?.also {
			setTooltipText()
		} ?: kotlin.run {
			itemBinding.viewStubBottomContainer.inflate()
		}
		tooltipLayoutBinding?.root?.setVisibility(true)
	}

	private fun setInvalidAddressTooltip(address: Address) {
		val binding = tooltipLayoutBinding ?: return
		binding.triangle.apply {
			itemBinding.locationTitle.post {
				translationX = itemBinding.locationTitle.x
			}
			background = ResourceUtils.getDrawable(R.color.sushi_red_050)
		}
		binding.bottomContainerBg.apply {
			setPartiallyRoundedRectangleBackgroundDrawable(
				ResourceUtils.getColor(R.color.sushi_red_050), getCornerArray(
					CornerRadiusData(
						isRounded = true
					), ResourceUtils.getDimension(R.dimen.size_12)
				)
			)
		}
		binding.bottomContainerText.setTextColor(ResourceUtils.getColor(R.color.sushi_red_500))
		binding.root.setOnClickListener {
			interaction?.onEditLocationClicked(address)
		}
		binding.leftIcon.setVisibility(false)
		binding.rightIcon.setVisibility(false)
		binding.bottomContainerButton.setVisibility(true)
	}

	private fun setShareAddressTooltip() {
		val binding = tooltipLayoutBinding ?: return
		binding.triangle.apply {
			itemBinding.secondIconContainer.post {
				translationX = itemBinding.secondIconContainer.x - itemBinding.secondIcon.x
			}
			background = ResourceUtils.getDrawable(R.color.sushi_cider_100)
		}
		binding.bottomContainerBg.apply {
			setPartiallyRoundedRectangleBackgroundDrawable(
				ResourceUtils.getColor(R.color.sushi_cider_100), getCornerArray(
					CornerRadiusData(
						isRounded = true
					), ResourceUtils.getDimension(R.dimen.size_12)
				)
			)
		}
		binding.bottomContainerText.setTextColor(ResourceUtils.getColor(R.color.sushi_cider_700))
		binding.leftIcon.apply {
			this.setCircleShape(
				ResourceUtils.getColor(R.color.white), ResourceUtils.getDimension(R.dimen.dimen_0)
			)
			setIconData(
				IconData(
					_code = ResourceUtils.getString(R.string.ic_code_share), fontSize = VariationType.VARIATION_400
				)
			)
		}
		binding.rightIcon.apply {
			setIconData(
				IconData(
					_code = ResourceUtils.getString(R.string.ic_code_cross_circle_fill),
					fontSize = VariationType.VARIATION_600
				)
			)
			setOnClickListener {
				tooltipLayoutBinding?.root?.animateSlideOutHeight(200)
				interaction?.onTooltipRightIconClicked()
			}
			contentDescription = ResourceUtils.getString(R.string.qd_drawer_close)
		}
		binding.bottomContainerButton.setVisibility(false)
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
		itemBinding.firstIcon.setOnClickListener {
			onEditClicked(it)
		}

		itemBinding.rightIcon.setOnClickListener {
			onEditClicked(it)
		}

		itemBinding.root.setOnClickListener {
			currentData?.takeIf { it.uiData?.tooltipType == INVALID }?.let {
				return@setOnClickListener
			} ?: kotlin.run {
				interaction?.onAddressClick(currentData)
			}
		}

		itemBinding.secondIconContainer.setOnClickListener {
			currentData?.let {
				interaction?.onShareAddressClicked(it)
			}
		}

		itemBinding.viewStubBottomContainer.setOnInflateListener { _, inflated ->
			tooltipLayoutBinding = AddressTooltipLayoutBinding.bind(inflated)
			setTooltipText()
			currentData?.let { address ->
				when (address.uiData?.tooltipType) {
					SHARE -> {
						setShareAddressTooltip()
					}
					INVALID -> {
						setInvalidAddressTooltip(address)
					}
					else -> {}
				}
			}
		}
	}

	private fun setTooltipText() {
		val binding = tooltipLayoutBinding ?: return
		binding.bottomContainerText.text = when (currentData?.uiData?.tooltipType) {
			SHARE -> ResourceUtils.getString(R.string.share_address_tooltip_text)
			INVALID -> currentData?.uiData?.cancellationWarningText
			else -> ""
		}
	}

	private fun onEditClicked(view: View) {
		PopupMenu(
			ContextThemeWrapper(itemBinding.root.context, style.CustomPopupMenuBackground), view, Gravity.START
		).apply {
			inflate(R.menu.address_edit_options)
			setOnMenuItemClickListener { item ->
				getMenuItemsClickListener(item, view)
				false
			}
			menu.findItem(R.id.action_delete).isVisible = currentData?.id != LocationHelper.getCurrentAddressId()
			show()
		}
	}

	private fun getMenuItemsClickListener(item: MenuItem, view: View) {
		val isAddressItem = currentData?.id?.let { it > 0 } ?: false
		when (item.itemId) {
			R.id.action_edit -> {
				safeLet(currentData, interaction) { data, handler ->
					handler.onEditLocationClicked(data)
				}
			}
			R.id.action_delete -> {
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
			else -> {}
		}
	}
}
