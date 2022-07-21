package com.grofers.customerapp.ui.screens.address.userAddresses.views

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.LoadingErrorState
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.R
import com.grofers.customerapp.base.toolbar.BaseToolbarFragment
import com.grofers.customerapp.common.DisabledAnimationLinearLayoutManager
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.databinding.FragmentUserAddressesBinding
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlayType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.ProgressBarSizeType
import com.grofers.customerapp.ui.nitroerroroverlay.models.NitroOverlayData
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.ui.screens.address.searchAddress.RecyclerViewDiffCallback
import com.grofers.customerapp.ui.screens.address.userAddresses.UserAddressesViewModel
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.quickdelivery.base.ViewModelProviderFactory
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface

/**
 * Created by Himanshu Yadav
 */

class UserAddressesFragment : BaseToolbarFragment<FragmentUserAddressesBinding>(),
    LocationSearchAdapter.LocationInteraction {
    
    private var locationSearchAdapter: LocationSearchAdapter? = null

    override fun getInitialScreenTitle(): String = getString(R.string.my_addresses_title)
    
    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FragmentUserAddressesBinding
        get() = FragmentUserAddressesBinding::inflate
    
    private val viewModel: UserAddressesViewModel by lazy {
        val supplier: Supplier<UserAddressesViewModel> = Supplier<UserAddressesViewModel> {
            UserAddressesViewModel(LocationRepo())
        }
        ViewModelProvider(
            requireActivity(),
            ViewModelProviderFactory(UserAddressesViewModel::class.java, supplier)
        ).get(UserAddressesViewModel::class.java)
    }
    
    override fun setup() {
        setUpRecyclerView()
        initObservers()
    }
    
    override fun onResume() {
        super.onResume()
        viewModel.fetchUserAddresses()
    }
    
    private fun setUpRecyclerView() {
        locationSearchAdapter = LocationSearchAdapter(this)
        binding.rvUserAddress.layoutManager = DisabledAnimationLinearLayoutManager(context)
        binding.rvUserAddress.adapter = locationSearchAdapter
    }
    
    private fun initObservers() {
        viewModel.userAddressesLiveData.observe(viewLifecycleOwner) { addressList ->
            if (!addressList.addresses.isNullOrEmpty()) {
                val addressItems = arrayListOf<RecyclerViewDataInterface>().apply {
//                    add(AddressUtils.myAddressItem)
                    add(AddressUtils.addNewAddressItem)
                    addAll(addressList.addresses ?: listOf())
                }
                locationSearchAdapter?.let {
                    val diffResult =
                        DiffUtil.calculateDiff(RecyclerViewDiffCallback(it.items, addressItems))
                    locationSearchAdapter?.clearItems()
                    locationSearchAdapter?.setItems(addressItems)
                    diffResult.dispatchUpdatesTo(it)
                }
            }
        }
        
        viewModel.deleteAddressLiveData.observe(viewLifecycleOwner) { deletedAddressId ->
            deletedAddressId?.let { deletedId ->
                locationSearchAdapter?.removeItem(locationSearchAdapter?.items?.find {
                    (it as? Address)?.id == deletedId.toInt()
                })
                context.showGrofersToast(getString(R.string.address_deleted))
            } ?: run {
                context.showGrofersToast(getString(R.string.error_try_again))
            }
        }
        
        viewModel.loadingErrorOverlayDataType.observe(viewLifecycleOwner) {
            when (it.state) {
                LoadingErrorState.LOADING -> {
                    binding.rvUserAddress.visibility = View.GONE
                    binding.nitroOverlay.apply {
                        visibility = View.VISIBLE
                        setItem(NitroOverlayData().apply {
                            overlayType = OverlayType.PROGRESS_VIEW
                            overlaySizeType = OverlaySizeType.FULL_SCREEN
                            progressBarSizeType = ProgressBarSizeType.DEFAULT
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
            }
        }
    }
    
    override fun onAddAddressClick() {
        super.onAddAddressClick()
        val location = LocationHelper.getPreviousLatLng()
        AddressUtils.openMapActivity(
            activity, Address(
                lat = location.latitude,
                lon = location.longitude
            ), MapEntrySource.ADD_ADDRESS_WITHOUT_REFRESH, getString(R.string.add_address)
        )
    }
    
    override fun onEditLocationClicked(data: Address) {
        super.onEditLocationClicked(data)
        AddressUtils.openMapActivity(
            context,
            data,
            AddressUtils.getEditAddressEntrySource(data.id),
            getString(R.string.edit_address_title)
        )
    }
    
    override fun onDeleteLocationClicked(data: Address) {
        super.onDeleteLocationClicked(data)
        viewModel.deleteUserAddress(data.id.toString())
    }
    
    companion object {
        @JvmStatic
        fun newInstance(bundle: Bundle? = null) =
            UserAddressesFragment().apply {
                arguments = bundle ?: Bundle()
            }
    }

    override fun getBaseViewModel(): BaseViewModel? {
        return null
    }

    override fun getScreenVisitMode(): ScreenVisitTrackMode {
        return ScreenVisitTrackMode.AUTO
    }

    override fun getScreenEventName(): String {
        return ScreenEventName.UserAddressScreen.event
    }

    override fun getCustomScreenProperties(): HashMap<String, Any?>? {
        return null
    }

    override fun getScreenType(): ScreenType {
        return ScreenType.UserAddressScreen
    }
}