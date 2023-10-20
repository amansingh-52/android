package com.grofers.customerapp.ui.screens.address.common.itemViewModels

import androidx.core.view.doOnAttach
import androidx.core.view.setPadding
import com.blinkit.blinkitCommonsKit.databinding.QdLayoutCrystalSnippetV2Type1Binding
import com.blinkit.blinkitCommonsKit.ui.animation.AnimationType
import com.blinkit.blinkitCommonsKit.utils.extensions.getAnimationStateListener
import com.blinkit.blinkitCommonsKit.utils.extensions.visibleIf
import com.grofers.customerapp.R
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter.LocationInteraction
import com.grofers.customerapp.ui.screens.address.common.models.ImportAddressBannerData
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.init.AtomicUiKit
import com.zomato.ui.atomiclib.utils.rv.ItemViewModel
import com.zomato.ui.atomiclib.utils.setImageData
import com.zomato.ui.atomiclib.utils.setMargin
import com.zomato.ui.atomiclib.utils.setPartiallyRoundedRectangleBackgroundDrawable
import com.zomato.ui.atomiclib.utils.setTextData
import payments.zomato.setVisibility

class ImportAddressBannerVM(
	private val binding: QdLayoutCrystalSnippetV2Type1Binding, interactionListener: LocationInteraction?
): ItemViewModel<ImportAddressBannerData?>() {

	init {
		binding.root.setOnClickListener {
			interactionListener?.onImportAddressClicked()
			AtomicUiKit.uiDataTrackerProvider?.trackSnippetClicked(currentData)
		}
		binding.rightButton.setOnClickListener {
			binding.root.performClick()
		}
		binding.root.setPadding(ResourceUtils.getDimensionPixelSize(R.dimen.size_12))
		binding.root.stateListAnimator = AnimationType.SCALE_EFFECT.getAnimationStateListener(binding.root.context)
		binding.root.doOnAttach {
			if (currentData?.isTracked == false) {
				AtomicUiKit.uiDataTrackerProvider?.trackSnippetImpression(currentData)
				currentData?.isTracked = true
			}
		}
	}

	private var currentData: ImportAddressBannerData? = null

	override fun setItem(data: ImportAddressBannerData?) {
		data ?: return
		currentData = data
		binding.title.setTextData(ZTextData.create(textData = data.title, textViewType = ZTextViewType.SEMIBOLD_300))
		binding.subtitle1.setVisibility(false)
		binding.subtitle2.setTextData(
			ZTextData.create(
				textData = data.subtitle, textViewType = ZTextViewType.REGULAR_100
			)
		)
		binding.footerData.setVisibility(false)
		val cornerRadius = ResourceUtils.getDimension(R.dimen.dimen_12)
		binding.root.setPartiallyRoundedRectangleBackgroundDrawable(
			ResourceUtils.getColor(data.bgColorRes ?: R.color.white), floatArrayOf(
				cornerRadius,
				cornerRadius,
				cornerRadius,
				cornerRadius,
				cornerRadius,
				cornerRadius,
				cornerRadius,
				cornerRadius
			)
		)
		binding.image.setImageData(data.image)
		binding.rightButton.visibleIf(data.button != null)
		data.button?.let {
			binding.rightButton.setMargin(R.dimen.dimen_0, R.dimen.dimen_0, R.dimen.dimen_0, R.dimen.dimen_0)
			binding.rightButton.setButtonData(data.button)
		}
	}
}
