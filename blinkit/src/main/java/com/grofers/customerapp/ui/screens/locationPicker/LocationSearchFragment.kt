package com.grofers.customerapp.ui.screens.locationPicker

import android.location.Location
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseBottomSheetFragment
import com.grofers.customerapp.base.ViewBindingBottomSheetFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.DeviceLocation
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.databinding.LocationSearchFragmentBinding
import com.grofers.customerapp.ui.screens.home.HomeActivity
import com.grofers.customerapp.ui.screens.myAddresses.models.AddressList
import com.grofers.quickdelivery.base.BaseRecyclerViewInitializerImpl
import com.grofers.quickdelivery.base.SpacingHelper
import com.grofers.quickdelivery.common.helpers.AddressAndLocationHelper
import com.grofers.quickdelivery.common.helpers.LocationAndAddress
import com.zomato.ui.atomiclib.atom.ZButton
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter
import java.io.IOException

class LocationSearchFragment : BaseBottomSheetFragment<LocationSearchFragmentBinding>(){

    private var bottomSheetHeightPx = 0f
    private var heightFactor = 0.8f
    private val PERMISSION_OFF_TEXT = "location permission is off"
    private val LOCATION_OFF_TEXT = "device location is off"

    private val viewModel by lazy {
        LocationSearchVM.Factory(LocationRepo(), null).create(LocationSearchVM::class.java)
    }
    private var baseRvView: BaseRecyclerViewInitializerImpl<AddressList>? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        bottomSheetHeightPx = CommonLib.getScreenHeight(context)*heightFactor
        return super.onCreateView(inflater, container, savedInstanceState)
    }

    override fun getPeekHeight(): Int {
        return bottomSheetHeightPx.toInt()
    }

    override fun modifyBottomSheetBehaviour(mBehavior: BottomSheetBehavior<View>) {
        super.modifyBottomSheetBehaviour(mBehavior)
        isCancelable = false
        mBehavior.isDraggable = false
    }

    override fun afterViewCreated() {
        super.afterViewCreated()
        setupLayoutHeight()
        binding.locationRecyclerView.setHasFixedSize(true)
        setupLocationIntentText()

        baseRvView = BaseRecyclerViewInitializerImpl(
            recyclerView = binding.locationRecyclerView,
            owner = this,
            viewModel = viewModel,
            verticalRenders = mutableListOf(
                ZTextViewItemVR(),
                BLocationItemVR(viewModel),
            ),
            spacingConfigurationProvider = ::getSpacingConfigProvider,
            activity = requireActivity()
        )
        setupListeners()
        setObservers()
        baseRvView?.init()
    }

    private fun setupLocationIntentText() {
//        if ((activity as? HomeActivity)?.hasLocationPermission() == false){
//            binding.tv1.text = PERMISSION_OFF_TEXT
//        } else if ((activity as? HomeActivity)?.isGpsTurnedOn == false) {
//            binding.tv1.text = LOCATION_OFF_TEXT
//        } else {
//            setVisibility(binding.deviceLocationView, false)
//        }
    }

    private fun setCrossButtonVisibility(view: View, query : String){
        if (query.isNotEmpty()) {
            setVisibility(view, true)
        } else {
            setVisibility(view, false)
        }
    }

    override fun getSpacingHelper(adapter: UniversalAdapter): SpacingHelper {
        return LocationItemSpacingHelper(adapter)
    }

    private fun setObservers() {
        viewModel.addressSelectionEventLd.observe(viewLifecycleOwner) {
            AddressAndLocationHelper.updateUserAddress(it)
            LocationHelper.onLocationChanged(LocationAndAddress(it.location, it))
            dismiss()
            (activity as? HomeActivity)?.openFeed()
        }

        viewModel.suggestionSelectionEventLd.observe(viewLifecycleOwner) {
            AddressAndLocationHelper.updateUserLocation(it)
            LocationHelper.onLocationChanged(LocationAndAddress(it, null))
            dismiss()
            (activity as? HomeActivity)?.openFeed()
        }

        viewModel.deviceLocationInfoLd.observe(viewLifecycleOwner) {
            AddressAndLocationHelper.updateUserLocation(it)
            LocationHelper.onLocationChanged(LocationAndAddress(it, null))
            dismiss()
            (activity as? HomeActivity)?.openFeed()
        }

        viewModel.progressViewLd.observe(viewLifecycleOwner) {
            setVisibility(binding.searchProgressView, it)
            when (it) {
                true -> {
                    setVisibility(binding.locationRecyclerView, false)
                    setVisibility(binding.noAddressView, false)
                }
                false -> {
                }
            }
        }

        viewModel.isListEmptyLd.observe(viewLifecycleOwner) {
            when (it) {
                false -> {
                    setVisibility(binding.locationRecyclerView, true)
                    setVisibility(binding.noAddressView, false)
                }
                true -> {
                    setVisibility(binding.locationRecyclerView, false)
                    setVisibility(binding.noAddressView, true)
                }
            }
        }

        viewModel.apiFailureLd.observe(viewLifecycleOwner) {
            dismiss()
            when (it) {
                is IOException -> (activity as? HomeActivity)?.loadFragment(
                    null,
                    CommonLib.ID_NO_INTERNET,
                    CommonLib.TAG_NO_INTERNET
                )
                else -> (activity as? HomeActivity)?.loadFragment(
                    null,
                    CommonLib.ID_SERVER_ERROR,
                    CommonLib.TAG_SERVER_ERROR
                )
            }
        }
    }

    private fun setupListeners() {
        binding.buttonView.setOnClickListener {
            (activity as? HomeActivity)?.detectLocation(object : DeviceLocation.DeviceLocationResultCallback {
                override fun gotLocation(location: Location?) {
                    if (location != null) {
                        viewModel.onDeviceLocationFetched(location)
                    } else {
                        (activity as? HomeActivity)?.showAToast("Device location fetching failed, retry or search fro a location")
                    }
                }
                override fun failed() {
                    (activity as? HomeActivity)?.showAToast("Device location fetching failed, retry or search fro a location")
                }
                override fun showLoader() {
                    setVisibility(binding.searchProgressView, true)
                }
                override fun hideLoader() {
                    setVisibility(binding.searchProgressView, false)
                }
            }, DeviceLocation.LocationUpdateType.ONE_SHOT)
        }

        binding.icDelete.setOnClickListener{
            binding.searchEdittext.setText("")
            viewModel.resetSearchResults()
            setVisibility(binding.icDelete, false)
        }

        binding.searchEdittext.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    viewModel.onSearchQueryChanged(s.toString())
                    setCrossButtonVisibility(binding.icDelete, s.toString())
                }

                override fun afterTextChanged(s: Editable?) {

                }

            }
        )

        binding.locationRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    (activity as? HomeActivity)?.hideKeyboard(binding.searchEdittext)
//                    hideKeyboard(binding.searchEdittext)
                }
            }
        })
    }

    private fun setVisibility(view: View, visibility: Boolean) {
        when (visibility) {
            true -> {
                view.visibility = View.VISIBLE
            }
            false -> {
                view.visibility = View.GONE
            }
        }
    }

    private fun setupLayoutHeight() {
        val params = FrameLayout.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
        params.height = bottomSheetHeightPx.toInt()
        binding.root.layoutParams = params
    }

    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> LocationSearchFragmentBinding
        get() = LocationSearchFragmentBinding::inflate
}