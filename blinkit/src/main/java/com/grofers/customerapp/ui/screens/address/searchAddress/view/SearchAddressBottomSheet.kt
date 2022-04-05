package com.grofers.customerapp.ui.screens.address.searchAddress.view

import android.location.Location
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.FrameLayout
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.grofers.customerapp.base.BaseBottomSheetFragment
import com.grofers.customerapp.base.BaseLocationActivity
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.DeviceLocation
import com.grofers.customerapp.common.DisabledAnimationLinearLayoutManager
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.databinding.BottomSheetSearchAddressBinding
import com.grofers.customerapp.ui.screens.address.common.ViewHolderType
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.ui.screens.address.searchAddress.RecyclerViewDiffCallback
import com.grofers.customerapp.ui.screens.address.searchAddress.SearchAddressViewModel
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.isValidList
import com.grofers.quickdelivery.R
import com.grofers.quickdelivery.base.BaseActivity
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
import com.grofers.customerapp.R as BR
import com.zomato.ui.lib.R as ZR

class SearchAddressBottomSheet : BaseBottomSheetFragment<BottomSheetSearchAddressBinding>(),
    LocationSearchAdapter.LocationInteraction {
    private val heightFactor = 0.95
    private var searchAdapter: LocationSearchAdapter? = null
    private var showAllSavedAddress = false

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
        viewModel.fetchUserAddressesWithRecentSearches()
    }

    private fun setView() {
        binding.searchBar.setIconColorRes(ZR.color.sushi_green_700)
        binding.searchBar.setImeOptions(EditorInfo.IME_ACTION_DONE)
    }

    private fun setupRecyclerview() {
        binding.rvSearchAddress.visibility = View.GONE
        binding.progressContainer.visibility = View.VISIBLE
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
    }

    private fun setAdapterItems(addressMap: HashMap<Int, ArrayList<RecyclerViewDataInterface>>?) {
        if (addressMap == null) return

        binding.progressContainer.visibility = View.GONE
        val itemsToShow = getCuratedItems(addressMap)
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
            else -> {
                binding.rvSearchAddress.visibility = View.GONE
            }
        }
    }

    private fun getCuratedItems(addressMap: HashMap<Int, ArrayList<RecyclerViewDataInterface>>): List<RecyclerViewDataInterface> {
        val searchAddressItems: ArrayList<RecyclerViewDataInterface> = arrayListOf()
        searchAddressItems.add(AddressUtils.currentLocationItem)

        if (addressMap.containsKey(ViewHolderType.SAVED_LOCATION_ITEM) && addressMap[ViewHolderType.SAVED_LOCATION_ITEM].isValidList()) {
            searchAddressItems.add(AddressUtils.savedAddressHeader)
            var savedAddresses = addressMap[ViewHolderType.SAVED_LOCATION_ITEM] ?: listOf()
            when {
                !showAllSavedAddress && savedAddresses.size > AddressUtils.MAX_SAVED_ADDRESS_TO_SHOW -> {
                    savedAddresses = savedAddresses.subList(0, AddressUtils.MAX_SAVED_ADDRESS_TO_SHOW)
                    (savedAddresses.last() as? Address)?.showBottomSeparator = false
                    searchAddressItems.addAll(savedAddresses)
                    searchAddressItems.add(AddressUtils.seeMoreItem)
                }
                else -> {
                    savedAddresses.forEach { (it as? Address)?.showBottomSeparator = true }
                    searchAddressItems.addAll(savedAddresses)
                }
            }
        }

        if (addressMap.containsKey(ViewHolderType.RECENT_LOCATION_ITEM) && addressMap[ViewHolderType.RECENT_LOCATION_ITEM].isValidList()) {
            searchAddressItems.add(AddressUtils.recentSearchesHeader)
            searchAddressItems.addAll(addressMap[ViewHolderType.RECENT_LOCATION_ITEM] ?: listOf())
        }

        return searchAddressItems
    }

    private fun finishBottomSheetActivity() {
        (activity as? BaseActivity)?.finish()
    }

    private fun setListener() {
        binding.crossButton.setOnClickListener {
            onBottomSheetCancel()
        }

        binding.searchBar.setOnTextChangeListener(object : VSearchBar.Listener {
            override fun beforeTextChanged() {}

            override fun onTextChanged(text: String) {

            }

            override fun onTextCleared(clearedText: String) {

            }
        })
    }

    override fun getTheme(): Int {
        return R.style.QDCustomBottomSheetDialogTheme
    }

    override fun onCurrentLocationSnippetClicked(flow: String) {
        super.onCurrentLocationSnippetClicked(flow)
        (activity as? BaseLocationActivity<*>)?.detectLocation(
            detectLocationCallback,
            DeviceLocation.LocationUpdateType.ONE_SHOT
        )
    }

    override fun onSeeMoreButtonClicked() {
        super.onSeeMoreButtonClicked()
        showAllSavedAddress = true
        setAdapterItems(viewModel.curatedAddressMapLiveData.value)
    }

    override fun onDeleteLocationClicked(data: Address) {
        super.onDeleteLocationClicked(data)
        viewModel.deleteUserAddress(data)
    }

    override fun onAddressClick(data: Address) {
        super.onAddressClick(data)
        when(data.addressType) {
            ViewHolderType.SAVED_LOCATION_ITEM -> {

            }
            ViewHolderType.RECENT_LOCATION_ITEM -> {

            }
        }
    }

    private val detectLocationCallback = object : DeviceLocation.DeviceLocationResultCallback {
        override fun gotLocation(location: Location?) {
            context?.showGrofersToast("Open Map Screen: ${location?.latitude} and ${location?.longitude}")
        }
    }

    private fun setUpTitle() {
        binding.searchAddressTitle.setTextData(
            ZTextData.create(
                textData = TextData(
                    text = ResourceUtils.getString(BR.string.select_a_location),
                    font = TextSizeData(
                        weight = FontName.SEMI_BOLD,
                        size = VariationType.VARIATION_500
                    )
                ),
                textColorRes = ZR.color.sushi_black,
                textViewType = ZTextViewType.SEMIBOLD_500
            )
        )
    }
}