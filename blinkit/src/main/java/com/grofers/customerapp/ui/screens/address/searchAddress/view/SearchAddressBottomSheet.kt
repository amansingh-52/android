package com.grofers.customerapp.ui.screens.address.searchAddress.view

import android.annotation.SuppressLint
import android.content.Context.INPUT_METHOD_SERVICE
import android.graphics.drawable.ColorDrawable
import android.location.Location
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.util.Supplier
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.UpdateLoaderButtonData
import com.blinkit.blinkitCommonsKit.base.action.interfaces.GenericActionsCallback
import com.blinkit.blinkitCommonsKit.base.constants.AddressViewHolderType
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.common.models.DeviceLocationResultCallback
import com.blinkit.blinkitCommonsKit.common.models.LocationUpdateType
import com.blinkit.blinkitCommonsKit.models.address.MapEntrySource
import com.blinkit.blinkitCommonsKit.models.address.MapEntrySource.SELECT_ADDRESS_WITHOUT_REFRESH
import com.blinkit.blinkitCommonsKit.models.address.SearchAddressScreenSource
import com.blinkit.blinkitCommonsKit.models.address.SearchAddressScreenSource.SELECT_ADDRESS_SCREEN
import com.blinkit.blinkitCommonsKit.ui.DialogPropertiesProvider
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.LoadingErrorState
import com.blinkit.blinkitCommonsKit.utils.ColorUtil
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.QdActionItemsConstant.DISMISS_BOTTOM_SHEET
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.address.constants.AddressSelectionType.SOURCE_FAR_AWAY_ADDRESS_PROMPT
import com.blinkit.blinkitCommonsKit.utils.extensions.dismissSafely
import com.blinkit.blinkitCommonsKit.utils.extensions.getNotEmpty
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.blinkit.blinkitCommonsKit.utils.extensions.setDebounceClickListener
import com.blinkit.blinkitCommonsKit.utils.extensions.showToast
import com.blinkit.blinkitCommonsKit.utils.extensions.visibleIf
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.grofers.blinkitanalytics.ImpressionAnalytics
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.R
import com.grofers.customerapp.R.dimen
import com.grofers.customerapp.base.BaseBottomSheetFragment
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.base.DEEPLINK_MODEL
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.DisabledAnimationLinearLayoutManager
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.databinding.BottomSheetSearchAddressBinding
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlayType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.ProgressBarSizeType
import com.grofers.customerapp.ui.nitroerroroverlay.models.NitroOverlayData
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.models.NoContentViewData
import com.grofers.customerapp.ui.screens.address.common.LocationRepo
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.common.models.GooglePlacesLocationObject
import com.grofers.customerapp.ui.screens.address.common.models.LoaderItemData
import com.grofers.customerapp.ui.screens.address.importAddress.IImportAddressCallback
import com.grofers.customerapp.ui.screens.address.searchAddress.LocationWarningType
import com.grofers.customerapp.ui.screens.address.searchAddress.RecyclerViewDiffCallback
import com.grofers.customerapp.ui.screens.address.searchAddress.SearchAddressViewModel
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.AddressUtils.getFarAwayAddressPromptAction
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.quickdelivery.base.ViewModelProviderFactory
import com.grofers.quickdelivery.base.action.ActionManager
import com.grofers.quickdelivery.base.action.blinkitaction.OpenMapActionData
import com.grofers.quickdelivery.base.tracking.AnalyticsDefaultValue
import com.grofers.quickdelivery.base.tracking.Constants
import com.grofers.quickdelivery.common.helpers.UserDetailsHelper
import com.grofers.quickdelivery.config.ConfigCall
import com.grofers.quickdelivery.config.constants.FetchConfigState
import com.grofers.quickdelivery.config.response.PrimaryConfigResponse
import com.grofers.quickdelivery.config.response.isFeatureEnabled
import com.zomato.chatsdk.utils.helpers.isNullOrZero
import com.zomato.commons.helpers.KeyboardUtil
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.lifecycle.observeNullable
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.ButtonSize
import com.zomato.ui.atomiclib.annotations.ButtonType
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.image.ImageData
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener
import com.zomato.ui.atomiclib.molecules.VSearchBar
import com.zomato.ui.atomiclib.snippets.AccessibilityVoiceOverData
import com.zomato.ui.atomiclib.utils.rv.data.SpacingConfiguration
import com.zomato.ui.atomiclib.utils.rv.helper.SpacingConfigDecoration
import com.zomato.ui.atomiclib.utils.rv.helper.SpacingConfigDecoration.SpacingConfigurationProvider
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import com.zomato.ui.atomiclib.utils.setImageData
import com.zomato.ui.atomiclib.utils.setImageDataWithVisibility
import com.zomato.ui.atomiclib.utils.setPaddingFromLayoutConfigData
import dagger.hilt.android.AndroidEntryPoint
import payments.zomato.paymentkit.ui.setVisibility
import javax.inject.Inject

