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
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.blinkit.blinkitCommonsCode.common.address.models.Address
import com.blinkit.blinkitCommonsKit.base.action.interfaces.IPermissionRequestHandler
import com.blinkit.blinkitCommonsKit.base.interaction.InteractionClickHandler
import com.blinkit.blinkitCommonsKit.base.interaction.constants.BlinkitInteractionSources
import com.blinkit.blinkitCommonsKit.base.rv.RendererListHelper
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.base.viewmodel.factory.ViewModelProviderFactory
import com.blinkit.blinkitCommonsKit.tracking.Constants
import com.blinkit.blinkitCommonsKit.ui.customviews.adapter.BlinkitUniversalAdapter
import com.blinkit.blinkitCommonsKit.ui.interaction.BlinkitSnippetInteractionProvider
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.address.AddressAndLocationHelper
import com.blinkit.blinkitCommonsKit.utils.extensions.getNotEmpty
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
import com.grofers.customerapp.common.models.application.FetchConfigState
import com.grofers.customerapp.databinding.SaveAddressFragmentBinding
import com.grofers.customerapp.ui.screens.address.common.models.MapEntrySource
import com.grofers.customerapp.ui.screens.address.locationPicker.LocationRepo
import com.grofers.customerapp.ui.screens.address.map.MapActivity
import com.grofers.customerapp.ui.screens.address.map.SaveAddressViewModel
import com.grofers.customerapp.ui.screens.address.map.models.DisplayHeuristicsModel
import com.grofers.customerapp.utils.AddressUtils
import com.grofers.quickdelivery.base.action.ActionManager
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.helpers.nonNull
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.ButtonSize
import com.zomato.ui.atomiclib.annotations.ButtonType
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.button.ButtonData
import com.zomato.ui.atomiclib.init.AtomicUiKit
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter
import com.zomato.ui.atomiclib.utils.rv.data.SpacingConfiguration
import com.zomato.ui.atomiclib.utils.rv.helper.SpacingConfigDecoration
import com.zomato.ui.atomiclib.utils.rv.helper.SpanLayoutConfigGridLayoutManager
import com.zomato.ui.atomiclib.utils.setRoundedShape

