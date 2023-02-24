package com.grofers.customerapp.ui.screens.feedingIndiaReceipt

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.blinkit.blinkitCommonsKit.base.ui.bottomsheet.ViewBindingBottomSheetFragment
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.utils.extensions.removeStartPadding
import com.blinkit.blinkitCommonsKit.utils.extensions.validateRegex
import com.blinkit.blinkitCommonsKit.utils.extensions.visibleIf
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants.Name.SUBMIT_SUFFIX
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.databinding.FeedingIndiaReceiptBottomSheetBinding
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.models.NoContentViewData
import com.grofers.quickdelivery.R
import com.grofers.quickdelivery.base.action.ActionManager
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.base.tracking.Constants.ClickSource
import com.grofers.quickdelivery.base.tracking.Constants.EVENT_NAME
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.helpers.Views.hideKeyboard
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.ButtonSize
import com.zomato.ui.atomiclib.annotations.ButtonType
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.annotations.ZTextViewType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.config.LayoutConfigData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.data.text.ZTextData
import com.zomato.ui.atomiclib.molecules.ZTextInputField
import com.zomato.ui.atomiclib.utils.dpToPX
import com.zomato.ui.atomiclib.utils.getColorFromData
import com.zomato.ui.atomiclib.utils.setCollapsibleRoundedCorners
import com.zomato.ui.atomiclib.utils.setIconData
import com.zomato.ui.atomiclib.utils.setMargin
import com.zomato.ui.atomiclib.utils.setMarginFromLayoutConfigData
import com.zomato.ui.atomiclib.utils.setTextData
import com.zomato.ui.atomiclib.utils.setTextDataWithMarkdown
import com.zomato.ui.lib.organisms.snippets.inputtext.InputTextDataType3
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FeedingIndiaReceiptBottomSheet :
    ViewBindingBottomSheetFragment<FeedingIndiaReceiptBottomSheetBinding>() {
    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FeedingIndiaReceiptBottomSheetBinding
        get() = FeedingIndiaReceiptBottomSheetBinding::inflate

    private val viewModel by viewModels<FeedingIndiaReceiptViewModel>()

    private val submittedLayoutHeight = 340
    private val notSubmittedLayoutHeight = 520

    private fun updateLayoutHeight() {
        (dialog as? BottomSheetDialog)?.behavior?.apply {
            isDraggable = false
            peekHeight =
                if (viewModel.isSubmittedFromPref) submittedLayoutHeight.dpToPX() else notSubmittedLayoutHeight.dpToPX()
        }
    }

    override fun getScreenVisitMode(): ScreenVisitTrackMode {
        return ScreenVisitTrackMode.AUTO
    }

    override fun getScreenEventName(): String {
        return ScreenEventName.FeedingIndiaBottomSheet.event
    }

    override fun getTheme(): Int {
        return R.style.QDCustomBottomSheetDialogTheme
    }

    override fun getBaseViewModel(): BaseViewModel {
        return viewModel
    }

    override fun getCustomScreenProperties(): HashMap<String, Any?>? {
        return null
    }

    override fun getScreenType(): ScreenType {
        return ScreenType.FeedingIndiaBottomSheet
    }

    override fun setup() {
        updateLayoutHeight()
        initView()
        initListeners()
        getDataFromServer()
    }

    private fun initView() {
        setPageHeader()
        setSubmitButtonData()
        binding.submitButton.visibleIf(false)
        binding.detailsSubmittedContainer.visibleIf(false)
    }

    private fun getDataFromServer() {
        binding.progressBar.visibleIf(true)
        setProgressBarHeight()
        binding.noContentView.visibleIf(false)
        viewModel.fetchReceiptData()
    }

    private fun setProgressBarHeight() {
        if (viewModel.isSubmittedFromPref) {
            binding.progressBar.setMarginFromLayoutConfigData(
                LayoutConfigData(
                    marginTop = R.dimen.size_88,
                    marginBottom = R.dimen.size_88
                )
            )
        } else {
            binding.progressBar.setMarginFromLayoutConfigData(
                LayoutConfigData(
                    marginTop = R.dimen.size_180,
                    marginBottom = R.dimen.size_180
                )
            )
        }
    }

    private fun setSubmitButtonData() {
        binding.submitButton.setButtonData(ButtonData().apply {
            text = ResourceUtils.getString(R.string.submit)
            type = ButtonType.SOLID
            size = ButtonSize.LARGE
            bgColor = ColorData(type = ColorName.GREEN, tint = VariationType.VARIATION_700)
        })
    }

    private fun initListeners() {
        binding.crossIcon.setOnClickListener { dismiss() }

        lifecycleScope.launch {
            viewModel.isSubmitButtonEnabled.collect {
                binding.submitButton.isSetEnabled(it)
            }
        }

        binding.submitButton.setOnClickListener {
            hideKeyboard(binding.etPanNo)
            onDataInProgressToServer()
            viewModel.submitReceiptData(
                binding.etPanNo.getInputText().toString(),
                binding.etEmail.getInputText().toString()
            )
            trackBottomSheetClickEvents()
        }

        viewModel.result.observe(viewLifecycleOwner) { responseData ->
            binding.progressBar.visibleIf(false)
            binding.pageHeader.visibleIf(true)
            binding.headerSeparator.visibleIf(true)
            updateLayoutHeight()
            updateVisibilityWithDataOnUpdateFromServer(
                responseData,
                responseData.detailsSubmitted != true
            )
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { errorMessage ->
            onServerError(errorMessage)
        }

        binding.noContentView.setTextButtonClickListener {
            getDataFromServer()
        }
    }

    private fun trackBottomSheetClickEvents() {
        InteractionAnalytics.trackClick(
            hashMapOf(
                Pair(
                    EVENT_NAME,
                    AnalyticsEvent.FeedingIndiaReceiptBottomSheetClicked.event
                ),
                Pair(
                    ClickSource,
                    SUBMIT_SUFFIX
                )
            )
        )
    }

    private fun onDataInProgressToServer() {
        binding.etEmail.setEditable(false)
        binding.etPanNo.setEditable(false)
        binding.submitButton.showLoader(true)
        binding.submitButton.isClickable = false
    }

    private fun setSubmittedDataContainerWithIcon(submittedData: FeedingIndiaReceiptResponseBody.SubmittedData?) {
        binding.detailsSubmittedContainer.visibleIf(submittedData != null)
        submittedData?.let {
            val bgColor = requireContext().getColorFromData(it.bgColor)
                ?: ResourceUtils.getColor(R.color.sushi_green_050)

            binding.detailsSubmittedContainer.setBackgroundColor(bgColor)
            binding.detailsSubmittedContainer.setCollapsibleRoundedCorners(bgColor, bgColor)
            binding.detailsSubmittedHeader.setTextData(
                ZTextData.create(
                    ZTextViewType.MEDIUM_300,
                    it.header
                )
            )
            binding.detailsSubmittedIcon.setIconData(it.icon)
        }
    }

    private fun setEtDataOnDataSummitedToServer(
        data: InputTextDataType3?,
        etField: ZTextInputField,
        isPanNumber: Boolean
    ) {
        etField.apply {
            if (data?.isDisabled == true) {
                editText.isEnabled = false
                setTextValidator(null)
                hint = null
                isHintEnabled = false
                setEditable(false)
                isFocusable = false
                boxBackgroundColor = ResourceUtils.getColor(R.color.sushi_grey_100)
                boxStrokeWidth = 0
                boxStrokeWidthFocused = 0
                editText.setOnClickListener {
                    ActionManager.performAction(
                        requireContext(),
                        blinkitGenericActionData = ActionItemData(
                            actionType = data.clickAction?.actionType,
                            actionData = data.clickAction?.actionData
                        )
                    )
                }
            } else {
                setEtTextValidator(data, isPanNumber)
            }
            setTextData(
                ZTextData.create(
                    ZTextViewType.MEDIUM_300,
                    data?.valueText
                )
            )
        }
    }

    private fun updateVisibilityWithDataOnUpdateFromServer(
        responseData: FeedingIndiaReceiptResponseBody,
        isDataNotSubmitted: Boolean
    ) {
        setSubHeader(responseData.subHeader)

        binding.header.visibleIf(isDataNotSubmitted)
        binding.noContentView.visibleIf(false)
        binding.headerSeparator.visibleIf(responseData.submittedData == null)

        binding.etEmail.visibleIf(true)
        binding.etPanNo.visibleIf(true)

        binding.submitButton.visibleIf(isDataNotSubmitted)
        binding.submitButton.showLoader(false)
        binding.submitButton.isClickable = true

        setSubmittedDataContainerWithIcon(responseData.submittedData)

        if (isDataNotSubmitted) {
            setHeaderDataWithBg(responseData.header)
            setEtOnDataNotSummitedToServer(
                responseData.userDetails?.emailId,
                binding.etEmail,
                false
            )
            setEtOnDataNotSummitedToServer(responseData.userDetails?.panNo, binding.etPanNo, true)
            binding.scrollView.setMargin(marginBottom = R.dimen.qd_margin_54)
        } else {
            binding.scrollView.setMargin(marginBottom = R.dimen.sushi_spacing_femto)
            if (responseData.submittedData != null) {
                binding.subHeader.setMargin(marginTop = R.dimen.sushi_spacing_femto)
            } else {
                binding.subHeader.setMargin(marginTop = R.dimen.sushi_spacing_extra)
            }
            setEtDataOnDataSummitedToServer(
                responseData.userDetails?.emailId,
                binding.etEmail,
                false
            )
            setEtDataOnDataSummitedToServer(
                responseData.userDetails?.panNo,
                binding.etPanNo,
                true
            )
        }
    }

    private fun setEtOnDataNotSummitedToServer(
        etData: InputTextDataType3?,
        etField: ZTextInputField,
        isPanNumber: Boolean
    ) {
        etField.apply {
            visibleIf(true)
            setEditable(true)
            hint = etData?.hint?.text
            isHintEnabled = false
            setEtTextValidator(etData, isPanNumber)
            setCrossClickListener(null)
            setEdgeDrawableClickListener(null)
            removeStartPadding()
        }
    }

    private fun setEtTextValidator(data: InputTextDataType3?, isPanNumber: Boolean) {
        if (isPanNumber) {
            setPanNumberTextValidator(data)
        } else {
            setEmailTextValidator(data)
        }
    }

    private fun setEmailTextValidator(data: InputTextDataType3?) {
        binding.etEmail.setTextValidator {
            if (it.validateRegex(data?.validationRegex)) {
                viewModel.isEmailAddressValid.value = true
                null
            } else {
                viewModel.isEmailAddressValid.value = false
                data?.errorText?.text
            }
        }
    }

    private fun setPanNumberTextValidator(data: InputTextDataType3?) {
        binding.etPanNo.setTextValidator {
            if (it.validateRegex(data?.validationRegex)) {
                viewModel.isPanNoValid.value = true
                null
            } else {
                viewModel.isPanNoValid.value = false
                data?.errorText?.text
            }
        }
    }

    private fun onServerError(errorMessage: String) {

        binding.submitButton.showLoader(false)

        if (viewModel.result.value?.detailsSubmitted == true || viewModel.result.value == null) {
            setSubHeader(TextData(text = errorMessage))
            binding.submitButton.visibleIf(false)
            binding.header.visibleIf(false)
            binding.pageHeader.visibleIf(false)
            binding.headerSeparator.visibleIf(false)
            binding.subHeader.visibleIf(false)
            binding.noContentView.visibleIf(true)
            binding.noContentView.setItem(
                NoContentViewData(
                    ncvType = NoContentViewType.TYPE_SOMETHING_WRONG,
                    subtitleText = errorMessage
                )
            )
        } else {
            ResourceUtils.showShortToast(errorMessage)
        }

        binding.progressBar.visibleIf(false)
    }

    private fun setPageHeader() {
        val headerColorData = ColorData(ColorName.BLACK, VariationType.VARIATION_900)
        val headerFontData = TextSizeData(weight = FontName.EXTRA_BOLD, VariationType.VARIATION_500)

        binding.pageHeader.setTextData(
            ZTextData.create(
                ZTextViewType.MEDIUM_300,
                TextData(
                    text = getString(com.grofers.customerapp.R.string.feeding_india_donation_receipt),
                    color = headerColorData,
                    font = headerFontData
                )
            )
        )
    }

    private fun setSubHeader(subHeader: TextData?) {
        binding.subHeader.setTextDataWithMarkdown(
            ZTextData.create(
                ZTextViewType.MEDIUM_300,
                subHeader
            )
        )
    }

    private fun setHeaderDataWithBg(header: TextData?) {
        binding.header.apply {
            setTextData(
                ZTextData.create(
                    ZTextViewType.MEDIUM_300,
                    header
                )
            )
            setBackgroundColor(ResourceUtils.getColor(header?.bg_color))
        }
    }

    companion object {
        const val TAG = "FeedingIndiaReceiptBottomSheet"
        fun getInstance(): FeedingIndiaReceiptBottomSheet {
            return FeedingIndiaReceiptBottomSheet()
        }
    }
}