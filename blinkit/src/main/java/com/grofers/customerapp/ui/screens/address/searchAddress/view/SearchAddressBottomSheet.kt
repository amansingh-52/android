package com.grofers.customerapp.ui.screens.address.searchAddress.view

import android.annotation.SuppressLint
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseBottomSheetFragment
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.DeviceLocation
import com.grofers.customerapp.common.DisabledAnimationLinearLayoutManager
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.preferences.Constants
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.databinding.BottomSheetSearchAddressBinding
import com.grofers.customerapp.ui.screens.address.common.ViewHolderType
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.ui.screens.address.locationPicker.models.GooglePlacesLocationObject
import com.grofers.customerapp.ui.screens.address.searchAddress.RecyclerViewDiffCallback
import com.grofers.customerapp.ui.screens.address.searchAddress.SearchActivityStarterConfig
import com.grofers.customerapp.ui.screens.address.searchAddress.SearchAddressViewModel
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.toAddressModel
import com.grofers.customerapp.utils.toLocationDetailsModel
import com.grofers.customerapp.utils.toUserAddressModel
import com.grofers.quickdelivery.common.helpers.LocationAndAddress
import com.mindorks.framework.mvvm.ViewModelProviderFactory
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.molecules.VSearchBar
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface
import com.zomato.ui.atomiclib.utils.setTextData

class SearchAddressBottomSheet : BaseBottomSheetFragment<BottomSheetSearchAddressBinding>(),
    LocationSearchAdapter.LocationInteraction {
    private val heightFactor = 0.95
    private var searchAdapter: LocationSearchAdapter? = null

    private val starterConfig by lazy {
        arguments?.getSerializable(Constants.Common.SEARCH_ADDRESS_CONFIG) as? SearchActivityStarterConfig
    }

    private val viewModel: SearchAddressViewModel by lazy {
        val supplier: Supplier<SearchAddressViewModel> = Supplier<SearchAddressViewModel> {
            SearchAddressViewModel(
                LocationRepo()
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
        binding.searchBar.visibility = when (starterConfig?.sectionsConfig?.showAddressSuggestions) {
            true -> View.VISIBLE
            else -> View.GONE
        }
        binding.searchBar.setIconColorRes(R.color.sushi_green_700)
        binding.searchBar.setImeOptions(EditorInfo.IME_ACTION_DONE)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupRecyclerview() {
        showPageLoader()
        searchAdapter = LocationSearchAdapter(this)
        binding.rvSearchAddress.layoutManager = DisabledAnimationLinearLayoutManager(context)
        binding.rvSearchAddress.adapter = searchAdapter
    }

    override fun getPeekHeight(): Int = (CommonLib.getScreenHeight(context) * heightFactor).toInt()

    override fun modifyBottomSheetBehaviour(mBehavior: BottomSheetBehavior<View>) {
        super.modifyBottomSheetBehaviour(mBehavior)
        isCancelable = false
        mBehavior.isDraggable = false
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
            AddressUtils.openMapActivity(activity, it.toAddressModel(), MapEntrySource.SEARCH_SUGGESTION,
                getString(R.string.confirm_location_title))
        }
    }

    private fun setAdapterItems(addressMap: HashMap<Int, ArrayList<RecyclerViewDataInterface>>?) {
        if (addressMap == null) return
        binding.progressContainer.visibility = View.GONE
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
            else -> {
                binding.rvSearchAddress.visibility = View.GONE
            }
        }
    }

    private fun finishBottomSheetActivity() {
        (activity as? AppCompatActivity)?.finish()
    }

    private fun setListener() {
        binding.crossButton.setOnClickListener {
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

    companion object {
        @JvmStatic
        fun newInstance(bundle: Bundle?) =
            SearchAddressBottomSheet().apply {
                arguments = bundle ?: Bundle()
            }
    }

    override fun onEditLocationClicked(data: Address) {
        super.onEditLocationClicked(data)
        AddressUtils.openMapActivity(activity,data,MapEntrySource.EDIT_ADDRESS, getString(R.string.edit_address_title))
    }

    override fun onAddAddressClick() {
        super.onAddAddressClick()
        val location = LocationHelper.getCurrentLatLng()
        AddressUtils.openMapActivity(context,Address(
            lat = location.latitude,
            lon = location.longitude
        ),MapEntrySource.ADD_ADDRESS, getString(R.string.add_address))
    }

    override fun onDetectCurrentLocationClick(flow: String) {
        super.onDetectCurrentLocationClick(flow)
        (activity as? BaseLocationActivity<*>)?.detectLocation(
            object : DeviceLocation.DeviceLocationResultCallback {
                override fun gotLocation(location: Location?) {
                    location?.let {
                        AddressUtils.openMapActivity(activity, Address(
                            lat = it.latitude,
                            lon = it.longitude
                        ),MapEntrySource.USE_CURRENT_LOCATION, getString(R.string.confirm_location_title))
                    } ?: run {
                        context?.showGrofersToast("device location fetch failed")
                    }
                }

                override fun showLoader() {
                    viewModel.showLoader(true)
                }

                override fun hideLoader() {}

                override fun failed() {
                    viewModel.showLoader(false)
                    context?.showGrofersToast("device location fetch failed")
                }

            },
            DeviceLocation.LocationUpdateType.ONE_SHOT
        )
    }

    override fun onAddressClick(data: Address) {
        super.onAddressClick(data)
        when (data.type) {
            ViewHolderType.SAVED_LOCATION_ITEM, ViewHolderType.RECENT_LOCATION_ITEM -> {
                when(starterConfig?.source) {
                    SearchAddressScreenSource.BASE_APP_MAP -> {
                        AddressUtils.openMapActivity(activity,data, MapEntrySource.RECENT_SEARCHES, getString(R.string.confirm_location_title))
                    }
                    else -> {
                        LocationHelper.onLocationChanged(
                            LocationAndAddress(
                                location = data.toLocationDetailsModel(),
                                address = data.toUserAddressModel()
                            )
                        )
                        AddressUtils.sendAddressToQuickGrocery(data)
                        finishBottomSheetActivity()
                    }
                }
            }
        }
    }

    override fun onSuggestedItemClicked(googlePLaceModal: GooglePlacesLocationObject) {
        super.onSuggestedItemClicked(googlePLaceModal)
        viewModel.fetchLocationInfo(googlePLaceModal, ViewHolderType.SUGGESTION_ITEM)
    }

    private fun showPageLoader() {
        binding.rvSearchAddress.visibility = View.GONE
        binding.progressContainer.visibility = View.VISIBLE
    }

    override fun onStop() {
        super.onStop()
        viewModel.showLoader(false)
    }
}
