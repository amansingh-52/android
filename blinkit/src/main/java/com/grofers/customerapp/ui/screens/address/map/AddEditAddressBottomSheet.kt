package com.grofers.customerapp.ui.screens.address.map

import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.base.viewmodel.factory.ViewModelProviderFactory
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseBottomSheetFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.visibleGoneIf
import com.grofers.customerapp.databinding.AddEditAddressBottomSheetBinding
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.grofers.customerapp.common.models.application.FetchConfigState
import com.grofers.customerapp.ui.screens.address.common.models.AddressLabel
import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.zomato.android.zcommons.baseinterface.KeyboardVisibilityListener
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.sushilib.atoms.drawables.SushiIconDrawable
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZIconData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.molecules.ZTextInputField
import com.zomato.ui.atomiclib.utils.setTextData

class AddEditAddressBottomSheet : BaseBottomSheetFragment<AddEditAddressBottomSheetBinding>() {
    private var bottomSheetHeightPx = 0f
    private var _curAddress: Address? = null
    private var _mapEntrySource: MapEntrySource? = null
    private var heightFactor = 0.8f
    private var _mapVM: MapVM? = null
    private var isKeyboardShown: Boolean = false
    private var _labelWithViewMap: MutableMap<AddressLabel, View> = mutableMapOf()
    private var selectedLabel: AddressLabel? = null
    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> AddEditAddressBottomSheetBinding
        get() = AddEditAddressBottomSheetBinding::inflate

    private val imm: InputMethodManager? by lazy {
        context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager?
    }

