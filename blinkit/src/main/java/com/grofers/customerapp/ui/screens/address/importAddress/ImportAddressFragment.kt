package com.grofers.customerapp.ui.screens.address.importAddress

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.base.interaction.InteractionClickHandler
import com.blinkit.blinkitCommonsKit.base.viewmodel.factory.ViewModelProviderFactory
import com.blinkit.blinkitCommonsKit.models.CheckboxState
import com.blinkit.blinkitCommonsKit.models.CheckboxState.CHECKED
import com.blinkit.blinkitCommonsKit.models.CheckboxState.UNCHECKED
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.LoadingErrorState
import com.blinkit.blinkitCommonsKit.utils.extensions.showToast
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.BlinkitApplication
import com.grofers.customerapp.R
import com.grofers.customerapp.R.dimen
import com.grofers.customerapp.base.toolbar.BaseToolbarFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.databinding.FragmentImportAddressBinding
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter.LocationInteraction
import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource
import com.grofers.customerapp.utils.AddressUtils
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.ButtonSize
import com.zomato.ui.atomiclib.annotations.ButtonType
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.utils.rv.data.SpacingConfiguration
import com.zomato.ui.atomiclib.utils.rv.helper.SpacingConfigDecoration
import com.zomato.ui.atomiclib.utils.rv.helper.SpacingConfigDecoration.SpacingConfigurationProvider
import com.zomato.ui.atomiclib.utils.rv.helper.SpanLayoutConfigGridLayoutManager
import timber.log.Timber
import java.io.IOException

class ImportAddressFragment: BaseToolbarFragment<FragmentImportAddressBinding>(), LocationInteraction {

	private val viewModel: ImportAddressVM by lazy {
		val supplier: Supplier<ImportAddressVM> = Supplier<ImportAddressVM> {
			ImportAddressVM(ImportAddressRepo())
		}
		ViewModelProvider(
			requireActivity(), ViewModelProviderFactory(
				ImportAddressVM::class.java, supplier
			)
		)[ImportAddressVM::class.java]
	}

	override fun getInitialScreenTitle(): String {
		return ResourceUtils.getString(R.string.import_address_from_z)
	}

	override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FragmentImportAddressBinding
		get() = FragmentImportAddressBinding::inflate

	override fun setup() {
		setupRvView()
		setObservers()
		viewModel.fetchInitialData()
	}

	private fun setObservers() {
		viewModel.loadingErrorOverlayDataType.observe(viewLifecycleOwner) {
			binding.loadingErrorOverlay.apply {
				when (it.state) {
					LoadingErrorState.NONE -> {
						binding.rvView.visibility = View.VISIBLE
						binding.saveAddress.visibility = View.VISIBLE
						visibility = View.GONE
					}
					else -> {
						binding.rvView.visibility = View.GONE
						binding.saveAddress.visibility = View.GONE
						visibility = View.VISIBLE
					}
				}
				setData(it)
			}
		}

		viewModel.responseLd.observe(viewLifecycleOwner) {
			setButton(ButtonData().apply {
				text = getCtaText(it.addresses?.size ?: 0)
				type = ButtonType.SOLID
				size = ButtonSize.LARGE
				bgColor = ColorData(type = ColorName.GREY, tint = VariationType.VARIATION_300)
			})
			(binding.rvView.adapter as? LocationSearchAdapter)?.setItems(viewModel.applyTransformation(it))
		}

		viewModel.importAddressResponseLd.observe(viewLifecycleOwner) {
			if (it.success == false) {
				it.message?.let {
					BlinkitApplication.getApplicationContext().showToast(it)
				}
				activity?.finish()
			} else {
				activity?.setResult(Activity.RESULT_OK, Intent().apply {
					putExtras(Bundle().apply {
						val array = LongArray(it.addressIds.size)
						it.addressIds.forEachIndexed { index, value -> array[index] = value }
						putLongArray(CommonLib.BundleConstants.IMPORTED_ADDRESS_IDS, array)
					})
				})
				it.actions.forEach {
					(activity as? InteractionClickHandler)?.handleClickActionEvents(listOf(it))
				}
			}
		}

		viewModel.showSubmitLoaderLd.observe(viewLifecycleOwner) {
			if (it) {
				binding.saveAddress.isClickable = false
				binding.saveAddress.showLoader(true)
			} else {
				binding.saveAddress.isClickable = true
				binding.saveAddress.showLoader(false)
			}
		}

		viewModel.submitErrorThrowableLd.observe(viewLifecycleOwner) {
			Timber.e(it)
			when (it) {
				is IOException -> {
					BlinkitApplication
						.getApplicationContext()
						.showToast(ResourceUtils.getString(R.string.no_internet_subtitle))
				}
				else -> {
					BlinkitApplication
						.getApplicationContext()
						.showToast(ResourceUtils.getString(R.string.something_went_wrong_please_try_again))
				}
			}
			activity?.finish()
		}

		binding.saveAddress.setOnClickListener {
			if (viewModel.importedAddressesMapLd.value?.isNotEmpty() == true) {
				viewModel.submitImportedAddresses()
			} else {
				context?.showToast(ResourceUtils.getString(R.string.choose_import_addresses))
			}
		}

		viewModel.importedAddressesMapLd.observe(viewLifecycleOwner) {
			if (it.isEmpty()) {
				binding.saveAddress.button?.setButtonColorData(
					ColorData(
						type = ColorName.GREY, tint = VariationType.VARIATION_300
					)
				)
			} else {
				binding.saveAddress.button?.setButtonColorData(
					ColorData(
						type = ColorName.GREEN, tint = VariationType.VARIATION_700
					)
				)
			}
		}
	}

