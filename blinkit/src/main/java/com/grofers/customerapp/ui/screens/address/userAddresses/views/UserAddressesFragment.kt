package com.grofers.customerapp.ui.screens.address.userAddresses.views

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import com.grofers.customerapp.R
import com.grofers.customerapp.base.toolbar.BaseToolbarFragment
import com.grofers.customerapp.common.DisabledAnimationLinearLayoutManager
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.databinding.FragmentUserAddressesBinding
import com.grofers.customerapp.ui.screens.address.common.adapters.LocationSearchAdapter
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.ui.screens.address.searchAddress.RecyclerViewDiffCallback
import com.grofers.customerapp.ui.screens.address.userAddresses.UserAddressesViewModel
import com.grofers.customerapp.utils.AddressUtils
import com.mindorks.framework.mvvm.ViewModelProviderFactory
import com.zomato.ui.atomiclib.utils.rv.mvvm.RecyclerViewDataInterface

/**
 * Created by Himanshu Yadav
 */

class UserAddressesFragment : BaseToolbarFragment<FragmentUserAddressesBinding>(),
    LocationSearchAdapter.LocationInteraction {

    private var locationSearchAdapter: LocationSearchAdapter? = null

    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FragmentUserAddressesBinding
        get() = FragmentUserAddressesBinding::inflate

    private val viewModel: UserAddressesViewModel by lazy {
        val supplier: Supplier<UserAddressesViewModel> = Supplier<UserAddressesViewModel> {
            UserAddressesViewModel(
                LocationRepo()
            )
        }
        ViewModelProvider(
            requireActivity(),
            ViewModelProviderFactory(UserAddressesViewModel::class.java, supplier)
        ).get(
            UserAddressesViewModel::class.java
        )
    }

    override fun setup() {
        initView()
        initObserver()
        initListeners()
        setUpRecyclerView()
        viewModel.fetchUserAddresses()
    }

    private fun initView() {
        binding.progressContainer.visibility = View.VISIBLE
        binding.userAddressRV.visibility = View.GONE
    }

    private fun setUpRecyclerView() {
        locationSearchAdapter = LocationSearchAdapter(this)
        binding.userAddressRV.layoutManager = DisabledAnimationLinearLayoutManager(context)
        binding.userAddressRV.adapter = locationSearchAdapter
    }

    private fun initObserver() {
        viewModel.userAddressesLiveData.observe(viewLifecycleOwner) { addressList ->
            binding.progressContainer.visibility = View.GONE
            when {
                addressList.addresses.isNullOrEmpty() -> {
                    binding.emptyResultsContainer.visibility = View.VISIBLE
                    binding.userAddressRV.visibility = View.GONE
                }
                else -> {
                    binding.emptyResultsContainer.visibility = View.GONE
                    binding.userAddressRV.visibility = View.VISIBLE
                    val addressItems = arrayListOf<RecyclerViewDataInterface>().apply {
                        add(AddressUtils.myAddressItem)
                        add(AddressUtils.addNewAddressItem)
                        addAll(addressList.addresses ?: listOf())
                    }
                    locationSearchAdapter?.let {
                        val diffResult = DiffUtil.calculateDiff(RecyclerViewDiffCallback(it.items, addressItems))
                        locationSearchAdapter?.clearItems()
                        locationSearchAdapter?.setItems(addressItems)
                        diffResult.dispatchUpdatesTo(it)
                    }
                }
            }
        }

        viewModel.deleteAddressLiveData.observe(viewLifecycleOwner) { deletedAddressId ->
            deletedAddressId?.let { deleteId ->
                locationSearchAdapter?.removeItem(locationSearchAdapter?.items?.find {
                    (it as? Address)?.id == deleteId.toInt()
                })
                onEmptyAddressList()
                context.showGrofersToast(getString(R.string.address_deleted))
            } ?: run {
                context.showGrofersToast(getString(R.string.error_try_again))
            }
        }
    }

    private fun onEmptyAddressList() {
        if (locationSearchAdapter?.items?.find { it is Address } == null) {
            locationSearchAdapter?.clearItems()
            binding.emptyResultsContainer.visibility = View.VISIBLE
            binding.userAddressRV.visibility = View.GONE
        }
    }

    private fun initListeners() {
        binding.addAddressButton1.setOnClickListener {
            context.showGrofersToast("Add Address (Empty)")
        }
    }

    override fun onAddAddressClick() {
        super.onAddAddressClick()
        val location = LocationHelper.getPreviousLatLng()
        AddressUtils.openMapActivity(context,Address(
            lat = location.latitude,
            lon = location.longitude
        ),MapEntrySource.ADD_ADDRESS_WITHOUT_REFRESH, getString(R.string.add_address))
    }

    override fun onEditLocationClicked(data: Address) {
        super.onEditLocationClicked(data)
        AddressUtils.openMapActivity(context,data,AddressUtils.getEditAddressEntrySource(data.id), getString(R.string.edit_address_title))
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

    override fun getInitialScreenTitle(): String = ""
}