package com.grofers.customerapp.ui.screens.address.map

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseBottomSheetFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.helpers.LocationHelper
import com.grofers.customerapp.common.visibleGoneIf
import com.grofers.customerapp.databinding.AddEditAddressBottomSheetBinding
import com.grofers.customerapp.ui.screens.address.common.models.Address
import com.grofers.customerapp.ui.screens.address.common.models.AddressLabel
import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.utils.AddressUtils
import com.mindorks.framework.mvvm.ViewModelProviderFactory
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.molecules.ZTextInputField

class AddEditAddressBottomSheet: BaseBottomSheetFragment<AddEditAddressBottomSheetBinding>() {
    private var bottomSheetHeightPx = 0f
    private var _curAddress: Address? = null
    private var _mapEntrySource: MapEntrySource? = null
    private var heightFactor = 0.7f
    private var _mapVM: MapVM? = null
    private var _labelWithViewMap: MutableMap<AddressLabel, View> = mutableMapOf()
    private var selectedLabel: AddressLabel? = null
    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> AddEditAddressBottomSheetBinding
        get() = AddEditAddressBottomSheetBinding::inflate

    private val imm: InputMethodManager? by lazy {
        context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager?
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bottomSheetHeightPx = CommonLib.getScreenHeight(context) * heightFactor
        return super.onCreateView(inflater, container, savedInstanceState)
    }

    private fun initLabelWithViewMap() {
        _labelWithViewMap[AddressLabel.HOME] = binding.btnNicknameHome
        _labelWithViewMap[AddressLabel.OFFICE] = binding.btnNicknameOffice
        _labelWithViewMap[AddressLabel.HOTEL] = binding.btnNicknameHotel
        _labelWithViewMap[AddressLabel.OTHERS] = binding.btnNicknameOthers
    }

    private fun unpackArguments() {
        _curAddress = arguments?.getSerializable(CommonLib.BundleConstants.ADDRESS) as? Address
        _mapEntrySource = arguments?.getSerializable(CommonLib.BundleConstants.MAP_ENTRY_SOURCE) as? MapEntrySource
    }

    override fun modifyBottomSheetBehaviour(mBehavior: BottomSheetBehavior<View>) {
        super.modifyBottomSheetBehaviour(mBehavior)
        mBehavior.isDraggable = false
    }

    override fun afterViewCreated() {
        super.afterViewCreated()
        setupLayoutHeight()
        unpackArguments()
        initLabelWithViewMap()
        updateViews()
        setupViewModel()
        setClickListeners()
    }

    private fun setupLayoutHeight() {
        val params = FrameLayout.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
        params.height = bottomSheetHeightPx.toInt()
        binding.root.layoutParams = params
    }

    override fun getPeekHeight(): Int {
        return bottomSheetHeightPx.toInt()
    }

    private fun updateViews() {
        _curAddress?.let {
            binding.locality.title.text = it.city
            binding.locality.subTitle.text = it.landmark
        } ?: run {
            binding.locality.root.visibleGoneIf(false)
        }
        when (_mapEntrySource) {
            MapEntrySource.ADD_ADDRESS_WITH_REFRESH, MapEntrySource.ADD_ADDRESS_WITHOUT_REFRESH -> {
                updateLabelOnTouch(AddressLabel.HOME)
            }
            MapEntrySource.EDIT_ADDRESS_WITH_REFRESH, MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH -> {
                val currentLabel: AddressLabel = when(_curAddress?.label) {
                    AddressLabel.HOME.label -> AddressLabel.HOME
                    AddressLabel.OFFICE.label -> AddressLabel.OFFICE
                    AddressLabel.HOTEL.label -> AddressLabel.HOTEL
                    AddressLabel.OTHERS.label -> AddressLabel.OTHERS
                    else -> AddressLabel.HOME
                }
                updateLabelOnTouch(currentLabel)
                binding.line1.editText.setText(_curAddress?.addressLineFirst)
                binding.line2.editText.setText(_curAddress?.addressLineSecond)
                binding.recipientName.editText.setText(_curAddress?.name)
            }
            else -> {}
        }
    }

