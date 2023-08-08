package com.grofers.customerapp.ui.screens.address.invalidaddress

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.base.interaction.constants.BlinkitInteractionSources
import com.blinkit.blinkitCommonsKit.base.rv.RendererListHelper
import com.blinkit.blinkitCommonsKit.ui.customviews.adapter.BlinkitUniversalAdapter
import com.blinkit.blinkitCommonsKit.ui.interaction.BlinkitSnippetInteractionProvider
import com.blinkit.blinkitCommonsKit.ui.snippets.type6.CrystalSnippetDataType6
import com.blinkit.blinkitCommonsKit.utils.address.constants.AddressSelectionType
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.R
import com.grofers.customerapp.R.dimen
import com.grofers.customerapp.base.BaseBottomSheetFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.CommonLib.BundleConstants
import com.grofers.customerapp.databinding.InvalidAddressBottomSheetBinding
import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource
import com.grofers.customerapp.utils.AddressUtils
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.utils.rv.data.SpacingConfiguration
import com.zomato.ui.atomiclib.utils.rv.helper.SpacingConfigDecoration
import com.zomato.ui.atomiclib.utils.rv.helper.SpacingConfigDecoration.SpacingConfigurationProvider
import com.zomato.ui.atomiclib.utils.setRoundedShape

class InvalidAddressBottomSheet: BaseBottomSheetFragment<InvalidAddressBottomSheetBinding>() {

	override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> InvalidAddressBottomSheetBinding
		get() = InvalidAddressBottomSheetBinding::inflate

	private var _curAddress: Address? = null

	override fun afterViewCreated() {
		super.afterViewCreated()
		unpackArguments()
		setupRvView()
		setClickListeners()
	}

	override fun modifyBottomSheetBehaviour(mBehavior: BottomSheetBehavior<View>) {
		super.modifyBottomSheetBehaviour(mBehavior)
		mBehavior.isDraggable = false
	}

	private fun setClickListeners() {
		binding.crossButton.root.setOnClickListener {
			dismiss()
		}
	}

	private fun unpackArguments() {
		(arguments?.getSerializable(BundleConstants.ADDRESS) as? Address)?.let { address ->
			_curAddress = address
		}
	}

	override fun getPeekHeight(): Int {
		return (CommonLib.getScreenHeight(context) * HEIGHT_FACTOR).toInt()
	}

	override fun getTheme(): Int {
		return R.style.CustomBottomSheetThemeColor600
	}

	private fun setupRvView() {
		binding.rvView.let { rv ->
			rv.layoutManager = object : LinearLayoutManager(context) {
				override fun canScrollVertically(): Boolean {
					return false
				}
			}
			rv.addItemDecoration(rvSpacingDecor)
			rv.adapter = BlinkitUniversalAdapter(RendererListHelper.getCommonVerticalRendererList(object:
				BlinkitSnippetInteractionProvider(BlinkitInteractionSources.INVALID_ADDRESS) {
				override fun onFooterButtonClicked(data: CrystalSnippetDataType6?) {
					AddressUtils.openMapActivity(
						context, _curAddress, MapEntrySource.EDIT_ADDRESS_WITH_REFRESH, ResourceUtils.getString(R.string.edit_address_title)
					)
				}
			})).apply {
				_curAddress?.let {
					setItems(InvalidAddressTransformer().getTransformedData(it))
				}
			}
		}
		binding.rvView.setRoundedShape(
			ResourceUtils.getColor(R.color.sushi_red_100),
			ResourceUtils.getDimension(dimen.dimen_12),
			ResourceUtils.getDimension(dimen.dimen_12)
		)
	}

	private val rvSpacingDecor = SpacingConfigDecoration(object: SpacingConfigurationProvider {
		override fun getSpacingConfiguration(
			position: Int, view: View, parent: RecyclerView
		): SpacingConfiguration {
			return object: SpacingConfiguration {
				override fun getTopSpacing(): Int {
					return if (position == 0) {
						ResourceUtils.getDimensionPixelOffset(dimen.sushi_spacing_loose)
					} else ResourceUtils.getDimensionPixelOffset(dimen.sushi_spacing_extra)
				}

				override fun getBottomSpacing(): Int {
					return if (position != 0) {
						ResourceUtils.getDimensionPixelOffset(dimen.sushi_spacing_loose)
					} else 0
				}

				override fun getLeftSpacing(): Int {
					return ResourceUtils.getDimensionPixelOffset(dimen.sushi_spacing_base)
				}

				override fun getRightSpacing(): Int {
					return ResourceUtils.getDimensionPixelOffset(dimen.sushi_spacing_base)
				}
			}
		}
	})

	override fun getBaseViewModel() = null

	override fun getScreenVisitMode() = ScreenVisitTrackMode.AUTO

	override fun getScreenEventName() = ScreenEventName.InvalidAddressBottomSheet.event

	override fun getScreenType() = ScreenType.InvalidAddress

	override fun onDismiss(dialog: DialogInterface) {
		super.onDismiss(dialog)
		context?.let {
			AddressUtils.openSearchAddressScreenFromDeeplink(it, AddressSelectionType.SOURCE_INVALID_ADDRESS)
		}
	}

	companion object {

		private const val HEIGHT_FACTOR = 0.5

		fun newInstance(address: Address) = InvalidAddressBottomSheet().apply {
			arguments = Bundle().apply {
				putSerializable(BundleConstants.ADDRESS, address)
			}
		}
	}
}
