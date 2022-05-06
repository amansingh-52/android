package com.grofers.customerapp.ui.screens.address.locationPicker

import android.content.Context
import android.location.Location
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.recyclerview.widget.RecyclerView
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.base.BaseBottomSheetFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.DeviceLocation
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.showGrofersToast
import com.grofers.customerapp.databinding.LocationSearchFragmentBinding
import com.grofers.customerapp.ui.screens.address.common.models.AddressList
import com.grofers.customerapp.ui.screens.address.locationPicker.models.LatLon
import com.grofers.customerapp.ui.screens.home.HomeActivity
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.quickdelivery.base.BaseRecyclerViewInitializerImpl
import com.grofers.quickdelivery.base.BaseViewModel
import com.grofers.quickdelivery.base.SpacingHelper
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter
import dagger.hilt.android.AndroidEntryPoint
import java.io.IOException
import javax.inject.Inject

@AndroidEntryPoint
class LocationSearchFragment : BaseBottomSheetFragment<LocationSearchFragmentBinding>(){

    @Inject
    lateinit var placesClient: PlacesClient

    private var bottomSheetHeightPx = 0f
    private var heightFactor = 0.8f
    private val PERMISSION_OFF_TEXT = "location permission is off"
    private val LOCATION_OFF_TEXT = "device location is off"
    private var locationSelectedListener: LocationSelectedListener? = null

    private val viewModel by lazy {
        LocationSearchVM.Factory(LocationRepo(), null, placesClient).create(LocationSearchVM::class.java)
    }
    private var baseRvView: BaseRecyclerViewInitializerImpl<AddressList>? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        locationSelectedListener = context as? LocationSelectedListener
    }

    override fun getScreenVisitMode(): ScreenVisitTrackMode {
        return ScreenVisitTrackMode.AUTO
    }

    override fun getScreenEventName(): String? {
        return ScreenEventName.OnboardingLocationSearch.event
    }

    override fun getScreenType(): ScreenType {
        return ScreenType.OnboardingLocationSearch
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bottomSheetHeightPx = CommonLib.getScreenHeight(context) * heightFactor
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
            LocationHelper.onLocationChanged(it)
            AddressUtils.sendAddressToQdSdk(it)
            dismiss()
            locationSelectedListener?.startFetchingConfig(false, null)
        }

        viewModel.suggestionSelectionEventLd.observe(viewLifecycleOwner) {
            LocationHelper.onLocationChanged(it)
            AddressUtils.sendAddressToQdSdk(it)
            dismiss()
            locationSelectedListener?.startFetchingConfig(false, null)
        }

        viewModel.deviceLocationInfoLd.observe(viewLifecycleOwner) {
            LocationHelper.onLocationChanged(it)
            AddressUtils.sendAddressToQdSdk(it)
            dismiss()
            locationSelectedListener?.startFetchingConfig(false, null)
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
                    if (isInResumedState()) {
                        if (location != null) {
                            viewModel.onDeviceLocationFetched(location)
                        } else {
                            (activity as? HomeActivity)?.showGrofersToast("Device location fetching failed, retry or search fro a location")
                        }
                    }
                }
                override fun failed() {
                    if (isInResumedState()) {
                        (activity as? HomeActivity)?.showGrofersToast("Device location fetching failed, retry or search fro a location")
                    }
                }
                override fun showLoader() {
                    if (isInResumedState()) {
                        setVisibility(binding.searchProgressView, true)
                    }
                }
                override fun hideLoader() {
                    if (isInResumedState()) {
                        setVisibility(binding.searchProgressView, false)
                    }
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

    override fun onBottomSheetBackPress() {
        activity?.finish()
    }

    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> LocationSearchFragmentBinding
        get() = LocationSearchFragmentBinding::inflate

    override fun getBaseViewModel(): BaseViewModel? {
        return null
    }

    override fun getCustomScreenProperties(): HashMap<String, Any?>? {
        return null
    }
}

interface LocationSelectedListener {
    fun startFetchingConfig(shouldFetchNearestAddress: Boolean, previousLatLon: LatLon?)
}