    private val keyboardVisibilityListener = object : KeyboardVisibilityListener {
        override fun onKeyboardShown() {
            _mapVM?.onKeyboardVisibilityChange(true)
        }

        override fun onKeyboardHidden() {
            _mapVM?.onKeyboardVisibilityChange(false)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bottomSheetHeightPx = CommonLib.getScreenHeight(context) * heightFactor
        (activity as? MapActivity)?.setKeyboardListener(keyboardVisibilityListener)
        return super.onCreateView(inflater, container, savedInstanceState)
    }

    override fun getScreenVisitMode(): ScreenVisitTrackMode {
        return ScreenVisitTrackMode.AUTO
    }

    override fun getScreenEventName(): String? {
        return ScreenEventName.AddEditAddress.event
    }

    private fun initLabelWithViewMap() {
        _labelWithViewMap[AddressLabel.HOME] = binding.btnNicknameHome
        _labelWithViewMap[AddressLabel.OFFICE] = binding.btnNicknameOffice
        _labelWithViewMap[AddressLabel.HOTEL] = binding.btnNicknameHotel
        _labelWithViewMap[AddressLabel.OTHERS] = binding.btnNicknameOthers
    }

    private fun unpackArguments() {
        _curAddress = arguments?.getSerializable(CommonLib.BundleConstants.ADDRESS) as? Address
        _mapEntrySource =
            arguments?.getSerializable(CommonLib.BundleConstants.MAP_ENTRY_SOURCE) as? MapEntrySource
    }

    override fun modifyBottomSheetBehaviour(mBehavior: BottomSheetBehavior<View>) {
        super.modifyBottomSheetBehaviour(mBehavior)
        mBehavior.isDraggable = false
    }

    override fun afterViewCreated() {
        super.afterViewCreated()
        initHeader()
        unpackArguments()
        initLabelWithViewMap()
        setClickListeners()
        updateViews()
        setupViewModel()
        observeKeyBoardVisibility()
        observeAddEditAddressApiResponse()
    }


    private fun updateLayoutHeight(value: Boolean) {
        (binding.mainLayout.layoutParams as? ConstraintLayout.LayoutParams)?.let {
            if (value) {
                it.matchConstraintMaxHeight = getDialogHeight()
            } else {
                it.matchConstraintMaxHeight = ConstraintLayout.LayoutParams.WRAP_CONTENT
            }
            binding.mainLayout.layoutParams = it
        }
    }

    private fun getDialogHeight(): Int {
        val visibleBounds = Rect()
        binding.mainLayout.getWindowVisibleDisplayFrame(visibleBounds)
        val height = visibleBounds.bottom - visibleBounds.top
        return (height * heightFactor).toInt()
    }

    private fun observeKeyBoardVisibility() {
        _mapVM?.keyboardVisibilityLD?.observe(viewLifecycleOwner) {
            isKeyboardShown = it
            updateLayoutHeight(it)
        }
    }

    private fun initHeader() {
        binding.header.setTextData(
            ZTextData.create(
                textData = TextData(
                    text = ResourceUtils.getString(R.string.enter_complete_address),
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

    override fun getPeekHeight(): Int {
        return bottomSheetHeightPx.toInt()
    }

    private fun updateViews() {
        when (_mapEntrySource) {
            MapEntrySource.ADD_ADDRESS_WITH_REFRESH, MapEntrySource.ADD_ADDRESS_WITHOUT_REFRESH -> {
                updateLabelOnTouch(AddressLabel.HOME)
                getRecipientName()?.let {
                    binding.recipientName.editText.setText(it)
                }
            }
            MapEntrySource.EDIT_ADDRESS_WITH_REFRESH, MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH -> {
                val currentLabel: AddressLabel = when (_curAddress?.label) {
                    AddressLabel.HOME.label -> AddressLabel.HOME
                    AddressLabel.OFFICE.label -> AddressLabel.OFFICE
                    AddressLabel.HOTEL.label -> AddressLabel.HOTEL
                    AddressLabel.OTHERS.label -> AddressLabel.OTHERS
                    else -> AddressLabel.OTHERS
                }
                updateLabelOnTouch(currentLabel)
                binding.line1.editText.setText(_curAddress?.addressLineFirst)
                binding.line2.editText.setText(_curAddress?.addressLineSecond)
                binding.recipientName.editText.setText(_curAddress?.name)
            }
            else -> {
            }
        }
        binding.line1.requestFocus()
        if (!isKeyboardShown) {
            imm?.showSoftInput(
                binding.line1.editText,
                InputMethodManager.SHOW_IMPLICIT
            )
        }
    }

    override fun getTheme(): Int {
        return R.style.QDCustomBottomSheetDialogTheme
    }

    private fun updateLabelOnTouch(label: AddressLabel) {
        selectedLabel = label

        AddressLabel.values().forEach {
            when (it == label) {
                true -> {
                    _labelWithViewMap[it]?.background =
                        ResourceUtils.getDrawable(R.drawable.all_rounded_grg8_8dp)
                }
                false -> {
                    _labelWithViewMap[it]?.background =
                        ResourceUtils.getDrawable(R.drawable.all_rounded_white_grey_border)
                }
            }
        }
        if (label == AddressLabel.OTHERS && !_curAddress?.label.isNullOrBlank()) {
            binding.othersTextInput.editText.setText(_curAddress?.label)
            binding.btnNicknameHome.visibleGoneIf(false)
            binding.btnNicknameOffice.visibleGoneIf(false)
            binding.btnNicknameHotel.visibleGoneIf(false)
            binding.othersTextInput.visibleGoneIf(true)
        }
    }

    private fun getRecipientName(): String? {
        if (!LocationHelper.getRecipientsName().isNullOrEmpty()) {
            return LocationHelper.getRecipientsName()
        }
        return PreferencesManager.get(CommonLib.SharedPrefsKeys.USER_NAME, "")
            .takeIf { it.isNotEmpty() }
    }

    private fun setClickListeners() {
        binding.btnNicknameHome.setOnClickListener {
            updateLabelOnTouch(AddressLabel.HOME)
        }
        binding.btnNicknameOffice.setOnClickListener {
            updateLabelOnTouch(AddressLabel.OFFICE)
        }
        binding.btnNicknameHotel.setOnClickListener {
            updateLabelOnTouch(AddressLabel.HOTEL)
        }
        binding.btnNicknameOthers.setOnClickListener {
            _labelWithViewMap.forEach { (addressLabel, view) ->
                when (addressLabel != AddressLabel.OTHERS) {
                    true -> {
                        view.visibleGoneIf(false)
                        binding.othersTextInput.visibleGoneIf(true)
                        binding.othersTextInput.clearFocus()
                    }
                    false -> {
                        updateLabelOnTouch(AddressLabel.OTHERS)
                        binding.othersTextInput.requestFocus()
                        if (!isKeyboardShown) {
                            imm?.showSoftInput(
                                binding.othersTextInput.editText,
                                InputMethodManager.SHOW_IMPLICIT
                            )
                        }
                    }
                }
            }
        }
        binding.crossIcon.setOnClickListener {
            imm?.hideSoftInputFromWindow(binding.root.windowToken, 0)
            dismiss()
        }
        binding.othersTextInput.setCrossClickListener(
            object : ZTextInputField.CrossClickListener {
                override fun onCrossClicked(text: String) {
                    if (text.isNotEmpty()) {
                        binding.othersTextInput.requestFocus()
                        binding.othersTextInput.editText.setText("")
                    } else {
                        binding.othersTextInput.clearFocus()
                        imm?.hideSoftInputFromWindow(binding.othersTextInput.windowToken, 0)
                        toggleOthersTextInput(true)
                        updateLabelOnTouch(AddressLabel.HOME)
                    }
                }
            }
        )



        binding.line1.setEditTextFocusListener { p0, p1 ->
            if (p1 && binding.othersTextInput.editText.text.isNullOrBlank()) {
                toggleOthersTextInput(true)
            }
        }

        binding.line2.setEditTextFocusListener { p0, p1 ->
            if (p1 && binding.othersTextInput.editText.text.isNullOrBlank()) {
                toggleOthersTextInput(true)
            }
        }
        binding.recipientName.setEditTextFocusListener { p0, p1 ->
            if (p1 && binding.othersTextInput.editText.text.isNullOrBlank()) {
                toggleOthersTextInput(true)
            }
        }

        binding.line1.apply {
            setTextWatcher(getEditTextWatcher(this))
            setCrossClickListener(
                object : ZTextInputField.CrossClickListener {
                    override fun onCrossClicked(text: String) {
                        editText.setText("")
                    }
                }
            )
        }
        binding.line2.apply {
            setTextWatcher(getEditTextWatcher(this))
            setCrossClickListener(
                object : ZTextInputField.CrossClickListener {
                    override fun onCrossClicked(text: String) {
                        editText.setText("")
                    }
                }
            )
        }
        binding.recipientName.apply {
            setTextWatcher(getEditTextWatcher(this))
            setCrossClickListener(
                object : ZTextInputField.CrossClickListener {
                    override fun onCrossClicked(text: String) {
                        editText.setText("")
                    }
                }
            )
        }
        binding.saveAddress.setOnClickListener {
            when (areInputFieldsValidated()) {
                true -> {
                    enterAddressDetailClicked()
                    imm?.hideSoftInputFromWindow(binding.root.windowToken, 0)
                    _curAddress?.apply {
                        addressLineFirst = binding.line1.editText.text.toString()
                        addressLineSecond = binding.line2.editText.text.toString()
                        name = binding.recipientName.editText.text.toString()
                        selectedLabel?.label?.let {
                            label = if (it.equals(AddressLabel.OTHERS.label)) {
                                if (binding.othersTextInput.getInputText().isNullOrBlank()) {
                                    it
                                } else {
                                    binding.othersTextInput.getInputText().toString()
                                }
                            } else {
                                it
                            }
                        }
                        when (_mapEntrySource) {
                            MapEntrySource.ADD_ADDRESS_WITH_REFRESH -> {
                                LocationHelper.onLocationChanged(this)
                                _mapVM?.saveUserAddress(this)
                            }
                            MapEntrySource.ADD_ADDRESS_WITHOUT_REFRESH -> {
                                _mapVM?.saveUserAddress(this)
                            }
                            MapEntrySource.EDIT_ADDRESS_WITH_REFRESH -> {
                                LocationHelper.onLocationChanged(this)
                                _mapVM?.editUserAddress(this)
                            }
                            MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH -> {
                                _mapVM?.editUserAddress(this)
                            }
                            else -> {
                            }
                        }
                    }
                }
                false -> {
                }
            }
        }
    }

    private fun enterAddressDetailClicked() {
        val properties = hashMapOf<String, Any?>()
        //TODO Add POI Attributes
//        properties[EventConstants.Key.POI_ID] = if (poiData?.poiId != null && poiData.poiId != -1) poiData.poiId else EventConstants.Value.DUMMY_INT
//        properties[EventConstants.Key.POI_NAME] = if (poiData?.poiName != null && poiData.poiName != "") poiData.poiName else EventConstants.Value.DUMMY_STRING
        properties["event_name"] =
            EventConstants.Name.ENTER_ADDRESS_DETAILS + EventConstants.Name.CLICKED_SUFFIX
        InteractionAnalytics.trackClick(properties)
    }

    fun toggleOthersTextInput(value: Boolean) {
        binding.btnNicknameHome.visibleGoneIf(value)
        binding.btnNicknameOffice.visibleGoneIf(value)
        binding.btnNicknameHotel.visibleGoneIf(value)
        binding.othersTextInput.visibleGoneIf(!value)
    }

    private fun areInputFieldsValidated(): Boolean {
        var isValidationSuccessful = true
        when (binding.line1.editText.text?.isBlank()) {
            true -> {
                isValidationSuccessful = false
                binding.line1.error = "Please enter your specific details"
            }
            false -> {
                binding.line1.error = ""
            }
        }
        when (binding.line2.editText.text?.isBlank()) {
            true -> {
                isValidationSuccessful = false
                binding.line2.error = "Please enter your nearby landmark"
            }
            false -> {
                binding.line2.error = ""
            }
        }
        when (binding.recipientName.editText.text?.isBlank()) {
            true -> {
                isValidationSuccessful = false
                binding.recipientName.error = "Please enter your name"
            }
            false -> {
                binding.recipientName.error = ""
            }
        }
        return isValidationSuccessful
    }

    private fun observeAddEditAddressApiResponse() {
        _mapVM?.addEditAddressLd?.observe(viewLifecycleOwner) {
            trackDeliveryAddressAdded()
            onAddressSelectionCompleted(it)
        }
    }

    private fun setCrossButtonVisibility(view: ZTextInputField, query: Editable?) {
        val iconData = ZIconData.create(
            icon = ResourceUtils.getString(R.string.icon_cross_filled)
        )
        val show = !query.isNullOrEmpty()
        view.editText.apply {
            if (show) {
                setCompoundDrawablesRelativeWithIntrinsicBounds(
                    null,
                    null,
                    SushiIconDrawable.Builder(requireContext())
                        .setIconChar(iconData.icon)
                        .setIconSize(ResourceUtils.getDimensionPixelSize(R.dimen.dimen_16))
                        .build(),
                    null,
                )
            } else {
                requestFocus()
                setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null, null)
            }
        }
    }


    private fun trackDeliveryAddressAdded() {
        val properties = hashMapOf<String, Any?>()
        properties["event_name"] = AnalyticsEvent.DeliveryAddressAdded.event
        InteractionAnalytics.trackClick(properties)
    }

    private fun onAddressSelectionCompleted(address: Address) {
        AddressUtils.updateAppLocation(address, _mapEntrySource, FetchConfigState.MANUAL_LOCATION_UPDATE)
        (activity as? AppCompatActivity)?.setResult(MapActivity.ADDRESS_CHANGED, Intent().apply {
            putExtras(Bundle().apply {
                putSerializable(CommonLib.BundleConstants.MAP_ENTRY_SOURCE, _mapEntrySource)
            })
        })
        (activity as? AppCompatActivity)?.finish()
    }

    private fun getEditTextWatcher(view: ZTextInputField): TextWatcher {
        return object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun afterTextChanged(p0: Editable?) {
                setCrossButtonVisibility(view, p0)
            }
        }
    }

    private fun setupViewModel() {
        val supplier = Supplier { MapVM(LocationRepo()) }
        _mapVM = ViewModelProvider(
            this,
            ViewModelProviderFactory(MapVM::class.java, supplier)
        ).get(MapVM::class.java)
    }

    override fun getBaseViewModel(): BaseViewModel? {
        return null
    }

    override fun getCustomScreenProperties(): HashMap<String, Any?>? {
        return null
    }

    override fun getScreenType(): ScreenType {
        return ScreenType.AddEditAddress
    }
}