	private fun getCtaText(size: Int): String? {
		return if (size > 1) {
			ResourceUtils.getString(R.string.import_addresses)
		} else {
			ResourceUtils.getString(R.string.import_address)
		}
	}

	override fun onImportCheckboxClicked(newState: CheckboxState, currentData: Address?) {
		super.onImportCheckboxClicked(newState, currentData)
		currentData?.uiData?.formId?.let {
			when (newState) {
				CHECKED -> {
					viewModel.addAddressToMap(it)
				}
				UNCHECKED -> {
					viewModel.removeAddressFromMap(it)
				}
			}
		}
	}

	override fun onAddAddressClick() {
		super.onAddAddressClick()
		val location = LocationHelper.getPreviousLatLng()
		AddressUtils.openMapActivity(
			activity, Address(
				lat = location.latitude, lon = location.longitude
			), MapEntrySource.ADD_ADDRESS_WITHOUT_REFRESH, getString(R.string.add_address)
		)
		activity?.finish()
	}

	private fun setButton(buttonData: ButtonData) {
		binding.saveAddress.setButtonData(buttonData)
	}

	private fun setupRvView() {
		binding.rvView.let { rv ->
			rv.layoutManager = SpanLayoutConfigGridLayoutManager(context)
			rv.addItemDecoration(rvDecor)
			rv.adapter = LocationSearchAdapter(this)
		}
	}

	private val rvDecor = SpacingConfigDecoration(object: SpacingConfigurationProvider {
		override fun getSpacingConfiguration(
			position: Int, view: View, parent: RecyclerView
		): SpacingConfiguration {
			return object: SpacingConfiguration {
				override fun getTopSpacing(): Int {
					return if (position == 0) {
						ResourceUtils.getDimensionPixelOffset(dimen.sushi_spacing_base)
					} else 0
				}

				override fun getBottomSpacing(): Int {
					return ResourceUtils.getDimensionPixelOffset(dimen.sushi_spacing_base)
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

	override fun getBaseViewModel() = viewModel

	override fun getScreenVisitMode() = ScreenVisitTrackMode.MANUAL

	override fun getScreenEventName() = EventConstants.Name.IMPORT_ADDRESS_VISIT

	override fun getScreenType() = ScreenType.ImportAddress

	companion object {

		const val IMPORT_ADDRESS_FRAGMENT = "import_address_fragment"

		fun getInstance(): ImportAddressFragment {
			return ImportAddressFragment()
		}
	}
}