@AndroidEntryPoint
class SearchAddressBottomSheet: BaseBottomSheetFragment<BottomSheetSearchAddressBinding>(),
	LocationSearchAdapter.LocationInteraction, GenericActionsCallback, DialogPropertiesProvider {

	@Inject
	lateinit var placesClient: PlacesClient

	@Inject
	lateinit var remoteConfigUtils: RemoteConfigUtils

	private var searchAdapter: LocationSearchAdapter? = null
	private var searchQuery = ""

	override val shouldPersistOnNewDialogOpen: Boolean = false
	override val shouldPersistPreviousDialogs: Boolean = false
	override val shouldPersistOnActionTrigger: Boolean = true

	private val starterConfig by lazy {
		(arguments?.getSerializable(DEEPLINK_MODEL) as? SearchAddressActivityModel)?.starterConfig
	}

	private val queryMeta: String? by lazy {
		(arguments?.getSerializable(DEEPLINK_MODEL) as? SearchAddressActivityModel)?.queryMeta
	}

	private val heightFactor by lazy {
		starterConfig?.sectionsConfig?.heightFactor ?: 0.95f
	}

	private val sectionConfig
		get() = starterConfig?.sectionsConfig

	private val viewModel: SearchAddressViewModel by lazy {
		val supplier: Supplier<SearchAddressViewModel> = Supplier<SearchAddressViewModel> {
			SearchAddressViewModel(
				LocationRepo(), placesClient
			)
		}
		ViewModelProvider(
			requireActivity(), ViewModelProviderFactory(SearchAddressViewModel::class.java, supplier)
		)[SearchAddressViewModel::class.java]
	}

	override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> BottomSheetSearchAddressBinding
		get() = BottomSheetSearchAddressBinding::inflate

	override fun onStart() {
		super.onStart()
		setStatusBar()
		showKeyboard(300)
	}

	private fun setStatusBar() {
		if (starterConfig?.sectionsConfig?.isFullScreenBottomSheet == true) {
			dialog?.window?.statusBarColor = ResourceUtils.getColor(R.color.sushi_white)
			safeLet(dialog?.window, dialog?.window?.decorView) { window, decorView ->
				WindowCompat.getInsetsController(
					window, decorView
				).isAppearanceLightStatusBars = true
			}
		}
	}

	override fun afterViewCreated() {
		super.afterViewCreated()
		setupLayoutHeight()
		setObservers()
		setListener()
		setView()
		setupRecyclerview()
		setupViewModelInfoAndFetch()
	}

	private fun setupViewModelInfoAndFetch() {
		viewModel.setShowAllAddresses(false)
		viewModel.setStarterConfig(starterConfig)
		viewModel.setAddressQueryMetaParam(queryMeta)
		viewModel.fetchUserAddressesWithRecentSearches()
	}

	private fun setView() {
		setFullScreenConfig()
		setupSearchBar()
		setupHeader()
		setCrossContainerVisibility()
	}

	private fun setCrossContainerVisibility() {
		binding.crossButtonContainer.visibleIf(
			starterConfig?.sectionsConfig?.isDismissible == true && sectionConfig?.isFullScreenBottomSheet != true
		)
	}

	private fun setFullScreenConfig() {
		if (sectionConfig?.isFullScreenBottomSheet == true) {
			binding.crossButtonContainer.setVisibility(false)
			binding.topLeftIcon.setVisibility(true)
			binding.importButton.setVisibility(false)
			binding.searchAddressBg.setImageData(ImageData(url = AddressAndLocationHelper.SEARCH_ADDRESS_BG_IMAGE_URL))
			binding.cornerRoundBg.background = ColorDrawable(ResourceUtils.getColor(R.color.sushi_indigo_050))
			binding.topLeftIcon.elevation = ResourceUtils.getDimension(dimen.sushi_spacing_mini)
			binding.searchAddressTitle.elevation = ResourceUtils.getDimension(dimen.sushi_spacing_mini)
			setStatusBar()
		} else {
			binding.topLeftIcon.setVisibility(false)
			binding.searchAddressTitle.elevation = ResourceUtils.getDimension(dimen.sushi_spacing_femto)
			binding.cornerRoundBg.background = ResourceUtils.getDrawable(R.drawable.qd_bottom_sheet_circular_indigo_50)
		}
	}

	private fun setupHeader() {

		binding.topLeftIcon.apply {
			setOnClickListener {
				finishBottomSheetActivity()
			}
		}

		binding.searchAddressTitle.text = sectionConfig?.title ?: ResourceUtils.getString(R.string.select_a_location)

		sectionConfig?.headerLayoutConfig?.bgColorHex?.let {
			val color = ColorUtil.getColorFromHexString(it)
			binding.searchAddressTitle.setBackgroundColor(color)
			binding.importButton.setBackgroundColor(color)
			binding.topLeftIcon.setBackgroundColor(color)
		}

		sectionConfig?.headerLayoutConfig?.padding?.let {
			val layoutConfig = CommonUtils.convertPaddingStringToLayoutConfig(it)
			binding.searchAddressTitle.setPaddingFromLayoutConfigData(layoutConfig)
			binding.topLeftIcon.setPaddingFromLayoutConfigData(layoutConfig)
		}
	}

	private fun setupLocationOffLayout() {
		if (UserDetailsHelper.isInternationalUserFlowEnabled()) return

		sectionConfig?.warningType?.let {
			binding.errorView.buttonView.setButtonData(ButtonData().apply {
				text = if (it == LocationWarningType.FETCHING_FAILED) {
					ResourceUtils.getString(R.string.retry_text)
				} else {
					ResourceUtils.getString(R.string.enable_cta)
				}
				type = ButtonType.SOLID
				size = ButtonSize.SMALL
				bgColor = ColorData(type = ColorName.GREEN, tint = VariationType.VARIATION_700)
			})
			binding.errorView.root.setVisibility(true)
			if (it == LocationWarningType.FETCHING_FAILED) {
				binding.errorView.tvSubtitle.setVisibility(false)
				binding.errorView.tvTitle.text = ResourceUtils.getString(R.string.location_fetching_failed)
			} else {
				binding.errorView.tvSubtitle.setVisibility(true)
				ImpressionAnalytics.viewShown(hashMapOf(Constants.EVENT_NAME to EventConstants.Name.LOCATION_DISABLED_WARNING_SHOWN))
			}
		} ?: kotlin.run {
			binding.errorView.root.setVisibility(false)
		}
	}

	private fun setupSearchBar() {

		binding.searchBar.setImeOptions(EditorInfo.IME_ACTION_DONE)
		binding.searchBar.setHint(ResourceUtils.getString(R.string.search_street_area))
		sectionConfig?.focusKeyboardOnLaunch?.takeIf { it }?.let {
			dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING or WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
		}
		binding.searchBar.setElevation(
			ResourceUtils.getColor(R.color.sushi_grey_200), ResourceUtils.getDimensionPixelSize(dimen.dimen_point_five)
		)
		binding.searchBar.findViewById<ConstraintLayout>(R.id.container).apply {
			val padding = ResourceUtils.getDimensionPixelOffset(dimen.sushi_spacing_base)
			background = ResourceUtils.getDrawable(R.color.sushi_indigo_050)
			setPadding(padding, 0, padding, padding)
		}
		binding.searchBar.setupLeftIcon(
			IconData(
				_code = ResourceUtils.getString(com.blinkit.blinkitCommonsKit.R.string.qd_icon_font_search),
				color = ColorData(ColorName.GREEN, VariationType.VARIATION_700),
				size = ResourceUtils.getDimensionPixelSize(dimen.dimen_20),
				contentDescription = AccessibilityVoiceOverData(accessibilityTextToRead = ResourceUtils.getString(R.string.search))
			)
		)

		sectionConfig?.searchLayoutConfigData?.padding?.let {
			binding.searchBar.setPaddingFromLayoutConfigData(CommonUtils.convertPaddingStringToLayoutConfig(it))
		}

		showKeyboard()
	}

	@SuppressLint("ClickableViewAccessibility")
	private fun setupRecyclerview() {
		searchAdapter = LocationSearchAdapter(this)
		binding.rvSearchAddress.layoutManager = DisabledAnimationLinearLayoutManager(context)
		binding.rvSearchAddress.adapter = searchAdapter
		binding.rvSearchAddress.addItemDecoration(rvDecor)
		binding.rvSearchAddress.addOnScrollListener(object: RecyclerView.OnScrollListener() {
			override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
				super.onScrollStateChanged(recyclerView, newState)
				if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
					KeyboardUtil.hideKeyBoard(activity, binding.searchBar)
				}
			}
		})
	}

	private fun getItemAt(position: Int) =
		searchAdapter?.takeIf { position >= 0 && position < it.items.size }?.getItemViewType(position)

	private val rvDecor = SpacingConfigDecoration(object: SpacingConfigurationProvider {
		override fun getSpacingConfiguration(
			position: Int, view: View, parent: RecyclerView
		): SpacingConfiguration {
			return object: SpacingConfiguration {
				override fun getTopSpacing(): Int {
					val prevItem = getItemAt(position - 1)
					return when (getItemAt(position)) {
						AddressViewHolderType.SECTION_HEADER -> {
							if (prevItem != AddressViewHolderType.CURRENT_LOCATION) {
								ResourceUtils.getDimensionPixelOffset(dimen.dimen_20)
							} else 0
						}
						AddressViewHolderType.SUGGESTION_ITEM -> {
							if (prevItem != AddressViewHolderType.CURRENT_LOCATION) {
								ResourceUtils.getDimensionPixelOffset(dimen.sushi_spacing_base)
							} else 0
						}
						AddressViewHolderType.SAVED_LOCATION_ITEM, AddressViewHolderType.SAVED_ADDRESS_ITEM_IN_SEARCH, AddressViewHolderType.RECENT_LOCATION_ITEM -> ResourceUtils.getDimensionPixelOffset(
							dimen.sushi_spacing_base
						)
						AddressViewHolderType.IMPORT_ADDRESS_BANNER -> {
							if (prevItem != AddressViewHolderType.CURRENT_LOCATION) {
								ResourceUtils.getDimensionPixelOffset(dimen.sushi_spacing_base)
							} else 0
						}
						else -> 0
					}
				}

				override fun getBottomSpacing(): Int {
					val nextItem = getItemAt(position + 1)
					return when (getItemAt(position)) {
						AddressViewHolderType.CURRENT_LOCATION -> {
							when (nextItem) {
								AddressViewHolderType.ADD_ADDRESS -> {
									ResourceUtils.getDimensionPixelOffset(dimen.sushi_spacing_extra)
								}
								AddressViewHolderType.SUGGESTION_ITEM -> {
									ResourceUtils.getDimensionPixelOffset(dimen.sushi_spacing_base)
								}
								AddressViewHolderType.IMPORT_ADDRESS_BANNER -> {
									ResourceUtils.getDimensionPixelOffset(dimen.sushi_spacing_base)
								}
								else -> ResourceUtils.getDimensionPixelOffset(dimen.sushi_spacing_loose)
							}
						}
						else -> 0
					}
				}

				override fun getLeftSpacing() = 0

				override fun getRightSpacing() = 0
			}
		}
	})

	override fun getPeekHeight(): Int = (CommonLib.getScreenHeight(context) * heightFactor).toInt()

	override fun modifyBottomSheetBehaviour(mBehavior: BottomSheetBehavior<View>) {
		super.modifyBottomSheetBehaviour(mBehavior)
		isCancelable = sectionConfig?.isDismissible == true
		mBehavior.isDraggable = sectionConfig?.isDismissible == true
	}

	override fun onBottomSheetCancel() {
		super.onBottomSheetCancel()
		finishBottomSheetActivity()
	}

	override fun onBottomSheetBackPress() {
		if (sectionConfig?.isDismissible == true) {
			super.onBottomSheetBackPress()
			finishBottomSheetActivity()
		} else {
			showToast(ResourceUtils.getString(R.string.please_select_location))
		}
	}

	private fun setupLayoutHeight() {
		val params = FrameLayout.LayoutParams(
			RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT
		)
		params.height = (CommonLib.getScreenHeight(context) * heightFactor).toInt()
		binding.root.layoutParams = params
	}

	private fun setObservers() {
		viewModel.curatedAddressMapLiveData.observeNullable(viewLifecycleOwner) { addressMap ->
			addressMap ?: return@observeNullable

			setBackgroundImage(addressMap.size)
			setAdapterItems(addressMap)
			setupLocationOffLayout()
			binding.searchAddressTitle.setVisibility(true)
			binding.searchBar.visibility = when (sectionConfig?.showAddressSuggestions) {
				true -> View.VISIBLE
				else -> View.GONE
			}
		}

		viewModel.locationInfoLiveData.observeNullable(viewLifecycleOwner) {

			val (placeId, locationInfo) = it

			val address = Address(
				lat = locationInfo.coordinate.lat,
				lon = locationInfo.coordinate.lon,
				displayLineFirst = locationInfo.displayAddress.title,
				displayLineSecond = locationInfo.displayAddress.description
			)

			AddressUtils.openMapActivity(
				context = activity,
				address = address,
				entrySource = if (starterConfig?.pageSource == SOURCE_FAR_AWAY_ADDRESS_PROMPT.name) MapEntrySource.ADD_ADDRESS_WITH_REFRESH else MapEntrySource.SEARCH_SUGGESTION,
				screenTitle = if (starterConfig?.pageSource == SOURCE_FAR_AWAY_ADDRESS_PROMPT.name) ResourceUtils.getString(
					R.string.add_address
				) else ResourceUtils.getString(R.string.confirm_location_title),
				placeId = placeId,
				searchAddressScreenSource = starterConfig?.source
			)

			if (locationInfo.isServiceable) {
				viewModel.storeSuggestedAddress(address)
			}
		}

		viewModel.importHeaderData.observeNullable(viewLifecycleOwner) {

			if (sectionConfig?.isFullScreenBottomSheet == true) return@observeNullable

			setSearchAddressTitle(it?.title)
			setHeaderRightButton(it?.rightButtonText)
		}

		viewModel.loaderVisibilityLd.observeNullable(viewLifecycleOwner) { showLoader ->
			viewModel.curatedAddressMapLiveData.postValue(viewModel.curatedAddressMapLiveData.value?.apply {
				if (showLoader) {
					put(AddressViewHolderType.LOADER, arrayListOf(LoaderItemData(true)))
				} else {
					remove(AddressViewHolderType.LOADER)
				}
			})
		}

		viewModel.loadingErrorOverlayDataType.observeNullable(viewLifecycleOwner) {
			when (it.state) {
				LoadingErrorState.LOADING -> {
					binding.rvSearchAddress.visibility = View.GONE
					binding.nitroOverlay.apply {
						visibility = View.VISIBLE
						setItem(NitroOverlayData().apply {
							overlayType = OverlayType.SHIMMER_VIEW
							overlaySizeType = OverlaySizeType.FULL_SCREEN
							progressBarSizeType = ProgressBarSizeType.DEFAULT
							shimmerLayoutID = R.layout.default_shimmer
							backgroundColor = ResourceUtils.getColor(R.color.color_transparent)
							ncvData = NoContentViewData(bgColor = ResourceUtils.getColor(R.color.color_transparent))
						})
					}
				}
				LoadingErrorState.NONE -> {
					binding.rvSearchAddress.visibility = View.VISIBLE
					binding.nitroOverlay.apply {
						visibility = View.GONE
						setItem(NitroOverlayData().apply {
							overlayType = OverlayType.NONE
							overlaySizeType = OverlaySizeType.FULL_SCREEN
						})
					}
				}
				LoadingErrorState.EMPTY -> {
					if (areItemsEmpty(hashMapOf())) {
						binding.rvSearchAddress.visibility = View.GONE
						binding.nitroOverlay.apply {
							visibility = View.VISIBLE
							setItem(NitroOverlayData().apply {
								overlayType = OverlayType.NO_CONTENT_VIEW
								overlaySizeType = OverlaySizeType.FULL_SCREEN
								ncvType = NoContentViewType.TYPE_EMPTY_ADDRESS
								backgroundColor = ResourceUtils.getColor(R.color.color_transparent)
								ncvData = NoContentViewData(
									ncvType = if (NetworkUtils.isNetworkAvailable(requireContext())) NoContentViewType.TYPE_SOMETHING_WRONG
									else NoContentViewType.TYPE_NO_INTERNET,
									bgColor = ResourceUtils.getColor(R.color.color_transparent)
								)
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
				}
				LoadingErrorState.ERROR -> {
					binding.rvSearchAddress.visibility = View.GONE
					binding.nitroOverlay.apply {
						visibility = View.VISIBLE
						setItem(NitroOverlayData().apply {
							overlayType = OverlayType.NO_CONTENT_VIEW
							overlaySizeType = OverlaySizeType.FULL_SCREEN
							backgroundColor = ResourceUtils.getColor(R.color.color_transparent)
							ncvData = NoContentViewData(
								ncvType = if (NetworkUtils.isNetworkAvailable(requireContext())) NoContentViewType.TYPE_SOMETHING_WRONG
								else NoContentViewType.TYPE_NO_INTERNET,
								bgColor = ResourceUtils.getColor(R.color.color_transparent)
							)
							ncvSolidButtonRefreshClickListener = OnButtonClickListener {
								viewModel.fetchUserAddressesWithRecentSearches()
							}
							ncvTextButtonRefreshClickListener = OnButtonClickListener {
								viewModel.fetchUserAddressesWithRecentSearches()
							}
							ncvData.screenType = it.screenType
						})
					}
				}
				else -> {}
			}
		}

		viewModel.shareAddressResponseLd.observeNullable(viewLifecycleOwner) { responsePair ->
			responsePair.first.takeIf { it != -1 }?.let {
				updateShareLoaderState(UpdateLoaderButtonData(false, snippetId = it.toString()))
			}
			responsePair.second?.actions?.getNotEmpty()?.let {
				ActionManager.performActions(context, it)
			}
		}
	}

	private fun setHeaderRightButton(rightButtonText: String?) {
		rightButtonText?.let {
			binding.importButton.visibility = View.VISIBLE
			binding.importButton.setButtonData(ButtonData().apply {
				text = it
				prefixIcon = IconData(
					_code = ICON_CODE_IMPORT, color = ColorData(
						ColorName.RED, VariationType.VARIATION_500
					), size = ResourceUtils.getDimensionPixelSize(dimen.dimen_16)
				)
				color = ColorData(ColorName.RED, VariationType.VARIATION_500)
				type = ButtonType.TEXT
				size = ButtonSize.SMALL
			}, dimen.dimen_4)
		} ?: run {
			binding.importButton.visibility = View.GONE
		}
	}

	private fun setSearchAddressTitle(title: String?) {
		title?.let {
			binding.searchAddressTitle.text = it
		} ?: run {
			binding.searchAddressTitle.text = ResourceUtils.getString(R.string.select_a_location)
		}
	}

	private fun setBackgroundImage(size: Int?) {
		if (sectionConfig?.isFullScreenBottomSheet == true && size.isNullOrZero()) {
			binding.searchAddressBg.setImageDataWithVisibility(
				ImageData(
					url = AddressAndLocationHelper.SEARCH_ADDRESS_BG_IMAGE_URL, aspectRatio = BG_IMAGE_ASPECT_RATIO
				)
			)
		} else {
			binding.searchAddressBg.visibility = View.GONE
		}
	}

	private fun updateShareLoaderState(data: UpdateLoaderButtonData) {
		searchAdapter?.items?.indexOfFirst { it is Address && it.id.toString() == data.snippetId }?.let {
			searchAdapter?.notifyItemChanged(it, data)
		}
	}

	private fun setAdapterItems(addressMap: HashMap<Int, ArrayList<RecyclerViewDataInterface>>?) {
		if (addressMap == null) return
		val itemsToShow = viewModel.getCuratedItems(addressMap)
		when {
			itemsToShow.isNotEmpty() -> {
				binding.rvSearchAddress.visibility = View.VISIBLE
				searchAdapter?.let { adapter ->
					val diffResult = DiffUtil.calculateDiff(RecyclerViewDiffCallback(adapter.items, itemsToShow))
					adapter.clearItems()
					adapter.setItems(itemsToShow)
					diffResult.dispatchUpdatesTo(adapter)
				}
			}
		}
	}

	private fun finishBottomSheetActivity() {
		dismissSafely()
		(activity as? SearchAddressActivity)?.finish()
	}

	private fun setListener() {
		binding.crossButtonContainer.setOnClickListener {
			onBottomSheetCancel()
		}

		sectionConfig?.isDismissible?.takeUnless { it }?.let {
			dialog?.window?.decorView
				?.findViewById<View>(R.id.touch_outside)
				?.setDebounceClickListener(DISMISS_BOTTOMSHEET_DEBOUNCE_THRESHOLD) {
					showToast(ResourceUtils.getString(R.string.please_select_location))
				}
		}

		binding.searchBar.setOnTextChangeListener(object: VSearchBar.Listener {
			override fun beforeTextChanged() {}

			override fun onTextChanged(text: String) {
				searchQuery = text
				viewModel.onSearchQueryChanged(text)
			}

			override fun onTextCleared(clearedText: String) {
				searchQuery = ""
				viewModel.onClearSearchResults()
			}
		})

		binding.importButton.setOnClickListener {
			onImportAddressClicked()
		}

		sectionConfig?.warningType?.let { warningType ->
			binding.errorView.buttonView.setOnClickListener {
				fetchDeviceLocation()
				if (warningType == LocationWarningType.DISABLED) {
					InteractionAnalytics.trackClick(hashMapOf(Constants.EVENT_NAME to EventConstants.Name.LOCATION_DISABLED_WARNING_CLICKED))
				}
			}
		}
	}

	override fun getTheme() = R.style.QDCustomBottomSheetDialogTheme

	override fun onSeeMoreButtonClicked() {
		super.onSeeMoreButtonClicked()
		viewModel.setShowAllAddresses(true)
		setAdapterItems(viewModel.curatedAddressMapLiveData.value)
	}

	override fun onDeleteLocationClicked(data: Address) {
		super.onDeleteLocationClicked(data)
		viewModel.deleteUserAddress(data)
	}

	override fun onImportAddressClicked() {
		super.onImportAddressClicked()
		dismissSafely()
		(activity as? IImportAddressCallback)?.onImportAddressClicked()
	}

	private fun areItemsEmpty(addressMap: HashMap<Int, ArrayList<RecyclerViewDataInterface>>) =
		sectionConfig?.showAddressSuggestions == false && viewModel.getCuratedItems(
			addressMap
		).isEmpty()

	companion object {

		@JvmStatic
		fun newInstance(bundle: Bundle?) = SearchAddressBottomSheet().apply {
			arguments = bundle ?: Bundle()
		}

		const val ICON_CODE_IMPORT = "ecdf"
		const val DISMISS_BOTTOMSHEET_DEBOUNCE_THRESHOLD = 500L
		const val BG_IMAGE_ASPECT_RATIO = 1.16f
	}

	override fun onEditLocationClicked(data: Address) {
		super.onEditLocationClicked(data)
		AddressUtils.openMapActivity(
			activity, data, AddressUtils.getEditAddressEntrySource(data.id), getString(R.string.edit_address_title)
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
				com.blinkit.blinkitCommonsKit.tracking.Constants.EVENT_NAME to EventConstants.Name.SHARE_ADDRESS_CLICKED,
				com.blinkit.blinkitCommonsKit.tracking.Constants.LABEL to data.labelId,
				EventConstants.Key.ADDRESS_ID to data.id,
			)
		)
	}

	override fun onAddAddressClick() {
		super.onAddAddressClick()
		if (shouldShowFarAwayPrompt()) {
			ActionManager.performActions(
				activity, listOf(getFarAwayAddressPromptAction(source = starterConfig?.source))
			)
		} else {
			openMapFragmentToAddAddress()
		}
	}

	override fun onDetectCurrentLocationClick(flow: String) {
		super.onDetectCurrentLocationClick(flow)
		sendEvent(AddressViewHolderType.CURRENT_LOCATION)
		fetchDeviceLocation(true)
	}

	private fun fetchDeviceLocation(getPreciseLocation: Boolean = false) {
		(activity as? BaseLocationActivity<*>)?.detectLocation(
			object: DeviceLocationResultCallback {
				override fun gotLocation(location: Location) {
					when {
						isInResumedState() -> {
							if (getPreciseLocation) {
								AddressUtils.openMapActivity(
									context = activity,
									address = Address(
										lat = location.latitude, lon = location.longitude
									),
									entrySource = if (starterConfig?.pageSource == SOURCE_FAR_AWAY_ADDRESS_PROMPT.name) {
										MapEntrySource.ADD_ADDRESS_WITH_REFRESH
									} else MapEntrySource.USE_CURRENT_LOCATION,
									screenTitle = if (starterConfig?.pageSource == SOURCE_FAR_AWAY_ADDRESS_PROMPT.name) ResourceUtils.getString(
										R.string.add_address
									) else ResourceUtils.getString(R.string.confirm_location_title),
									searchAddressScreenSource = starterConfig?.source,
									pageSource = starterConfig?.pageSource,
									queryMeta = queryMeta
								)
							} else {
								val selectedAddress = LocationHelper.getSelectedAddress()
								AddressUtils.updateAppLocation(
									address = Address(
										lat = location.latitude, lon = location.longitude
									),
									fetchConfigState = FetchConfigState.IN_SESSION_LOCATION_FETCH,
									selectedAddress = selectedAddress
								)
								finishBottomSheetActivity()
							}
						}
					}
				}

				override fun showLoader() {
					if (isInResumedState()) {
						viewModel.showLoader(true)
					}
				}

				override fun hideLoader() {
					if (isInResumedState()) {
						viewModel.showLoader(false)
					}
				}

				override fun failed() {
					if (isInResumedState()) {
						viewModel.showLoader(false)
						showGrofersToast(ResourceUtils.getString(R.string.location_fetch_failed))
					}
				}
			}, LocationUpdateType.ONE_SHOT
		)
	}

	override fun onAddressClick(data: Address?) {
		super.onAddressClick(data)
		sendEvent(data?.type ?: AddressViewHolderType.TOP_SNIPPET)
		when (data?.type) {
			AddressViewHolderType.SAVED_LOCATION_ITEM, AddressViewHolderType.RECENT_LOCATION_ITEM, AddressViewHolderType.SAVED_ADDRESS_ITEM_IN_SEARCH -> {
				proceedToUpdateAddress(data)
			}
		}
	}

	private fun proceedToUpdateAddress(data: Address) {
		when (starterConfig?.source) {
			SearchAddressScreenSource.BASE_APP_MAP_SCREEN -> {
				AddressUtils.openMapActivity(
					activity,
					data,
					MapEntrySource.RECENT_SEARCHES,
					getString(R.string.confirm_location_title),
					searchAddressScreenSource = starterConfig?.source,
					queryMeta = queryMeta
				)
			}
			SELECT_ADDRESS_SCREEN -> {
				AddressUtils.updateAppLocation(
					address = data,
					fetchConfigState = FetchConfigState.MANUAL_LOCATION_UPDATE,
					source = SELECT_ADDRESS_WITHOUT_REFRESH
				)
				finishBottomSheetActivity()
			}
			else -> {
				AddressUtils.updateAppLocation(
					address = data, fetchConfigState = FetchConfigState.MANUAL_LOCATION_UPDATE
				)
				viewModel.fetchOfseDetailPrefData {
					AddressUtils.performOfseActions(context = context, actions = data.uiData?.ofseActions, it, data.id)
				}
				data.uiData?.clickAction?.let {
					ActionManager.performAction(context = context, action = it)
				}
				ActionManager.performActions(context = context, actions = data.uiData?.secondaryClickActions)
				finishBottomSheetActivity()
			}
		}
	}

	private fun sendEvent(type: Int, properties: HashMap<String, String>? = null) {
		var clickSource = EventConstants.Value.DUMMY_STRING
		val eventName = when (sectionConfig?.showAddressSuggestions) {
			true -> EventConstants.Name.PICK_LOCALITY_CLICKED
			else -> EventConstants.Name.DELIVERY_ADDRESS_CHANGED
		}

		when (type) {
			AddressViewHolderType.SAVED_LOCATION_ITEM -> {
				clickSource = EventConstants.Value.SAVED_ADDRESS
			}
			AddressViewHolderType.RECENT_LOCATION_ITEM -> {
				clickSource = EventConstants.Value.RECENT_SEARCH
			}
			AddressViewHolderType.CURRENT_LOCATION -> {
				clickSource = EventConstants.Value.DETECT_MY_LOCATION
			}
			AddressViewHolderType.SUGGESTION_ITEM -> {
				clickSource = EventConstants.Value.SEARCH_RESULT
			}
			AddressViewHolderType.SAVED_ADDRESS_ITEM_IN_SEARCH -> {
				clickSource = EventConstants.Value.SAVED_ADDRESS_IN_SEARCH
			}
		}
		InteractionAnalytics.trackClick(hashMapOf<String, Any?>(
			Constants.EVENT_NAME to eventName,
			EventConstants.Key.EVENT_SOURCE_IDENTIFIER to clickSource,
			Constants.SEARCH_INPUT_KEYWORD to searchQuery
		).apply {
			putAll(properties ?: hashMapOf())
		})
	}

	override fun onSuggestedItemClicked(
		googlePlaceModel: GooglePlacesLocationObject?
	) {
		super.onSuggestedItemClicked(googlePlaceModel)
		sendEvent(
			AddressViewHolderType.SUGGESTION_ITEM, hashMapOf(
				Pair(
					EventConstants.Key.LOCATION_SELECTED,
					googlePlaceModel?.description ?: AnalyticsDefaultValue.STRING.value
				)
			)
		)
		googlePlaceModel?.let {
			viewModel.fetchLocationInfo(it)
		}
	}

	override fun onStop() {
		super.onStop()
		viewModel.showLoader(false)
		viewModel.reset()
	}

	override fun getBaseViewModel() = null

	override fun getScreenVisitMode() = ScreenVisitTrackMode.AUTO

	override fun getScreenEventName() = ScreenEventName.PickLocality.event

	override fun getCustomScreenProperties() = null

	override fun getScreenType() = ScreenType.SearchAddressBottomSheet

	override fun handleAction(actionItem: ActionItemData?): Boolean {
		return when (val data = actionItem?.actionData) {
			is OpenMapActionData -> {
				openMapFragmentToAddAddress(data)
				true
			}

			(actionItem?.actionType == DISMISS_BOTTOM_SHEET) -> {
				finishBottomSheetActivity()
				true
			}

			else -> false
		}
	}

	private fun showKeyboard(delay: Long = 100) {
		sectionConfig?.focusKeyboardOnLaunch?.takeIf { it }?.let {
			binding.searchBar.isFocusableInTouchMode = true
			Handler(Looper.getMainLooper()).postDelayed({
				if (isInStartedState()) {
					binding.searchBar.requestFocus()
					val imm = context?.getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
					imm?.showSoftInput(binding.searchBar, InputMethodManager.SHOW_IMPLICIT)
					binding.searchBar.isFocusableInTouchMode = true
					binding.searchBar.setEditTextFocus(true)
				}
			}, delay)
		}
	}

	private fun openMapFragmentToAddAddress(data: OpenMapActionData? = null) {
		val location = LocationHelper.getPreviousLatLng()
		AddressUtils.openMapActivity(
			context = activity,
			address = data?.address ?: Address(
				lat = location.latitude, lon = location.longitude
			),
			entrySource = data?.mapEntrySource ?: MapEntrySource.ADD_ADDRESS_WITH_REFRESH,
			screenTitle = data?.title ?: getString(R.string.add_address),
			searchAddressScreenSource = data?.screenSource ?: starterConfig?.source,
			pageSource = starterConfig?.pageSource,
			queryMeta = queryMeta
		)
	}

	private fun shouldShowFarAwayPrompt() =
		ConfigCall.primaryConfigResponse.isFeatureEnabled(PrimaryConfigResponse.FAR_AWAY_FLOW_CART) && LocationHelper.getCurrentAddressId() != -1
}
