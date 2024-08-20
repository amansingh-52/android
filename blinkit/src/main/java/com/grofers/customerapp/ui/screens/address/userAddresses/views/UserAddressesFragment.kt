package com.grofers.customerapp.ui.screens.address.userAddresses.views

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.UpdateLoaderButtonData
import com.blinkit.blinkitCommonsKit.base.action.interfaces.GenericActionsCallback
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.models.address.MapEntrySource.ADD_ADDRESS_WITH_REFRESH
import com.blinkit.blinkitCommonsKit.tracking.Constants
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.LoadingErrorState
import com.blinkit.blinkitCommonsKit.utils.extensions.getNotEmpty
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.R
import com.grofers.customerapp.R.string
import com.grofers.customerapp.base.toolbar.BaseToolbarFragment
import com.grofers.customerapp.common.DisabledAnimationLinearLayoutManager
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.databinding.FragmentUserAddressesBinding
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlayType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.ProgressBarSizeType
import com.grofers.customerapp.ui.nitroerroroverlay.models.NitroOverlayData
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.grofers.customerapp.ui.screens.address.common.LocationRepo
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.importAddress.IImportAddressCallback
import com.grofers.customerapp.ui.screens.address.searchAddress.RecyclerViewDiffCallback
import com.grofers.customerapp.ui.screens.address.userAddresses.UserAddressesViewModel
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.AddressUtils.getFarAwayAddressPromptAction
import com.grofers.quickdelivery.base.ViewModelProviderFactory
import com.grofers.quickdelivery.base.action.ActionManager
import com.grofers.quickdelivery.base.action.blinkitaction.OpenMapActionData
import com.grofers.quickdelivery.config.ConfigCall
import com.grofers.quickdelivery.config.response.PrimaryConfigResponse
import com.grofers.quickdelivery.config.response.isFeatureEnabled
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.lifecycle.observeNullable
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener
import com.zomato.ui.atomiclib.utils.rv.data.SpacingConfiguration
import com.zomato.ui.atomiclib.utils.rv.helper.SpacingConfigDecoration
import com.zomato.ui.atomiclib.utils.rv.helper.SpacingConfigDecoration.SpacingConfigurationProvider
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface

/**
 * Created by Himanshu Yadav
 */

