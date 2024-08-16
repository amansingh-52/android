package com.grofers.customerapp.ui.screens.address.saveaddress

import android.app.Activity
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.util.Supplier
import androidx.lifecycle.Lifecycle.State
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.UpdateAddressFormFieldActionData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.UpdateFormFieldSnippetType2
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.UpdateLocationTagActionData
import com.blinkit.blinkitCommonsKit.base.action.interfaces.IPermissionRequestHandler
import com.blinkit.blinkitCommonsKit.base.data.Address
import com.blinkit.blinkitCommonsKit.base.interaction.InteractionClickHandler
import com.blinkit.blinkitCommonsKit.base.interaction.constants.BlinkitInteractionSources
import com.blinkit.blinkitCommonsKit.base.rv.RendererListHelper
import com.blinkit.blinkitCommonsKit.base.viewmodel.factory.ViewModelProviderFactory
import com.blinkit.blinkitCommonsKit.models.LayoutConfig
import com.blinkit.blinkitCommonsKit.models.address.MapEntrySource
import com.blinkit.blinkitCommonsKit.tracking.Constants
import com.blinkit.blinkitCommonsKit.ui.customviews.adapter.BlinkitUniversalAdapter
import com.blinkit.blinkitCommonsKit.ui.interaction.BlinkitSnippetInteractionProvider
import com.blinkit.blinkitCommonsKit.ui.snippets.addressTextField.AddressField
import com.blinkit.blinkitCommonsKit.ui.snippets.type6.CrystalSnippetDataType6
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.constants.DimenConstants
import com.blinkit.blinkitCommonsKit.utils.extensions.getNotEmpty
import com.blinkit.blinkitCommonsKit.utils.extensions.isAtLeastState
import com.blinkit.blinkitCommonsKit.utils.extensions.showToast
import com.blinkit.blinkitCommonsKit.utils.permissions.BasePermissionRequester
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.R
import com.grofers.customerapp.base.BaseBottomSheetFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.EventConstants
import com.grofers.customerapp.databinding.SaveAddressFragmentBinding
import com.grofers.customerapp.ui.screens.address.common.LocationRepo
import com.grofers.customerapp.ui.screens.address.map.MapActivity
import com.grofers.customerapp.ui.screens.address.map.MapUtil
import com.grofers.customerapp.ui.screens.address.map.SaveAddressViewModel
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.quickdelivery.base.action.ActionManager
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.config.constants.FetchConfigState
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.lifecycle.observeNullable
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.ButtonSize
import com.zomato.ui.atomiclib.annotations.ButtonType
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.IconData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.utils.executeAfterAllRvAnimationsAreFinished
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter
import com.zomato.ui.atomiclib.utils.rv.data.UniversalRvData
import com.zomato.ui.atomiclib.utils.rv.helper.SpacingConfigDecoration
import com.zomato.ui.atomiclib.utils.rv.helper.SpanLayoutConfigGridLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SaveAddressFragment: BaseBottomSheetFragment<SaveAddressFragmentBinding>(), IPermissionRequestHandler,
	InteractionClickHandler {

	private var bottomSheetHeightPx = 0f
	private var _curAddress: Address? = null
	private var _mapEntrySource: MapEntrySource? = null
	private var heightFactor = 0.65f

	@Inject
	lateinit var mapUtil: MapUtil
	override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> SaveAddressFragmentBinding
		get() = SaveAddressFragmentBinding::inflate

	override fun onCreateView(
		inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
	): View? {
		bottomSheetHeightPx = CommonLib.getScreenHeight(context) * heightFactor
		return super.onCreateView(inflater, container, savedInstanceState)
	}

	override fun getSpacingHelper(adapter: UniversalAdapter) = SaveAddressSpacingHelper(adapter)

	private val getResultForFetchingContacts =
		registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
			when (result.resultCode) {
				Activity.RESULT_OK -> {
					getAdapter()?.let {
						val contactDetails = CommonUtils.queryContactDetailsFromContentResolver(activity, result.data)
						if (contactDetails.phoneNumber?.length == 10) {
							SaveAddressAdapterUpdater(contactDetails).updateAdapter(it)
						} else if (contactDetails.phoneNumber != "-1" && contactDetails.phoneNumber?.length in 1..CommonUtils.REQUIRED_PHONE_LENGTH) {
							showToast(ResourceUtils.getString(com.grofers.quickdelivery.R.string.pick_valid_contact))
						} else {
							showToast(ResourceUtils.getString(com.grofers.quickdelivery.R.string.something_went_wrong_please_try_again))
						}
					}
				}
				else -> {}
			}
		}

	override var permissionRequester =
		BasePermissionRequester(this, ::onPermissionGranted) { _: Set<String>, _: List<ActionItemData>? -> }

	private fun onPermissionGranted(strings: Set<String>, actionItemData: List<ActionItemData>?) {
		CommonUtils.openContactsApp(getResultForFetchingContacts, activity)
	}

	override fun handleClickActionEvent(actionData: ActionItemData?) {
		actionData?.let {
			ActionManager.performAction(context, actionData)
		}
	}

	private val viewModel: SaveAddressViewModel by lazy {
		val supplier: Supplier<SaveAddressViewModel> = Supplier<SaveAddressViewModel> {
			SaveAddressViewModel(repo = LocationRepo(), snippetInteractionProvider = BlinkitSnippetInteractionProvider(
				BlinkitInteractionSources.CONFIRM_LOCATION
			).apply {
				activity?.let { initActivity(it) }
			})
		}
		ViewModelProvider(
			requireActivity(), ViewModelProviderFactory(
				SaveAddressViewModel::class.java, supplier
			)
		)[SaveAddressViewModel::class.java]
	}

	override fun getScreenVisitMode(): ScreenVisitTrackMode {
		return ScreenVisitTrackMode.AUTO
	}

	override fun getScreenEventName(): String {
		return ScreenEventName.AddEditAddress.event
	}

	private fun unpackArguments() {
		_curAddress = arguments?.getSerializable(CommonLib.BundleConstants.ADDRESS) as? Address
		_mapEntrySource = arguments?.getSerializable(CommonLib.BundleConstants.MAP_ENTRY_SOURCE) as? MapEntrySource
	}

	override fun afterViewCreated() {
		super.afterViewCreated()
		unpackArguments()
		updateViews()
		observeContainerHeightChanges()
		setupLayoutHeight()
		setupRvView()
		setListeners()
		setObservers()
	}

	private fun setupLayoutHeight(customHeight: Int? = null) {
		val expectedHeight = customHeight ?: bottomSheetHeightPx.toInt()
		if (binding.root.layoutParams.height != expectedHeight) {
			val params = FrameLayout.LayoutParams(
				RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT
			)
			params.height = expectedHeight
			binding.root.layoutParams = params
		}
	}

	private fun setupRvView() {
		binding.rvView.let { rv ->
			rv.layoutManager = SpanLayoutConfigGridLayoutManager(context)
			BlinkitUniversalAdapter(RendererListHelper.getCommonVerticalRendererList(viewModel)).also {
				rv.adapter = it
				rv.addItemDecoration(SpacingConfigDecoration(getSpacingConfigProvider(it)))
			}
		}
	}

	override fun getPeekHeight(): Int {
		return bottomSheetHeightPx.toInt()
	}

	private fun updateViews() {
		binding.saveAddress.setButtonData(ButtonData().apply {
			text = viewModel.saveButtonTextLd.value ?: ResourceUtils.getString(R.string.save_address)
			type = ButtonType.SOLID
			size = ButtonSize.LARGE
			bgColor = ColorData(type = ColorName.GREEN, tint = VariationType.VARIATION_700)
		})
		binding.title.text =
			if (mapUtil.isEditAddressFlow(_mapEntrySource)) ResourceUtils.getString(R.string.edit_address_header) else ResourceUtils.getString(
				R.string.enter_complete_address
			)
	}

	override fun getTheme(): Int {
		return R.style.QDCustomBottomSheetDialogTheme
	}

	private fun observeContainerHeightChanges() {
		dialog?.findViewById<FrameLayout>(com.zomato.sushilib.R.id.design_bottom_sheet)?.also {
			it.viewTreeObserver?.addOnGlobalLayoutListener {
				val hasTopSpacing = it.top > 0
				if (!hasTopSpacing) {
					setupLayoutHeight(it.height)
				} else {
					setupLayoutHeight()
				}
			}
		}
	}

	private fun setListeners() {
		binding.crossButton.setOnClickListener {
			dismiss()
		}
		binding.saveAddress.setOnClickListener {
			enterAddressDetailClicked()
			if (viewModel.fieldsValidityStateLd.value == true) {
				_curAddress?.let { address ->
					_mapEntrySource?.let {
						binding.saveAddress.showLoader(true)
						viewModel.saveUserAddress(address)
					}
				}
			} else {
				viewModel.shakeButtonOrMsg(true)
				focusFirstEmptyField()
				getAdapter()?.let {
					SaveAddressAdapterUpdater(true).updateAdapter(it)
				}
			}
		}
		binding.rvView.executeAfterAllRvAnimationsAreFinished {
			if (isAtLeastState(State.CREATED).not()) return@executeAfterAllRvAnimationsAreFinished

			focusFirstEmptyField()
		}
	}

	private fun focusFirstEmptyField() {
		getAdapter()?.let { adapter ->
			adapter.getItems().filterIsInstance<AddressField>().firstOrNull { !it.optional && it.text.isBlank() }?.let {
				adapter.updateItem(it.apply {
					shouldFocus = true
				})
			}
		}
	}

	private fun getAdapter() = binding.rvView.adapter as? UniversalAdapter

	private fun enterAddressDetailClicked() {
		val properties = hashMapOf<String, Any?>()
		properties[Constants.EVENT_NAME] =
			EventConstants.Name.ENTER_ADDRESS_DETAILS + EventConstants.Name.CLICKED_SUFFIX
		properties[Constants.LATITUDE] = _curAddress?.lat
		properties[Constants.LONGITUDE] = _curAddress?.lon
		properties[Constants.LABEL] = viewModel.getSelectedTagText()
		properties[Constants.INVALID_IDS] = viewModel.getInvalidFieldIds()
		properties[EventConstants.Key.DEVICE_LAT] = AddressAndLocationHelper.currentDeviceLocation?.latitude ?: 0.0
		properties[EventConstants.Key.DEVICE_LON] = AddressAndLocationHelper.currentDeviceLocation?.longitude ?: 0.0
		InteractionAnalytics.trackClick(properties)
	}

	override fun onDismiss(dialog: DialogInterface) {
		super.onDismiss(dialog)
		InteractionAnalytics.trackAction(
			hashMapOf(
				Constants.EVENT_NAME to AnalyticsEvent.BottomSheetDismissed.event
			)
		)
		viewModel.resetFields()
	}

	private fun setObservers() {
		viewModel.addEditAddressLd.observeNullable(viewLifecycleOwner) {
			binding.saveAddress.showLoader(false)
			trackDeliveryAddressAdded(it)
			onAddressSelectionCompleted(it)
		}

		viewModel.addressFieldsLd.observeNullable(viewLifecycleOwner) {
			it?.let {
				val itemsList = mutableListOf<UniversalRvData>()
				if (MapUtil().isEditAddressFlow(_mapEntrySource)) {
					itemsList.add(getEditInfoSnippet())
				}
				itemsList.addAll(it)
				getAdapter()?.setItems(itemsList)
			}
		}

		viewModel.scrollRvToErrorEventLd.observeNullable(viewLifecycleOwner) {
			scrollRvToPosition(it)
		}

		viewModel.notifyTagSnippetChangeLd.observeNullable(viewLifecycleOwner) { locationTag ->
			getAdapter()?.let { adapter ->
				SaveAddressAdapterUpdater(locationTag).updateAdapter(adapter)
			}
		}

		viewModel.toastMessageLd.observeNullable(viewLifecycleOwner) {
			it.getNotEmpty()?.let {
				binding.saveAddress.showLoader(false)
				showToast(it)
			}
		}
		viewModel.updateSnippetActionLd.observeNullable(viewLifecycleOwner) { actionItemDataList ->
			actionItemDataList?.forEach { actionItemData ->
				when (val data = actionItemData.actionData) {
					is UpdateLocationTagActionData -> {
						getAdapter()?.let {
							data.otherText = viewModel.getSelectedOtherText()
							SaveAddressAdapterUpdater(data).updateAdapter(it)
						}
					}
					is UpdateAddressFormFieldActionData -> {
						getAdapter()?.let {
							data.inputFields?.forEach { formField ->
								SaveAddressAdapterUpdater(formField).updateAdapter(it)
							}
						}
					}
					is UpdateFormFieldSnippetType2 -> {
						getAdapter()?.let {
							scrollRvToPosition(0)
							SaveAddressAdapterUpdater(data).updateAdapter(it)
							trackRadioButtonClicked()
						}
					}
				}
			}
		}

		viewModel.changeButtonClickedLd.observeNullable(viewLifecycleOwner) { changeButtonClicked ->
			if (changeButtonClicked) {
				dismiss()
			}
		}
	}

	private fun scrollRvToPosition(pos: Int) {
		if (pos < 0 && pos >= (binding.rvView.adapter?.itemCount ?: 0)) {
			return
		}
		(binding.rvView.layoutManager as? SpanLayoutConfigGridLayoutManager)?.scrollToPositionWithOffset(
			pos, SCROLL_OFFSET
		)
	}

	private fun trackDeliveryAddressAdded(address: Address) {
		val properties = hashMapOf<String, Any?>()
		properties[Constants.EVENT_NAME] = AnalyticsEvent.DeliveryAddressAdded.event
		properties[Constants.LATITUDE] = address.lat
		properties[Constants.LONGITUDE] = address.lon
		properties[Constants.LABEL] = address.label
		properties[EventConstants.Key.ADDRESS_ID] = address.id
		properties[Constants.ADDRESS_TYPE] = viewModel.getSelectedAddressFlow()
		properties[Constants.OLD_LOCALITY] = viewModel.initialHeuristics
		properties[Constants.NEW_LOCALITY] = viewModel.getCurrentHeuristics()
		properties[EventConstants.Key.DEVICE_LAT] = AddressAndLocationHelper.currentDeviceLocation?.latitude ?: 0.0
		properties[EventConstants.Key.DEVICE_LON] = AddressAndLocationHelper.currentDeviceLocation?.longitude ?: 0.0
		InteractionAnalytics.trackClick(properties)
	}

	private fun trackRadioButtonClicked() {
		val properties = hashMapOf<String, Any?>()
		properties[Constants.EVENT_NAME] = AnalyticsEvent.RadioButtonClicked.event
		properties[Constants.LATITUDE] = _curAddress?.lat
		properties[Constants.LONGITUDE] = _curAddress?.lon
		properties[Constants.LABEL] = viewModel.getSelectedTagText()
		properties[Constants.ADDRESS_TYPE] = viewModel.getSelectedAddressFlow()
		InteractionAnalytics.trackClick(properties)
	}

	private fun getEditInfoSnippet(): UniversalRvData {
		return CrystalSnippetDataType6(
			bgColor = ColorData(type = ColorName.RED, tint = VariationType.VARIATION_50),
			leftIconData = IconData(
				ICON_CODE_INFO,
				color = ColorData(ColorName.RED, VariationType.VARIATION_500),
				fontSize = VariationType.VARIATION_400
			),
			title = TextData(
				ResourceUtils.getString(R.string.edit_address_info_msg),
				color = ColorData(type = ColorName.RED, tint = VariationType.VARIATION_500),
				font = TextSizeData(weight = FontName.MEDIUM, size = VariationType.VARIATION_200)
			),
			textContainerLayoutConfig = LayoutConfig(marginTop = 0, marginBottom = 0, marginRight = 0, marginLeft = 0),
			parentLayoutConfig = LayoutConfig(
				paddingTop = DimenConstants.DIMEN_8,
				paddingBottom = DimenConstants.DIMEN_8,
				paddingLeft = DimenConstants.DIMEN_12,
				paddingRight = DimenConstants.DIMEN_12
			)
		).apply {
			topRadius = INFO_SNIPPET_RADIUS
			bottomRadius = INFO_SNIPPET_RADIUS
		}
	}

	private fun onAddressSelectionCompleted(address: Address) {
		AddressUtils.updateAppLocation(
			address, _mapEntrySource, FetchConfigState.MANUAL_LOCATION_UPDATE
		)
		(activity as? AppCompatActivity)?.setResult(MapActivity.ADDRESS_CHANGED, Intent().apply {
			putExtras(Bundle().apply {
				putSerializable(CommonLib.BundleConstants.MAP_ENTRY_SOURCE, _mapEntrySource)
			})
		})
		(activity as? AppCompatActivity)?.finish()
	}

	override fun getBaseViewModel() = null

	override fun getCustomScreenProperties(): HashMap<String, Any?> {
		return hashMapOf(
			Constants.LABEL to viewModel.getSelectedTagText(),
			Constants.ADDRESS_TYPE to viewModel.getSelectedAddressFlow()
		)
	}

	override fun getScreenType(): ScreenType {
		return ScreenType.AddEditAddress
	}

	companion object {

		private const val SCROLL_OFFSET = 50
		private const val ICON_CODE_INFO = "e805"
		private const val INFO_SNIPPET_RADIUS = 8f
	}

	override fun <T> get(clazz: Class<T>): T? {
		if (clazz.isAssignableFrom(InteractionClickHandler::class.java)) return this as? T
		return null
	}
}