    private fun updateLabelOnTouch(label: AddressLabel) {
        selectedLabel = label
        AddressLabel.values().forEach {
            when(it == label) {
                true -> {
                    _labelWithViewMap[it]?.background = ResourceUtils.getDrawable(R.drawable.all_rounded_grg8_8dp)
                }
                false -> {
                    _labelWithViewMap[it]?.background = ResourceUtils.getDrawable(R.drawable.all_rounded_white_grey_border)
                }
            }
        }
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
                        binding.othersTextInput.requestFocus()
                        imm?.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0)
                        binding.othersTextInput.visibleGoneIf(true)
                    }
                    false -> {
                        updateLabelOnTouch(AddressLabel.OTHERS)
                    }
                }
            }
        }
        binding.crossIcon.setOnClickListener {
            dismiss()
        }
        binding.othersTextInput.setCrossClickListener(
            object : ZTextInputField.CrossClickListener{
                override fun onCrossClicked(text: String) {
                    if (text.isNotEmpty()) {
                        binding.othersTextInput.requestFocus()
                        binding.othersTextInput.editText.setText("")
                    } else {
                        binding.othersTextInput.clearFocus()
                        imm?.hideSoftInputFromWindow(binding.othersTextInput.windowToken, 0)
                        binding.btnNicknameHome.visibleGoneIf(true)
                        binding.btnNicknameOffice.visibleGoneIf(true)
                        binding.btnNicknameHotel.visibleGoneIf(true)
                        binding.othersTextInput.visibleGoneIf(false)
                        updateLabelOnTouch(AddressLabel.HOME)
                    }
                }
            }
        )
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
                    _curAddress?.apply {
                        addressLineFirst = binding.line1.editText.text.toString()
                        addressLineSecond = binding.line2.editText.text.toString()
                        name = binding.recipientName.editText.text.toString()
                        label = selectedLabel?.label
                        when (_mapEntrySource) {
                            MapEntrySource.ADD_ADDRESS_WITH_REFRESH-> {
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
                            else -> {}
                        }
                    }
                    onAddressSelectionCompleted()
                }
                false -> {}
            }
        }
    }

    private fun areInputFieldsValidated(): Boolean {
        var isValidationSuccessful = true
        when (binding.line1.editText.text?.isEmpty()) {
            true -> {
                isValidationSuccessful = false
                binding.line1.error = "Please enter your specific details"
            }
            false -> {
                binding.line1.error = ""
            }
        }
        when (binding.line2.editText.text?.isEmpty()) {
            true -> {
                isValidationSuccessful = false
                binding.line2.error = "Please enter your nearby landmark"
            }
            false -> {
                binding.line2.error = ""
            }
        }
        when (binding.recipientName.editText.text?.isEmpty()) {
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

    private fun onAddressSelectionCompleted() {
        AddressUtils.updateAppLocation(address = _curAddress, source = _mapEntrySource)
        (activity as? AppCompatActivity)?.setResult(MapActivity.ADDRESS_CHANGED, Intent().apply {
            putExtras(Bundle().apply {
                putSerializable(CommonLib.BundleConstants.MAP_ENTRY_SOURCE, _mapEntrySource)
            })
        })
        (activity as? AppCompatActivity)?.finish()
    }

    private fun getEditTextWatcher(view: ZTextInputField): TextWatcher {
        return object : TextWatcher{
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                setCrossButtonVisibility(view, p0.toString())
            }
            override fun afterTextChanged(p0: Editable?) {}
        }
    }

    private fun setCrossButtonVisibility(view: ZTextInputField, query : String){
        // todo: fix me
//        val iconData = ZIconData.create(
//            icon = ResourceUtils.getString(R.string.iconfont_my_location_precise),
//            colorRes = R.color.red_ee0606,
//            size = 16
//        )
//        if (query.isNotEmpty()) {
//            iconData.let {
//                view.editText.setCompoundDrawables(null,null,SushiIconDrawable.Builder(requireContext())
//                    .setIconSizeRes(it.size ?: 12)
//                    .setIconChar(it.icon)
//                    .build(),null)
//            }
//        } else {
//            view.editText.setCompoundDrawables(null,null,null,null)
//        }
    }

    private fun setupViewModel() {
        val supplier = Supplier { MapVM(LocationRepo()) }
        _mapVM = ViewModelProvider(this, ViewModelProviderFactory(MapVM::class.java, supplier)).get(MapVM::class.java)
    }
}