class SaveAddressFragment: BaseBottomSheetFragment<SaveAddressFragmentBinding>(), IPermissionRequestHandler,
	InteractionClickHandler {

	private var bottomSheetHeightPx = 0f
	private var _curAddress: Address? = null
	private var _mapEntrySource: MapEntrySource? = null
	private var displayHeuristicsModel: DisplayHeuristicsModel? = null
	private var heightFactor = 0.65f
	override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> SaveAddressFragmentBinding
		get() = SaveAddressFragmentBinding::inflate

	override fun onCreateView(
		inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
	): View? {
		bottomSheetHeightPx = CommonLib.getScreenHeight(context) * heightFactor
		return super.onCreateView(inflater, container, savedInstanceState)
	}

	private val getResultForFetchingContacts =
		registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
			when (result.resultCode) {
				Activity.RESULT_OK -> {
					(binding.rvView.adapter as? UniversalAdapter)?.let {
						val contactDetails = CommonUtils.queryContactDetailsFromContentResolver(activity, result.data)
						if (contactDetails.phoneNumber?.length == 10) {
							SaveAddressAdapterUpdater(contactDetails).updateAdapter(it)
						} else if (contactDetails.phoneNumber != "-1" && contactDetails.phoneNumber?.length in 1..CommonUtils.REQUIRED_PHONE_LENGTH) {
							context?.showToast(ResourceUtils.getString(com.grofers.quickdelivery.R.string.pick_valid_contact))
						} else {
							context?.showToast(ResourceUtils.getString(com.grofers.quickdelivery.R.string.something_went_wrong_please_try_again))
						}
					}
				}
				else -> {}
			}
		}

	override var permissionRequester =
		BasePermissionRequester(this, ::onPermissionGranted) { _: Set<String>, _: ActionItemData? -> }

	private fun onPermissionGranted(strings: Set<String>, actionItemData: ActionItemData?) {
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
		displayHeuristicsModel =
			arguments?.getSerializable(CommonLib.BundleConstants.DISPLAY_HEURISTICS) as? DisplayHeuristicsModel
	}

	override fun afterViewCreated() {
		super.afterViewCreated()
		unpackArguments()
		updateViews()
		setupLayoutHeight()
		setupRvView()
		setClickListeners()
		setObservers()
	}

	private fun setupLayoutHeight() {
		val params = FrameLayout.LayoutParams(
			RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT
		)
		params.height = bottomSheetHeightPx.toInt()
		binding.root.layoutParams = params
	}

	private val rvDecor = SpacingConfigDecoration(object: SpacingConfigDecoration.SpacingConfigurationProvider {
		override fun getSpacingConfiguration(
			position: Int, view: View, parent: RecyclerView
		): SpacingConfiguration {
			return object: SpacingConfiguration {
				override fun getTopSpacing(): Int {
					return 0
				}

				override fun getBottomSpacing(): Int {
					return AtomicUiKit.getDimensionPixelOffset(R.dimen.padding_8)
				}
			}
		}
	})

	private fun setupRvView() {
		binding.rvView.let { rv ->
			rv.layoutManager = SpanLayoutConfigGridLayoutManager(context)
			rv.addItemDecoration(rvDecor)
			rv.adapter = BlinkitUniversalAdapter(RendererListHelper.getCommonVerticalRendererList(viewModel))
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
		binding.image.setRoundedShape(
			ResourceUtils.getColor(R.color.sushi_grey_100),
			ResourceUtils.getDimensionPixelOffset(R.dimen.padding_8).toFloat(),
			ResourceUtils.getDimensionPixelOffset(R.dimen.padding_8).toFloat()
		)
		if (_mapEntrySource in listOf(
				MapEntrySource.EDIT_ADDRESS_WITHOUT_REFRESH, MapEntrySource.EDIT_ADDRESS_WITH_REFRESH
			)
		) {
			binding.image.setImageDrawable(
				ResourceUtils.getDrawable(
					AddressAndLocationHelper.getAddressLabelPin(
						_curAddress?.labelId
					)
				)
			)
		}
		binding.title.text = displayHeuristicsModel?.title ?: _curAddress?.displayLineFirst.nonNull()
		binding.subTitle.text = displayHeuristicsModel?.subtitle ?: _curAddress?.displayLineSecond.nonNull()
	}

	override fun getTheme(): Int {
		return R.style.CustomBottomSheetThemeColor600
	}

	private fun setClickListeners() {
		binding.crossButton.setOnClickListener {
			dismiss()
		}
		binding.saveAddress.setOnClickListener {
			if (viewModel.fieldsValidityStateLd.value == true) {
				enterAddressDetailClicked()
				_curAddress?.let { address ->
					_mapEntrySource?.let {
						binding.saveAddress.showLoader(true)
						viewModel.saveUserAddress(address)
					}
				}
			} else {
				viewModel.shakeButtonOrMsg(true)
				(binding.rvView.adapter as? UniversalAdapter)?.let {
					SaveAddressAdapterUpdater(true).updateAdapter(it)
				}
			}
		}
	}

	private fun enterAddressDetailClicked() {
		val properties = hashMapOf<String, Any?>()
		properties[Constants.EVENT_NAME] =
			EventConstants.Name.ENTER_ADDRESS_DETAILS + EventConstants.Name.CLICKED_SUFFIX
		properties[Constants.LATITUDE] = _curAddress?.lat
		properties[Constants.LONGITUDE] = _curAddress?.lon
		properties[Constants.LABEL] = viewModel.getSelectedTagText()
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
		viewModel.addEditAddressLd.observe(viewLifecycleOwner) {
			binding.saveAddress.showLoader(false)
			trackDeliveryAddressAdded()
			onAddressSelectionCompleted(it)
		}

		viewModel.addressFieldsLd.observe(viewLifecycleOwner) {
			it?.let {
				(binding.rvView.adapter as? UniversalAdapter)?.setItems(it)
			}
		}

		viewModel.scrollRvToErrorEventLd.observe(viewLifecycleOwner) {
			scrollRvToPosition(it)
		}

		viewModel.notifyTagSnippetChangeLd.observe(viewLifecycleOwner) { locationTag ->
			(binding.rvView.adapter as? UniversalAdapter)?.let { adapter ->
				SaveAddressAdapterUpdater(locationTag).updateAdapter(adapter)
			}
		}

		viewModel.toastMessageLd.observe(viewLifecycleOwner) {
			it.getNotEmpty()?.let {
				binding.saveAddress.showLoader(false)
				requireContext().showToast(it)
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

	private fun trackDeliveryAddressAdded() {
		val properties = hashMapOf<String, Any?>()
		properties[Constants.EVENT_NAME] = AnalyticsEvent.DeliveryAddressAdded.event
		properties[Constants.LATITUDE] = _curAddress?.lat
		properties[Constants.LONGITUDE] = _curAddress?.lon
		properties[Constants.LABEL] = viewModel.getSelectedTagText()
		InteractionAnalytics.trackClick(properties)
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

	override fun getBaseViewModel(): BaseViewModel? {
		return null
	}

	override fun getCustomScreenProperties(): HashMap<String, Any?> {
		return hashMapOf(Constants.LABEL to viewModel.getSelectedTagText())
	}

	override fun getScreenType(): ScreenType {
		return ScreenType.AddEditAddress
	}

	companion object {

		private const val SCROLL_OFFSET = 50
	}

	override fun <T> get(clazz: Class<T>): T? {
		if (clazz.isAssignableFrom(InteractionClickHandler::class.java)) return this as? T
		return null
	}
}
