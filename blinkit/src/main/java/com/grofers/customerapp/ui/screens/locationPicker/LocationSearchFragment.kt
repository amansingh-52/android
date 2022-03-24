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
import com.grofers.customerapp.activities.ActivityHomeScreen
import com.grofers.customerapp.analyticsv2.screen.ScreenType
import com.grofers.customerapp.analyticsv2.screen.ScreenVisitTrackMode
import com.grofers.customerapp.baseclasses.SpacingConfigExtProvider
import com.grofers.customerapp.baseclasses.baseapi.BaseRvViewImpl
import com.grofers.customerapp.baseclasses.snippet.BLocationItemVR
import com.grofers.customerapp.baseclasses.snippet.ZTextViewItemVR
import com.grofers.customerapp.customviews.EditTextRegularFontKeyboard
import com.grofers.customerapp.customviews.IconTextView
import com.grofers.customerapp.extensions.makeGone
import com.grofers.customerapp.extensions.makeVisible
import com.grofers.customerapp.fragments.BaseBottomSheetFragment
import com.grofers.customerapp.locationService.LocationRepo
import com.grofers.customerapp.models.address.AddressList
import com.grofers.customerapp.singletons.DeviceLocation
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.customerapp.utils.CommonLib
import com.grofers.customerapp.utils.UIUtils.hideKeyboard
import com.zomato.ui.atomiclib.atom.ZButton
import kotlinx.android.synthetic.main.location_search_fragment.tv1
import kotlinx.android.synthetic.main.location_search_fragment.device_location_view
import java.io.IOException

class LocationSearchFragment : BaseBottomSheetFragment(){

    private var bottomSheetHeightPx = 0f
    private var heightFactor = 0.8f
    private val PERMISSION_OFF_TEXT = "location permission is off"
    private val LOCATION_OFF_TEXT = "device location is off"

    private val viewModel by lazy {
        LocationSearchVM.Factory(LocationRepo(), null).create(LocationSearchVM::class.java)
    }
    private var baseRvView: BaseRvViewImpl<AddressList>? = null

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

        baseRvView = BaseRvViewImpl(
                recyclerView = recyclerView,
                footerHandler = null,
                headerHandler = null,
                header = null,
                footer = null,
                owner = this,
                viewModel = viewModel,
                verticalRenders = mutableListOf(
                        ZTextViewItemVR(),
                        BLocationItemVR(viewModel),
                ),
                context = requireContext(),
                spacingConfigurationProvider = {
                    SpacingConfigExtProvider(
                            LocationItemSpacingHelper(it)
                    )
                }
        )
        setupListeners(view)
        baseRvView?.init()
        setObservers(view)
    }

    private fun setupLocationIntentText() {
        if ((activity as? ActivityHomeScreen)?.hasLocationPermission() == false){
            tv1.text = PERMISSION_OFF_TEXT
        } else if ((activity as? ActivityHomeScreen)?.isGpsTurnedOn == false) {
            tv1.text = LOCATION_OFF_TEXT
        } else {
            device_location_view.makeGone()
        }
    }

    private fun setCrossButtonVisibility(view: View, query : String){
        if (query.isNotEmpty()) {
            setVisibility(view, true)
        } else {
            setVisibility(view, false)
        }
    }

    private fun setObservers(view: View) {
        val recyclerView = view.findViewById<RecyclerView>(R.id.location_recycler_view)
        val progressView = view.findViewById<ProgressBar>(R.id.search_progress_view)
        val noItemsView = view.findViewById<ImageView>(R.id.no_address_view)

        viewModel.addressSelectionEventLd.observe(viewLifecycleOwner) {
            AddressUtils.trackLocationChanged(it)
            (activity as? ActivityHomeScreen)?.updateAddressInCart(it, AddressChangeType.MANUAL)
            dismiss()
        }

        viewModel.suggestionSelectionEventLd.observe(viewLifecycleOwner) {
            AddressUtils.trackLocationChanged(it)
            (activity as? ActivityHomeScreen)?.updateAddressInCart(it, AddressChangeType.MANUAL)
            dismiss()
        }

        viewModel.deviceLocationInfoLd.observe(viewLifecycleOwner) {
            (activity as? ActivityHomeScreen)?.updateAddressInCart(it, AddressChangeType.MANUAL)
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
                is IOException -> (activity as? ActivityHomeScreen)?.loadFragment(
                    null,
                    CommonLib.ID_NO_INTERNET,
                    CommonLib.TAG_NO_INTERNET
                )
                else -> (activity as? ActivityHomeScreen)?.loadFragment(
                    null,
                    CommonLib.ID_SERVER_ERROR,
                    CommonLib.TAG_SERVER_ERROR
                )
            }
        }
    }

    private fun setupListeners(view: View) {
        val editText = view.findViewById<EditTextRegularFontKeyboard>(R.id.search_edittext)
        val crossButton = view.findViewById<IconTextView>(R.id.ic_delete)
        val recyclerView = view.findViewById<RecyclerView>(R.id.location_recycler_view)
        val progressView = view.findViewById<ProgressBar>(R.id.search_progress_view)

        view.findViewById<ZButton>(R.id.button_view).setOnClickListener {
            (activity as? ActivityHomeScreen)?.detectLocation(object : DeviceLocation.DeviceLocationResultCallback {
                override fun gotLocation(location: Location?) {
                    if (location != null) {
                        viewModel.onDeviceLocationFetched(location)
                    } else {
                        (activity as? ActivityHomeScreen)?.showAToast("Device location fetching failed, retry or search fro a location")
                    }
                }
                override fun failed() {
                    (activity as? ActivityHomeScreen)?.showAToast("Device location fetching failed, retry or search fro a location")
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
                    (activity as? ActivityHomeScreen)?.hideKeyboard(editText)
                    hideKeyboard(editText)
                }
            }
        })
    }

    private fun setVisibility(view: View, visibility: Boolean) {
        when (visibility) {
            true -> {
                view.makeVisible()
            }
            false -> {
                view.makeGone()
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


    override fun getScreenVisitMode(): ScreenVisitTrackMode {
        return ScreenVisitTrackMode.AUTO
    }

    override fun getScreenType(): ScreenType {
        return ScreenType.LocationBottomSheet
    }
}