class UserAddressesFragment: BaseToolbarFragment<FragmentUserAddressesBinding>(),
	LocationSearchAdapter.LocationInteraction, GenericActionsCallback {

	private var locationSearchAdapter: LocationSearchAdapter? = null

	override fun getInitialScreenTitle(): String = getString(R.string.my_addresses_title)

	override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FragmentUserAddressesBinding
		get() = FragmentUserAddressesBinding::inflate

	private val viewModel: UserAddressesViewModel by lazy {
		val supplier: Supplier<UserAddressesViewModel> = Supplier<UserAddressesViewModel> {
			UserAddressesViewModel(LocationRepo())
		}
		ViewModelProvider(
			requireActivity(), ViewModelProviderFactory(UserAddressesViewModel::class.java, supplier)
		)[UserAddressesViewModel::class.java]
	}

	override fun setup(savedInstanceState: Bundle?) {
		setUpRecyclerView()
		initObservers()
		viewModel.fetchUserAddresses()
	}

	private val rvDecor = SpacingConfigDecoration(object: SpacingConfigurationProvider {
		override fun getSpacingConfiguration(
			position: Int, view: View, parent: RecyclerView
		): SpacingConfiguration {
			return object: SpacingConfiguration {
				override fun getTopSpacing(): Int {
					return if (position == 0) {
						ResourceUtils.getDimensionPixelOffset(R.dimen.sushi_spacing_base)
					} else 0
				}

				override fun getBottomSpacing(): Int {
					return ResourceUtils.getDimensionPixelOffset(R.dimen.sushi_spacing_base)
				}

				override fun getLeftSpacing(): Int {
					return ResourceUtils.getDimensionPixelOffset(R.dimen.sushi_spacing_base)
				}

				override fun getRightSpacing(): Int {
					return ResourceUtils.getDimensionPixelOffset(R.dimen.sushi_spacing_base)
				}
			}
		}
	})

	private fun setUpRecyclerView() {
		locationSearchAdapter = LocationSearchAdapter(this)
		binding.rvUserAddress.layoutManager = DisabledAnimationLinearLayoutManager(context)
		binding.rvUserAddress.adapter = locationSearchAdapter
		binding.rvUserAddress.addItemDecoration(rvDecor)
	}

	private fun initObservers() {
		viewModel.userAddressesLiveData.observeNullable(viewLifecycleOwner) { addressList ->
			addressList.addresses?.getNotEmpty()?.let {
				val addressItems = arrayListOf<RecyclerViewDataInterface>().apply {
					add(AddressUtils.addNewAddressItem)
					addressList.importAddressData?.bannerData?.let {
						add(AddressUtils.getImportAddressBanner(it))
					}
					add(AddressUtils.savedAddressHeader)
					addAll(it)
				}
				locationSearchAdapter?.let { adapter ->
					val diffResult = DiffUtil.calculateDiff(RecyclerViewDiffCallback(adapter.items, addressItems))
					locationSearchAdapter?.clearItems()
					locationSearchAdapter?.setItems(addressItems)
					diffResult.dispatchUpdatesTo(adapter)
				}
			}
		}

		viewModel.deleteAddressLiveData.observeNullable(viewLifecycleOwner) { deletedAddressId ->
			deletedAddressId?.let { deletedId ->
				locationSearchAdapter?.removeItem(locationSearchAdapter?.items?.find {
					(it as? Address)?.id == deletedId.toInt()
				})
				showGrofersToast(getString(R.string.address_deleted))
			} ?: run {
				showGrofersToast(getString(R.string.error_try_again))
			}
		}

		viewModel.loadingErrorOverlayDataType.observeNullable(viewLifecycleOwner) {
			when (it.state) {
				LoadingErrorState.LOADING -> {
					binding.rvUserAddress.visibility = View.GONE
					binding.nitroOverlay.apply {
						visibility = View.VISIBLE
						setItem(NitroOverlayData().apply {
							overlayType = OverlayType.SHIMMER_VIEW
							overlaySizeType = OverlaySizeType.FULL_SCREEN_NO_BOUNDS
							progressBarSizeType = ProgressBarSizeType.DEFAULT
							shimmerLayoutID = R.layout.default_shimmer
						})
					}
				}

				LoadingErrorState.ERROR -> {
					binding.rvUserAddress.visibility = View.GONE
					binding.nitroOverlay.apply {
						visibility = View.VISIBLE
						setItem(NitroOverlayData().apply {
							overlayType = OverlayType.NO_CONTENT_VIEW
							overlaySizeType = OverlaySizeType.FULL_SCREEN
							ncvType =
								if (NetworkUtils.isNetworkAvailable(requireContext())) NoContentViewType.TYPE_SOMETHING_WRONG
								else NoContentViewType.TYPE_NO_INTERNET
							ncvSolidButtonRefreshClickListener = OnButtonClickListener {
								viewModel.fetchUserAddresses()
							}
							ncvTextButtonRefreshClickListener = OnButtonClickListener {
								viewModel.fetchUserAddresses()
							}
							ncvData.screenType = it.screenType
						})
					}
				}

				LoadingErrorState.EMPTY -> {
					binding.rvUserAddress.visibility = View.GONE
					binding.nitroOverlay.apply {
						visibility = View.VISIBLE
						setItem(NitroOverlayData().apply {
							overlayType = OverlayType.NO_CONTENT_VIEW
							overlaySizeType = OverlaySizeType.FULL_SCREEN
							ncvType = NoContentViewType.TYPE_EMPTY_ADDRESS
							ncvSolidButtonRefreshClickListener = OnButtonClickListener {
								onAddAddressClick()
							}
							ncvTextButtonRefreshClickListener = OnButtonClickListener {
								onAddAddressClick()
							}
							ncvData.screenType = it.screenType
						})
					}
				}

				LoadingErrorState.NONE -> {
					binding.rvUserAddress.visibility = View.VISIBLE
					binding.nitroOverlay.apply {
						visibility = View.GONE
						setItem(NitroOverlayData().apply {
							overlayType = OverlayType.NONE
							overlaySizeType = OverlaySizeType.FULL_SCREEN
						})
					}
				}
				else -> {}
			}
		}

		viewModel.shareAddressResponseLd.observeNullable(viewLifecycleOwner) { responsePair ->
			updateShareLoaderState(UpdateLoaderButtonData(false, snippetId = responsePair.first.toString()))
			responsePair.second?.actions?.getNotEmpty()?.let {
				ActionManager.performActions(context, it)
			}
		}
	}

	override fun onAddAddressClick() {
		super.onAddAddressClick()

		if (shouldShowFarAwayPrompt()) {
			ActionManager.performActions(
				activity, listOf(getFarAwayAddressPromptAction())
			)
		} else {
			openMapActivity()
		}
	}

	override fun onEditLocationClicked(data: Address) {
		super.onEditLocationClicked(data)
		AddressUtils.openMapActivity(
			context, data, AddressUtils.getEditAddressEntrySource(data.id), getString(R.string.edit_address_title)
		)
	}

	override fun onShareAddressClicked(data: Address) {
		super.onShareAddressClicked(data)
		updateShareLoaderState(UpdateLoaderButtonData(true, snippetId = data.id.toString()))
		viewModel.fetchShareAddressData(data.id)
		trackShareAddressClicked(data)
	}

	private fun trackShareAddressClicked(data: Address) {
		InteractionAnalytics.trackClick(
			hashMapOf(
				Constants.EVENT_NAME to EventConstants.Name.SHARE_ADDRESS_CLICKED,
				Constants.LABEL to data.labelId,
				EventConstants.Key.ADDRESS_ID to data.id,
			)
		)
	}

	private fun updateShareLoaderState(data: UpdateLoaderButtonData) {
		locationSearchAdapter?.items?.indexOfFirst { it is Address && it.id.toString() == data.snippetId }?.let {
			locationSearchAdapter?.notifyItemChanged(it, data)
		}
	}

	override fun onDeleteLocationClicked(data: Address) {
		super.onDeleteLocationClicked(data)
		viewModel.deleteUserAddress(data.id.toString())
	}

	override fun onImportAddressClicked() {
		super.onImportAddressClicked()
		(activity as? IImportAddressCallback)?.onImportAddressClicked()
	}

	companion object {

		@JvmStatic
		fun newInstance(bundle: Bundle? = null) = UserAddressesFragment().apply {
			arguments = bundle ?: Bundle()
		}
	}

	override fun getBaseViewModel() = null

	override fun getScreenVisitMode() = ScreenVisitTrackMode.AUTO

	override fun getScreenEventName() = ScreenEventName.UserAddressScreen.event

	override fun getCustomScreenProperties() = null

	override fun getScreenType() = ScreenType.UserAddressScreen

	override fun handleAction(actionItem: ActionItemData?): Boolean {
		return when (actionItem?.actionData) {
			is OpenMapActionData -> {
				openMapActivity()
				true
			}

			else -> false
		}
	}

	private fun openMapActivity() {
		val location = LocationHelper.getPreviousLatLng()
		AddressUtils.openMapActivity(
			activity, Address(
				lat = location.latitude, lon = location.longitude
			), ADD_ADDRESS_WITH_REFRESH, getString(string.add_address)
		)
	}

	private fun shouldShowFarAwayPrompt() =
		ConfigCall.primaryConfigResponse.isFeatureEnabled(PrimaryConfigResponse.FAR_AWAY_FLOW_PROFILE) && LocationHelper.getCurrentAddressId() != -1
}
