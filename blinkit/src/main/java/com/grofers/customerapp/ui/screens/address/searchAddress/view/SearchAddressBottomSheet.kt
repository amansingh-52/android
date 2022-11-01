package com.grofers.customerapp.ui.screens.address.searchAddress.view

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.blinkit.blinkitCommonsCode.common.address.common.ViewHolderType
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.common.models.DeviceLocationResultCallback
import com.blinkit.blinkitCommonsKit.common.models.LocationUpdateType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.LoadingErrorState
import com.blinkit.blinkitCommonsKit.utils.apprefresh.AppRefreshHelper
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshState
import com.blinkit.blinkitCommonsKit.utils.apprefresh.constants.AppRefreshTrigger
import com.blinkit.blinkitCommonsKit.utils.apprefresh.models.AppRefreshData
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.R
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
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.ui.screens.address.locationPicker.models.GooglePlacesLocationObject
import com.grofers.customerapp.ui.screens.address.searchAddress.RecyclerViewDiffCallback
import com.grofers.customerapp.ui.screens.address.searchAddress.SearchAddressViewModel
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.customerapp.utils.toAddressModel
import com.grofers.quickdelivery.base.ViewModelProviderFactory
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.molecules.VSearchBar
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import com.zomato.ui.atomiclib.utils.setTextData
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SearchAddressBottomSheet : BaseBottomSheetFragment<BottomSheetSearchAddressBinding>(),
    LocationSearchAdapter.LocationInteraction {

    @Inject
    lateinit var placesClient: PlacesClient

    @Inject
    lateinit var remoteConfigUtils: RemoteConfigUtils

    private val heightFactor = 0.95
    private var searchAdapter: LocationSearchAdapter? = null

    private val starterConfig by lazy {
        (arguments?.getSerializable(DEEPLINK_MODEL) as? SearchAddressActivityModel)?.starterConfig
    }


    private val viewModel: SearchAddressViewModel by lazy {
        val supplier: Supplier<SearchAddressViewModel> = Supplier<SearchAddressViewModel> {
            SearchAddressViewModel(
                LocationRepo(),
                placesClient
            )
        }
        ViewModelProvider(
            requireActivity(),
            ViewModelProviderFactory(SearchAddressViewModel::class.java, supplier)
        ).get(
            SearchAddressViewModel::class.java
        )
    }

    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> BottomSheetSearchAddressBinding
        get() = BottomSheetSearchAddressBinding::inflate

    override fun afterViewCreated() {
        super.afterViewCreated()
        setupLayoutHeight()
        setObservers()
        setListener()
        setUpTitle()
        setView()
        setupRecyclerview()
        setupViewModelInfoAndFetch()
    }

    private fun setupViewModelInfoAndFetch() {
        viewModel.setShowAllAddresses(false)
        viewModel.setStarterConfig(starterConfig)
        viewModel.fetchUserAddressesWithRecentSearches()
    }

    private fun setView() {
        binding.searchBar.visibility =
            when (starterConfig?.sectionsConfig?.showAddressSuggestions) {
                true -> View.VISIBLE
                else -> View.GONE
            }
        binding.searchBar.setImeOptions(EditorInfo.IME_ACTION_DONE)
        binding.searchBar.setHint(ResourceUtils.getString(R.string.search_bar_hint))
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupRecyclerview() {
        searchAdapter = LocationSearchAdapter(this)
        binding.rvSearchAddress.layoutManager = DisabledAnimationLinearLayoutManager(context)
        binding.rvSearchAddress.adapter = searchAdapter
        binding.rvSearchAddress.addOnItemTouchListener(object : RecyclerView.OnItemTouchListener {
            override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
                (activity?.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)?.hideSoftInputFromWindow(
                    rv.windowToken,
                    0
                )
                return false
            }

            override fun onTouchEvent(rv: RecyclerView, e: MotionEvent) {
            }

            override fun onRequestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {
            }
        })
    }

    override fun getPeekHeight(): Int = (CommonLib.getScreenHeight(context) * heightFactor).toInt()

    override fun modifyBottomSheetBehaviour(mBehavior: BottomSheetBehavior<View>) {
        super.modifyBottomSheetBehaviour(mBehavior)
        isCancelable = true
        mBehavior.isDraggable = true
    }

    override fun onBottomSheetCancel() {
        super.onBottomSheetCancel()
        finishBottomSheetActivity()
    }

    override fun onBottomSheetBackPress() {
        super.onBottomSheetBackPress()
        finishBottomSheetActivity()
    }

    private fun setupLayoutHeight() {
        val params = FrameLayout.LayoutParams(
            RecyclerView.LayoutParams.MATCH_PARENT,
            RecyclerView.LayoutParams.WRAP_CONTENT
        )
        params.height = (CommonLib.getScreenHeight(context) * heightFactor).toInt()
        binding.root.layoutParams = params
    }

    private fun setObservers() {
        viewModel.curatedAddressMapLiveData.observe(viewLifecycleOwner) { addressMap ->
            setAdapterItems(addressMap)
        }

        viewModel.locationInfoLiveData.observe(viewLifecycleOwner) {
            AddressUtils.openMapActivity(
                activity, it.toAddressModel(), MapEntrySource.SEARCH_SUGGESTION,
                getString(R.string.confirm_location_title), starterConfig?.source
            )
        }

        viewModel.loadingErrorOverlayDataType.observe(viewLifecycleOwner) {
            when (it.state) {
                LoadingErrorState.LOADING -> {
                    binding.rvSearchAddress.visibility = View.GONE
                    binding.nitroOverlay.apply {
                        visibility = View.VISIBLE
                        setItem(NitroOverlayData().apply {
                            overlayType = OverlayType.PROGRESS_VIEW
                            overlaySizeType = OverlaySizeType.FULL_SCREEN
                            progressBarSizeType = ProgressBarSizeType.DEFAULT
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
                                ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                    onAddAddressClick()
                                }
                                ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                    onAddAddressClick()
                                }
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
                            ncvType =
                                if (NetworkUtils.isNetworkAvailable(requireContext())) NoContentViewType.TYPE_SOMETHING_WRONG
                                else NoContentViewType.TYPE_NO_INTERNET
                            ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                viewModel.fetchUserAddressesWithRecentSearches()
                            }
                            ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                viewModel.fetchUserAddressesWithRecentSearches()
                            }
                        })
                    }
                }
            }
        }
    }

    private fun setAdapterItems(addressMap: HashMap<Int, ArrayList<RecyclerViewDataInterface>>?) {
        if (addressMap == null) return
        val itemsToShow = viewModel.getCuratedItems(addressMap)
        when {
            itemsToShow.isNotEmpty() -> {
                binding.rvSearchAddress.visibility = View.VISIBLE
                searchAdapter?.let { adapter ->
                    val diffResult =
                        DiffUtil.calculateDiff(RecyclerViewDiffCallback(adapter.items, itemsToShow))
                    adapter.clearItems()
                    adapter.setItems(itemsToShow)
                    diffResult.dispatchUpdatesTo(adapter)
                }
            }
        }
    }

    private fun finishBottomSheetActivity() {
        (activity as? AppCompatActivity)?.finish()
    }

    private fun setListener() {
        binding.crossButtonContainer.setOnClickListener {
            onBottomSheetCancel()
        }

        binding.searchBar.setOnTextChangeListener(object : VSearchBar.Listener {
            override fun beforeTextChanged() {}

            override fun onTextChanged(text: String) {
                viewModel.onSearchQueryChanged(text)
            }

            override fun onTextCleared(clearedText: String) {
                viewModel.onClearSearchResults()
            }
        })
    }

    override fun getTheme(): Int {
        return R.style.QDCustomBottomSheetDialogTheme
    }

    override fun onSeeMoreButtonClicked() {
        super.onSeeMoreButtonClicked()
        viewModel.setShowAllAddresses(true)
        setAdapterItems(viewModel.curatedAddressMapLiveData.value)
    }

    override fun onDeleteLocationClicked(data: Address) {
        super.onDeleteLocationClicked(data)
        viewModel.deleteUserAddress(data)
    }

    private fun setUpTitle() {
        binding.searchAddressTitle.setTextData(
            ZTextData.create(
                textData = TextData(
                    text = ResourceUtils.getString(R.string.select_a_location),
                    font = TextSizeData(
                        weight = FontName.SEMI_BOLD,
                        size = VariationType.VARIATION_500
                    )
                ),
                textColorRes = R.color.sushi_black,
                textViewType = ZTextViewType.SEMIBOLD_500
            )
        )
    }

    private fun areItemsEmpty(addressMap: HashMap<Int, ArrayList<RecyclerViewDataInterface>>) =
        starterConfig?.sectionsConfig?.showAddressSuggestions == false && viewModel.getCuratedItems(
            addressMap
        ).isNullOrEmpty()

    companion object {
        @JvmStatic
        fun newInstance(bundle: Bundle?) =
            SearchAddressBottomSheet().apply {
                arguments = bundle ?: Bundle()
            }
    }

    override fun onEditLocationClicked(data: Address) {
        super.onEditLocationClicked(data)
        AddressUtils.openMapActivity(
            activity,
            data,
            AddressUtils.getEditAddressEntrySource(data.id),
            getString(R.string.edit_address_title)
        )
    }

    override fun onAddAddressClick() {
        super.onAddAddressClick()
        val location = LocationHelper.getPreviousLatLng()
        AddressUtils.openMapActivity(
            activity, Address(
                lat = location.latitude,
                lon = location.longitude
            ), MapEntrySource.ADD_ADDRESS_WITH_REFRESH, getString(R.string.add_address),
            searchAddressScreenSource = starterConfig?.source
        )
    }

    override fun onDetectCurrentLocationClick(flow: String) {
        super.onDetectCurrentLocationClick(flow)
        sendEvent(ViewHolderType.CURRENT_LOCATION)
        (activity as? BaseLocationActivity<*>)?.detectLocation(
            object : DeviceLocationResultCallback {
                override fun gotLocation(location: Location?) {
                    when {
                        isInResumedState() -> {
                            location?.let {
                                AddressUtils.openMapActivity(
                                    activity,
                                    Address(
                                        lat = it.latitude,
                                        lon = it.longitude
                                    ),
                                    MapEntrySource.USE_CURRENT_LOCATION,
                                    ResourceUtils.getString(R.string.confirm_location_title),
                                    searchAddressScreenSource = starterConfig?.source
                                )
                            } ?: run {
                                if (this@SearchAddressBottomSheet::remoteConfigUtils.isInitialized) {
                                    context?.showGrofersToast(remoteConfigUtils.fetchDeviceLocationFailedMessage())
                                }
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
                        context?.showGrofersToast(remoteConfigUtils.fetchDeviceLocationFailedMessage())
                    }
                }

            },
            LocationUpdateType.ONE_SHOT
        )
    }

    override fun onAddressClick(data: Address) {
        super.onAddressClick(data)
        sendEvent(data.type)
        when (data.type) {
            ViewHolderType.SAVED_LOCATION_ITEM, ViewHolderType.RECENT_LOCATION_ITEM -> {
                when (starterConfig?.source) {
                    SearchAddressScreenSource.BASE_APP_MAP_SCREEN -> {
                        AddressUtils.openMapActivity(
                            activity,
                            data,
                            MapEntrySource.RECENT_SEARCHES,
                            getString(R.string.confirm_location_title),
                            searchAddressScreenSource = starterConfig?.source
                        )
                    }
                    else -> {
                        AppRefreshHelper.triggerAppRefresh(
                            AppRefreshTrigger.LOCATION_CHANGE,
                            AppRefreshData(AppRefreshState.LOADING)
                        )
                        LocationHelper.saveAddress(data)
                        AddressUtils.updateAppLocation(address = data)
                        finishBottomSheetActivity()
                    }
                }
            }
        }
    }

    private fun sendEvent(type: Int) {
        var clickSource = EventConstants.Value.DUMMY_STRING
        var eventName = when (starterConfig?.sectionsConfig?.showAddressSuggestions) {
            true -> EventConstants.Name.PICK_LOCALITY_CLICKED
            else -> EventConstants.Name.DELIVERY_ADDRESS_CHANGED
        }

        when (type) {
            ViewHolderType.SAVED_LOCATION_ITEM -> {
                clickSource = EventConstants.Value.SAVED_ADDRESS
            }
            ViewHolderType.RECENT_LOCATION_ITEM -> {
                clickSource = EventConstants.Value.RECENT_SEARCH
            }
            ViewHolderType.CURRENT_LOCATION -> {
                clickSource = EventConstants.Value.DETECT_MY_LOCATION
            }
            ViewHolderType.SUGGESTION_ITEM -> {
                clickSource = EventConstants.Value.SEARCH_RESULT
            }
        }
        InteractionAnalytics.trackClick(
            hashMapOf(
                Pair(
                    "event_name",
                    eventName
                ), Pair(EventConstants.Key.EVENT_SOURCE_IDENTIFIER, clickSource)
            )
        )
    }

    override fun onSuggestedItemClicked(googlePLaceModal: GooglePlacesLocationObject) {
        super.onSuggestedItemClicked(googlePLaceModal)
        sendEvent(ViewHolderType.SUGGESTION_ITEM)
        viewModel.fetchLocationInfo(googlePLaceModal, ViewHolderType.SUGGESTION_ITEM)
    }

    override fun onStop() {
        super.onStop()
        viewModel.showLoader(false)
    }

    override fun getBaseViewModel(): BaseViewModel? {
        return null
    }

    override fun getScreenVisitMode(): ScreenVisitTrackMode {
        return ScreenVisitTrackMode.AUTO
    }

    override fun getScreenEventName(): String {
        return ScreenEventName.PickLocality.event
    }

    override fun getCustomScreenProperties(): HashMap<String, Any?>? {
        return null
    }

    override fun getScreenType(): ScreenType {
        return ScreenType.SearchAddressBottomSheet
    }
}
