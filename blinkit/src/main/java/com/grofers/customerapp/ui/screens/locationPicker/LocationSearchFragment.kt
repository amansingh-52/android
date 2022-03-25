package com.grofers.customerapp.ui.screens.locationPicker

import android.location.Location
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.ProgressBar
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.grofers.customerapp.R
import com.grofers.customerapp.base.ViewBindingBottomSheetFragment
import com.grofers.customerapp.baseclasses.snippet.BLocationItemVR
import com.grofers.customerapp.baseclasses.snippet.ZTextViewItemVR
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.DeviceLocation
import com.grofers.customerapp.locationService.LocationRepo
import com.grofers.customerapp.ui.screens.home.HomeActivity
import com.grofers.customerapp.ui.screens.myAddresses.models.AddressList
import com.grofers.customerapp.utils.UIUtils.hideKeyboard
import com.grofers.quickdelivery.base.BaseRecyclerViewInitializerImpl
import com.grofers.quickdelivery.base.SpacingHelper
import com.zomato.ui.atomiclib.atom.ZButton
import kotlinx.android.synthetic.main.location_search_fragment.tv1
import java.io.IOException

class LocationSearchFragment : ViewBindingBottomSheetFragment<LocationSearchFragmentBinding>(){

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
        return CommonLib.convertPixelsToDp(bottomSheetHeightPx, context).toInt()
    }

    override fun getLayoutId(): Int {
        return R.layout.location_search_fragment
    }

    override fun getTheme(): Int {
        return R.style.Theme_NoWiredStrapInNavigationBar
    }

    override fun viewCreated(view: View, savedInstanceState: Bundle?) {
        setupLayoutHeight(view)
        val recyclerView = view.findViewById<RecyclerView>(R.id.location_recycler_view)
        recyclerView.setHasFixedSize(true)
        setupLocationIntentText()

        baseRvView = BaseRecyclerViewInitializerImpl(
            recyclerView = recyclerView,
            owner = this,
            viewModel = viewModel,
            verticalRenders = mutableListOf(
                ZTextViewItemVR(),
                BLocationItemVR(viewModel),
            ),
            spacingConfigurationProvider = ::getSpacingConfigProvider,
            activity = requireActivity()
        )
        setupListeners(view)
        setObservers(view)
    }

    private fun setupLocationIntentText() {
        if ((activity as? HomeActivity)?.hasLocationPermission() == false){
            binding.tv1.text = PERMISSION_OFF_TEXT
        } else if ((activity as? HomeActivity)?.isGpsTurnedOn == false) {
            binding.tv1.text = LOCATION_OFF_TEXT
        } else {
            setVisibility(binding.deviceLocationView, false)
        }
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

    private fun setObservers(view: View) {
        val recyclerView = view.findViewById<RecyclerView>(R.id.location_recycler_view)
        val progressView = view.findViewById<ProgressBar>(R.id.search_progress_view)
        val noItemsView = view.findViewById<ImageView>(R.id.no_address_view)

        viewModel.addressSelectionEventLd.observe(viewLifecycleOwner) {
//            (activity as? HomeActivity)?.updateAddressInCart(it, AddressChangeType.MANUAL)
            dismiss()
        }

        viewModel.suggestionSelectionEventLd.observe(viewLifecycleOwner) {
//            (activity as? HomeActivity)?.updateAddressInCart(it, AddressChangeType.MANUAL)
            dismiss()
        }

        viewModel.deviceLocationInfoLd.observe(viewLifecycleOwner) {
//            (activity as? HomeActivity)?.updateAddressInCart(it, AddressChangeType.MANUAL)
            dismiss()
        }

        viewModel.progressViewLd.observe(viewLifecycleOwner) {
            setVisibility(progressView, it)
            when (it) {
                true -> {
                    setVisibility(recyclerView, false)
                    setVisibility(noItemsView, false)
                }
                false -> {
                }
            }
        }

        viewModel.curatedListRvLd.observe(viewLifecycleOwner) {
            if (it?.isNotEmpty() == true) {
                setVisibility(recyclerView, true)
                setVisibility(noItemsView, false)
            } else if (it != null) {
                setVisibility(recyclerView, false)
                setVisibility(noItemsView, true)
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

    private fun setupListeners(view: View) {
        val editText = binding.searchEdittext
        val crossButton = binding.icDelete
        val recyclerView = binding.locationRecyclerView
        val progressView = binding.searchProgressView

        view.findViewById<ZButton>(R.id.button_view).setOnClickListener {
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
                    setVisibility(progressView, true)
                }
                override fun hideLoader() {
                    setVisibility(progressView, false)
                }
            }, DeviceLocation.LocationUpdateType.ONE_SHOT)
        }

        crossButton.setOnClickListener{
            editText.setText("")
            viewModel.resetSearchResults()
            setVisibility(crossButton, false)
        }

        editText.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    viewModel.onSearchQueryChanged(s.toString())
                    setCrossButtonVisibility(crossButton, s.toString())
                }

                override fun afterTextChanged(s: Editable?) {

                }

            }
        )

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    (activity as? HomeActivity)?.hideKeyboard(binding.searchEdittext)
                    hideKeyboard(binding.searchEdittext)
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

    private fun setupLayoutHeight(view: View) {
        val params = FrameLayout.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
        params.height = bottomSheetHeightPx.toInt()
        view.layoutParams = params
    }

    override fun modifyBottomSheetBehaviour(mBehavior: BottomSheetBehavior<View>) {
        super.modifyBottomSheetBehaviour(mBehavior)
        isCancelable = false
        mBehavior.isDraggable = false
    }

    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> LocationSearchFragmentBinding
        get() = LocationSearchFragmentBinding::inflate

    override fun setup() {
        baseRvView?.init()
    }
}