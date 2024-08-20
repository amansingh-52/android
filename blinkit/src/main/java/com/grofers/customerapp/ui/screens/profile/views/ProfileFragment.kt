package com.grofers.customerapp.ui.screens.profile.views

import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.util.Supplier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import com.blinkit.blinkitCommonsKit.base.Provider
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.BlinkitDeeplinkActionData
import com.blinkit.blinkitCommonsKit.base.action.blinkitaction.models.LogoutActionData
import com.blinkit.blinkitCommonsKit.base.action.interfaces.GenericActionsCallback
import com.blinkit.blinkitCommonsKit.base.globalStore.globalStore
import com.blinkit.blinkitCommonsKit.base.interaction.InteractionClickHandler
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants
import com.blinkit.blinkitCommonsKit.base.rv.BaseScreenWithRvInitializerImpl
import com.blinkit.blinkitCommonsKit.base.rv.interfaces.BaseScreenWithRvInitializer
import com.blinkit.blinkitCommonsKit.base.tracking.constants.AnalyticsConstants.FAVOURITES_ITEMS
import com.blinkit.blinkitCommonsKit.base.tracking.helpers.AnalyticsHelper
import com.blinkit.blinkitCommonsKit.base.ui.fragment.ViewBindingFragment
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.init.BlinkitCommonsKitInit
import com.blinkit.blinkitCommonsKit.models.LayoutConfig
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.LoadingErrorState
import com.blinkit.blinkitCommonsKit.ui.popup.BlinkitDialogFragment
import com.blinkit.blinkitCommonsKit.ui.popup.BlinkitGenericDialogData
import com.blinkit.blinkitCommonsKit.ui.popup.BlinkitPopupData
import com.blinkit.blinkitCommonsKit.ui.popup.BottomShowcaseData
import com.blinkit.blinkitCommonsKit.ui.snippets.separator.SnippetSeparatorVR
import com.blinkit.blinkitCommonsKit.ui.snippets.type6.CrystalSnippetDataType6
import com.blinkit.blinkitCommonsKit.ui.snippets.type6.CrystalSnippetType6Interaction
import com.blinkit.blinkitCommonsKit.ui.snippets.type6.CrystalSnippetViewRendererType6
import com.blinkit.blinkitCommonsKit.ui.snippets.zTextView.ZTextViewItemVR
import com.blinkit.blinkitCommonsKit.ui.spacing.SpacingHelper
import com.blinkit.blinkitCommonsKit.ui.toolbar.ToolbarCallback
import com.blinkit.blinkitCommonsKit.ui.toolbar.setCallback
import com.blinkit.blinkitCommonsKit.ui.toolbar.setToolbarTitle
import com.blinkit.blinkitCommonsKit.utils.LogoutType
import com.blinkit.blinkitCommonsKit.utils.PageConstant
import com.blinkit.blinkitCommonsKit.utils.ShareUtils.PlayStore.openPlayStoreForBlinkit
import com.blinkit.blinkitCommonsKit.utils.ShareUtils.PlayStore.shareApp
import com.blinkit.blinkitCommonsKit.utils.constants.DimenConstants.DIMEN_0
import com.blinkit.blinkitCommonsKit.utils.constants.DimenConstants.DIMEN_12
import com.blinkit.blinkitCommonsKit.utils.constants.DimenConstants.DIMEN_16
import com.blinkit.blinkitCommonsKit.utils.extensions.partialSmoothScrollToPosition
import com.blinkit.blinkitCommonsKit.utils.extensions.safeLet
import com.blinkit.blinkitCommonsKit.utils.extensions.showSafely
import com.blinkit.blinkitCommonsKit.utils.intenthandler.IntentHandler
import com.blinkit.blinkitCommonsKit.utils.intenthandler.IntentHandlerForResult
import com.blinkit.commonWidgetizedUiKit.models.page.response.success.updater.payloads.UpdatePartialSnippetData
import com.blinkit.commonWidgetizedUiKit.ui.view.adapterupdater.itemupdater.CwAdapterUpdater
import com.blinkit.commonWidgetizedUiKit.ui.view.interfaces.PageIdProvider
import com.grofers.blinkitanalytics.InteractionAnalytics
import com.grofers.blinkitanalytics.events.models.EventConstants
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.R
import com.grofers.customerapp.base.DEEPLINK_MODEL
import com.grofers.customerapp.base.DeeplinkHelper
import com.grofers.customerapp.base.fcm.BaseFcmService
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.deeplink.BlinkitPageConstant
import com.grofers.customerapp.common.deeplink.toDeeplink
import com.grofers.customerapp.databinding.FragmentProfileBinding
import com.grofers.customerapp.devoptions.DevOptionsHelper
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlayType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.ProgressBarSizeType
import com.grofers.customerapp.ui.nitroerroroverlay.models.NitroOverlayData
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.grofers.customerapp.ui.screens.feedingIndiaReceipt.FeedingIndiaReceiptBottomSheet
import com.grofers.customerapp.ui.screens.login.interfaces.ILoginInteractor
import com.grofers.customerapp.ui.screens.login.interfaces.ILogoutInteractor
import com.grofers.customerapp.ui.screens.login.models.LoginEntrySource
import com.grofers.customerapp.ui.screens.profile.ProfileRepository
import com.grofers.customerapp.ui.screens.profile.ProfileViewModel
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionBarItemData
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionItemsBarVH
import com.grofers.customerapp.ui.screens.profile.snippets.actionBar.ActionItemsBarVR
import com.grofers.customerapp.ui.screens.profile.snippets.profileFooter.ProfileFooterVR
import com.grofers.customerapp.ui.screens.profile.utils.ProfileBanner
import com.grofers.customerapp.ui.screens.profile.utils.ProfileSpacingHelper
import com.grofers.customerapp.ui.screens.profile.utils.getLogoutAllDevicesActionData
import com.grofers.customerapp.ui.screens.profile.utils.getLogoutCurrentDeviceActionData
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.customerapp.utils.RemoteConfigUtils
import com.grofers.customerapp.utils.Utils.isInternationalCountryCode
import com.grofers.customerapp.utils.Utils.trackLogoutDialogueOptionClick
import com.grofers.quickdelivery.base.ViewModelProviderFactory
import com.grofers.quickdelivery.base.action.ActionManager
import com.grofers.quickdelivery.base.tracking.AnalyticsEvent
import com.grofers.quickdelivery.base.tracking.Constants.AVAILABLE_UPDATE_VERSION
import com.grofers.quickdelivery.common.payments.ManageInstrumentInteractions
import com.grofers.quickdelivery.common.payments.PaymentActionMapper
import com.grofers.quickdelivery.common.payments.PaymentIntentResultHandler
import com.grofers.quickdelivery.config.constants.FetchConfigState
import com.grofers.quickdelivery.service.store.payment.actionHandler.PageLevelPaymentActionHandler
import com.zomato.chatsdk.chatuikit.helpers.onBackPressed
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.lifecycle.observeNullable
import com.zomato.sushilib.annotations.ColorName
import com.zomato.ui.atomiclib.annotations.FontName
import com.zomato.ui.atomiclib.annotations.VariationType
import com.zomato.ui.atomiclib.data.ColorData
import com.zomato.ui.atomiclib.data.action.ActionItemData
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener
import com.zomato.ui.atomiclib.data.text.TextData
import com.zomato.ui.atomiclib.data.text.TextSizeData
import com.zomato.ui.atomiclib.utils.activity
import com.zomato.ui.atomiclib.utils.rv.adapter.UniversalAdapter
import com.zomato.ui.atomiclib.utils.rv.viewrenderer.ZTextVR
import com.zomato.ui.lib.data.interfaces.TopLevelNavigator
import com.zomato.ui.lib.data.listing.TextListingData
import com.zomato.ui.lib.organisms.snippets.imagetext.type13.ImageTextSnippetDataType13
import com.zomato.ui.lib.organisms.snippets.imagetext.type13.ZImageTextSnippetType13
import com.zomato.ui.lib.utils.rv.viewrenderer.ImageTextViewRendererType13
import com.zomato.ui.lib.utils.rv.viewrenderer.TextIconItemViewRenderer
import com.zomato.ui.lib.utils.rv.viewrenderer.TextTagItemViewRenderer
import dagger.hilt.android.AndroidEntryPoint
import java.lang.ref.WeakReference
import java.util.UUID
import javax.inject.Inject
import com.grofers.quickdelivery.base.tracking.Constants as TrackConstants

@AndroidEntryPoint
class ProfileFragment: ViewBindingFragment<FragmentProfileBinding>(), InteractionClickHandler, Provider,
	ManageInstrumentInteractions by PaymentActionMapper, IntentHandler, PageIdProvider, GenericActionsCallback , TopLevelNavigator {

	override val pageId = UUID.randomUUID().toString().hashCode()

	override lateinit var intentHandlerForResult: IntentHandlerForResult

	@Inject
	lateinit var remoteConfigUtils: RemoteConfigUtils

	override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FragmentProfileBinding
		get() = FragmentProfileBinding::inflate

	private val initialQueryParams by lazy {
		arguments?.getSerializable(DEEPLINK_MODEL) as? ProfileActivity.ProfileModel
	}

	private val baseRvView: BaseScreenWithRvInitializer by lazy {
		BaseScreenWithRvInitializerImpl(
            activity = requireActivity(),
            owner = this,
            recyclerView = binding.rv,
            viewModel = viewModel,
            verticalRenders = getVerticalRenderers(),
            spacingConfigurationProvider = ::getSpacingConfigProvider,
		)
	}

	private val viewModel: ProfileViewModel by lazy {
		val supplier: Supplier<ProfileViewModel> = Supplier<ProfileViewModel> {
			ProfileViewModel(ProfileRepository(remoteConfigUtils))
		}
		ViewModelProvider(
			this, ViewModelProviderFactory(ProfileViewModel::class.java, supplier)
		)[ProfileViewModel::class.java]
	}

	override fun onResume() {
		super.onResume()
		initProfileHeader()
	}

	private fun getVerticalRenderers(): MutableList<Any> {
		val customAttributes = hashMapOf<String, Any?>()
		customAttributes[TrackConstants.EVENT_NAME] = AnalyticsEvent.HeaderListWidgetOptionClick.event
		return arrayListOf(
			SnippetSeparatorVR(),
			ActionItemsBarVR(object: ActionItemsBarVH.ActionItemBarInteraction {
				override fun onActionItemClicked(actionBarItemData: ActionBarItemData) {
					when (actionBarItemData.clickAction?.actionType) {
						Constants.ProfileActionKeys.OPEN_MANAGE_PAYMENTS -> {
							customAttributes[EventConstants.Key.CLICK_SOURCE] = "manage payments"
							InteractionAnalytics.trackClick(customAttributes)
							if (LoginSignUpUtils.isUserLoggedIn()) {
								requestManagePayments(pageId)
							} else {
								openLoginActivity()
							}
						}
						"open_support" -> {
							customAttributes[EventConstants.Key.CLICK_SOURCE] = "customer support"
							InteractionAnalytics.trackClick(customAttributes)
							context?.let {
								DeeplinkHelper.handleDeeplinkActionData(
									it, BlinkitPageConstant.CUSTOMER_SUPPORT.toDeeplink()
								)
							}
						}
						"deeplink" -> {
							customAttributes[EventConstants.Key.CLICK_SOURCE] = "wallet"
							InteractionAnalytics.trackClick(customAttributes)
							context?.let {
								DeeplinkHelper.handleDeeplinkActionData(
									it, BlinkitPageConstant.WALLET.toDeeplink()
								)
							}
						}
					}
				}
			}),
			ZTextVR(),
			ZTextViewItemVR(),
			ProfileFooterVR(),
			CrystalSnippetViewRendererType6(object: CrystalSnippetType6Interaction {
				override fun onCrystalSnippetType6Clicked(data: CrystalSnippetDataType6?) {
					super.onCrystalSnippetType6Clicked(data)
					data?.clickAction?.let {
						customAttributes[EventConstants.Key.CLICK_SOURCE] = data.title?.text?.lowercase()
						customAttributes[AVAILABLE_UPDATE_VERSION] = data.titleTag?.tagText?.text
						InteractionAnalytics.trackClick(customAttributes)
						ActionManager.performAction(
							context.activity(), it
						)
					}
					ActionManager.performActions(
						context.activity(), data?.secondaryClickActions
					)
				}
			}),
			ImageTextViewRendererType13(object: ZImageTextSnippetType13.ImageTextSnippetInteractionType13 {
				override fun OnImageTextSnippetClicked13(data: ImageTextSnippetDataType13) {
					data.clickAction?.let {
						AnalyticsHelper.trackWidgetClick(data)
						ActionManager.performAction(requireActivity(), it)
					}
				}
			}),
			TextIconItemViewRenderer(object: TextIconItemViewRenderer.TextIconItemInteraction {
				override fun onItemClicked(data: TextListingData) {

					when (data.title?.text) {
						ITEM_ADDRESS_BOOK -> {
							customAttributes[EventConstants.Key.CLICK_SOURCE] = "address book"
							InteractionAnalytics.trackClick(customAttributes)
							context?.let {
								DeeplinkHelper.handleDeeplinkActionData(
									it, BlinkitPageConstant.USER_ADDRESS.toDeeplink()
								)
							}
						}
						ITEM_SUPPORT -> {
							customAttributes[EventConstants.Key.CLICK_SOURCE] = "customer support"
							InteractionAnalytics.trackClick(customAttributes)
							context?.let {
								DeeplinkHelper.handleDeeplinkActionData(
									it, BlinkitPageConstant.CUSTOMER_SUPPORT.toDeeplink()
								)
							}
						}
						YOUR_BADGES -> {
							customAttributes[EventConstants.Key.CLICK_SOURCE] = "your badges"
							InteractionAnalytics.trackClick(customAttributes)
							safeLet(context, (data.actionItemData?.actionData as? BlinkitDeeplinkActionData)?.deeplink) { context, deeplink ->
								DeeplinkHelper.handleDeeplinkActionData(
									context, deeplink
								)
							}
						}
						COLLECTED_COUPONS -> {
							customAttributes[EventConstants.Key.CLICK_SOURCE] = "collected coupons"
							InteractionAnalytics.trackClick(customAttributes)
							safeLet(
								context, (data.actionItemData?.actionData as? BlinkitDeeplinkActionData)?.deeplink
							) { context, deeplink ->
								DeeplinkHelper.handleDeeplinkActionData(
									context, deeplink
								)
							}
						}
						ITEM_YOUR_FAVOURITE -> {
							customAttributes[EventConstants.Key.CLICK_SOURCE] = FAVOURITES_ITEMS
							InteractionAnalytics.trackClick(customAttributes)
							context?.let { ctx ->
								(data.actionItemData?.actionData as? BlinkitDeeplinkActionData)?.deeplink?.let { deeplink ->
									DeeplinkHelper.handleDeeplinkActionData(
										ctx, deeplink
									)
								}
							}
						}
						ITEM_YOUR_ORDERS -> {
							customAttributes[EventConstants.Key.CLICK_SOURCE] = "order history"
							InteractionAnalytics.trackClick(customAttributes)
							context?.let {
								DeeplinkHelper.handleDeeplinkActionData(
									it,
									PageConstant.ORDER_HISTORY.toDeeplink(hashMapOf(CommonLib.REQUIRES_LOGIN to "true"))
								)
							}
						}
						ITEM_SHARE_APP -> {
							context?.let { shareApp(it) }
						}
						ITEM_FEEDING_INDIA_RECEIPT -> {
							FeedingIndiaReceiptBottomSheet.getInstance().showSafely(
								parentFragmentManager, FeedingIndiaReceiptBottomSheet.TAG
							)
						}
						ITEM_LOGOUT -> {
							customAttributes[EventConstants.Key.CLICK_SOURCE] = "share the app"
							InteractionAnalytics.trackClick(customAttributes)
							this@ProfileFragment.childFragmentManager.let {
								it.fragments.find { it1 -> it1 is BlinkitDialogFragment }?.let { return }

								BlinkitDialogFragment.showFragment(
									BottomShowcaseData.getFromNetworkData(
										BlinkitGenericDialogData(
											null, null, BlinkitPopupData(
												null,
												heading = TextData(
													text = "Log out from?",
													font =  TextSizeData(FontName.BOLD, VariationType.VARIATION_600)
												), buttons = BlinkitPopupData.PopupButtonListHolder(
													null, "vertical", gravity = Gravity.END, mutableListOf(
														BlinkitPopupData.PopupButton(
															action = getLogoutCurrentDeviceActionData(),
															"Current Device",
															layoutConfig = LayoutConfig(
																marginTop = DIMEN_12,
																paddingBottom = DIMEN_12,
															)
														),
														BlinkitPopupData.PopupButton(
															action = getLogoutAllDevicesActionData(),
															"All Devices",
														),
														BlinkitPopupData.PopupButton(
															action = null,
															text = "Cancel",
															color = ColorData(
																type = ColorName.GREY,
																tint = VariationType.VARIATION_700
															)
														),
													)
												),
												cancelable = true,
												showCloseIcon = false,
												showButtonSeparator = true,
												shouldShowFullWidth = true,
												buttonsContainerLayoutConfig = LayoutConfig(
													marginLeft = DIMEN_0,
													marginRight = DIMEN_0,
													marginTop = DIMEN_16
												)
											)
										)
									), it
								)
							}
						}
						ITEM_ABOUT -> {
							customAttributes[EventConstants.Key.CLICK_SOURCE] = "about us"
							InteractionAnalytics.trackClick(customAttributes)
							context?.let {
								DeeplinkHelper.handleDeeplinkActionData(
									it, BlinkitPageConstant.ABOUT_US.toDeeplink()
								)
							}
						}
						ITEM_RATE_US -> {
							customAttributes[EventConstants.Key.CLICK_SOURCE] = "rate us"
							InteractionAnalytics.trackClick(customAttributes)
							context?.let { openPlayStoreForBlinkit(it) }
						}
						ITEM_DEV_OPTIONS -> {
							(context.activity() as? FragmentActivity)?.let {
								DevOptionsHelper.showFragment(it.supportFragmentManager)
							}
						}
						ITEM_NOTIFICATION_PREFERENCES -> {
							context?.let {
								DeeplinkHelper.handleDeeplinkActionData(
									it, BlinkitPageConstant.NOTIFICATION_PREFERENCES.toDeeplink()
								)
							}
						}
						ACCOUNT_PRIVACY -> {
							customAttributes[EventConstants.Key.CLICK_SOURCE] = ACCOUNT_PRIVACY
							InteractionAnalytics.trackClick(customAttributes)
							context?.let {
								DeeplinkHelper.handleDeeplinkActionData(
									it, BlinkitPageConstant.DELETE_ACCOUNT_PRIVACY_PAGE.toDeeplink()
								)
							}
						}
					}
				}
			}),
			TextTagItemViewRenderer(null),
		)
	}

	companion object {

		const val ITEM_SUPPORT = "Chat support"
		const val ITEM_RATE_US = "Rate us on the Play Store"
		const val ITEM_ABOUT = "About us"
		const val ITEM_LOGOUT = "Log out"
		const val ITEM_APP_UPDATE_AVAILABLE = "App update available"
		const val ITEM_FEEDING_INDIA_RECEIPT = "Get Feeding India receipt"
		const val ITEM_SHARE_APP = "Share the app"
		const val ITEM_YOUR_ORDERS = "Your orders"
		const val ITEM_ADDRESS_BOOK = "Address book"
		const val ITEM_YOUR_FAVOURITE = "Your favourite items"
		const val TITLE_YOUR_INFORMATION = "YOUR INFORMATION"
		const val ITEM_NOTIFICATION_PREFERENCES = "Notification preferences"
		const val ACCOUNT_PRIVACY = "Account privacy"
		const val ITEM_DEV_OPTIONS = "Dev options"
		const val APP_UPDATE_SOURCE_PROFILE = "Profile"
		const val YOUR_BADGES = "Your badges"
		const val COLLECTED_COUPONS = "Collected coupons"

		fun newInstance(bundle: Bundle?) = ProfileFragment().apply {
			arguments = bundle ?: Bundle()
		}
	}

	override fun setup(savedInstanceState: Bundle?) {
		baseRvView.init()
		initViews()
		viewModel.universalListUpdateEvent.observeNullable(viewLifecycleOwner) {
			it.updateAdapter(baseRvView.getAdapter())
		}

		viewModel.isUserLogoutSuccess.observeNullable(viewLifecycleOwner) {
			if (it) {
				(activity as? ILogoutInteractor)?.onLogoutSuccessful(FetchConfigState.LOGOUT)
				initFetchData()
				ProfileBanner.referralProperties = null
				context?.let { ctx -> BaseFcmService.initFcm(ctx, true) }
			}
		}

		viewModel.isUserLoginSuccess.observeNullable(viewLifecycleOwner) {
			viewModel.fetchMockData(getEmptyProfileJsonFromAssets())
		}

		viewModel.loadingErrorOverlayDataType.observeNullable(viewLifecycleOwner) {
			when (it.state) {
				LoadingErrorState.LOADING -> {
					binding.mainContent.visibility = View.GONE
					binding.nitroOverlay.apply {
						visibility = View.VISIBLE
						setItem(NitroOverlayData().apply {
							overlayType = OverlayType.SHIMMER_VIEW
							overlaySizeType = OverlaySizeType.FULL_SCREEN
							progressBarSizeType = ProgressBarSizeType.DEFAULT
							shimmerLayoutID = R.layout.default_shimmer
						})
					}
				}

				LoadingErrorState.ERROR -> {
					binding.mainContent.visibility = View.GONE
					binding.nitroOverlay.apply {
						visibility = View.VISIBLE
						setItem(NitroOverlayData().apply {
							overlayType = OverlayType.NO_CONTENT_VIEW
							overlaySizeType = OverlaySizeType.FULL_SCREEN
							ncvType =
								if (NetworkUtils.isNetworkAvailable(requireContext())) NoContentViewType.TYPE_SOMETHING_WRONG
								else NoContentViewType.TYPE_NO_INTERNET
							ncvSolidButtonRefreshClickListener = OnButtonClickListener {
								viewModel.fetchMockData(getEmptyProfileJsonFromAssets())
							}
							ncvTextButtonRefreshClickListener = OnButtonClickListener {
								viewModel.fetchMockData(getEmptyProfileJsonFromAssets())
							}
							ncvData.screenType = it.screenType
						})
					}
				}

				LoadingErrorState.EMPTY -> {
					binding.mainContent.visibility = View.GONE
					binding.nitroOverlay.apply {
						visibility = View.VISIBLE
						setItem(NitroOverlayData().apply {
							overlayType = OverlayType.NO_CONTENT_VIEW
							overlaySizeType = OverlaySizeType.FULL_SCREEN
							ncvType = NoContentViewType.TYPE_EMPTY_CONTENT
							ncvSolidButtonRefreshClickListener = OnButtonClickListener {
								viewModel.fetchMockData(getEmptyProfileJsonFromAssets())
							}
							ncvTextButtonRefreshClickListener = OnButtonClickListener {
								viewModel.fetchMockData(getEmptyProfileJsonFromAssets())
							}
							ncvData.screenType = it.screenType
						})
					}
				}

				LoadingErrorState.NONE -> {
					binding.mainContent.visibility = View.VISIBLE
					binding.nitroOverlay.apply {
						visibility = View.GONE
						setItem(NitroOverlayData().apply {
							overlayType = OverlayType.NONE
							overlaySizeType = OverlaySizeType.FULL_SCREEN
						})
					}
				}
				else -> {}
			}
		}
	}

	override fun handleAction(actionItem: ActionItemData?): Boolean {
		return when (val data = actionItem?.actionData) {
			is UpdatePartialSnippetData -> {
				updateAdapterWithData(data.updaterData)
				true
			}
			else -> super.handleAction(actionItem)
		}
	}

	private fun updateAdapterWithData(data: Any?) {
		data ?: return
		viewModel.universalListUpdateEvent.value = CwAdapterUpdater(data)
	}

	private fun addOwnerScopedActionHandler() {
		activity?.let {
			globalStore.addOwnerScopedActionHandler(
				owner = this, actionHandler = PageLevelPaymentActionHandler(
					pageId = pageId, intentHandlerRef = WeakReference(this), activityRef = WeakReference(it)
				)
			)
		}
	}

	private fun initViews() {
		initToolbar()
		initProfileHeader()
		BlinkitCommonsKitInit.claritySdkHandler?.maskView(binding.header.subtitle)
	}

	private fun initFetchData() {
		viewModel.fetchMockData(getEmptyProfileJsonFromAssets())
	}

	private fun initToolbar() {
		if (initialQueryParams?.showToolbar == true) {
			binding.includeToolbarSearch.setCallback(object: ToolbarCallback {
				override fun onLeftIconClick() {
					onBackPressed()
				}

				override fun onRightIconClick() {}
				override fun onRightTitleClick() {}
			})
			binding.includeToolbarSearch.clToolbarSearch.visibility = View.VISIBLE
			binding.includeToolbarSearch.setToolbarTitle(ResourceUtils.getString(R.string.profile))
		} else {
			binding.includeToolbarSearch.clToolbarSearch.visibility = View.GONE
		}
	}

	private fun initProfileHeader() {
		if (LoginSignUpUtils.isUserLoggedIn()) {
			PreferencesManager.get(
				CommonLib.SharedPrefsKeys.USER_NAME, null
			).let {
				if (it.isNotBlank()) binding.header.title.text = it
			}
			PreferencesManager.get(CommonLib.SharedPrefsKeys.USER_PHONE, null).let { phone ->
				val countryCode = PreferencesManager
					.get(CommonLib.SharedPrefsKeys.COUNTRY_CODE, null)
					.toIntOrNull()?.takeIf { it.isInternationalCountryCode() }

				if (phone.isNotBlank()) binding.header.subtitle.text = countryCode?.let { "+${it} ${phone}" } ?: phone
				else binding.header.subtitle.text = ResourceUtils.getString(R.string.profile_header_subtitle)
			}
			binding.header.logIn.visibility = View.GONE
		} else {
			binding.header.title.text = ResourceUtils.getString(R.string.profile_header_title)
			binding.header.subtitle.text = ResourceUtils.getString(R.string.profile_header_subtitle)
			binding.header.logIn.visibility = View.VISIBLE
			binding.header.logIn.setOnClickListener {
				openLoginActivity()
			}
		}
	}

	private fun getEmptyProfileJsonFromAssets(): String {
		if (LoginSignUpUtils.isUserLoggedIn()) return context?.let { ctx ->
			ctx.assets.open("profile/profile-blinkit.json").bufferedReader().use { it.readText() }
		} ?: ""
		return context?.let { ctx ->
			ctx.assets.open("profile/profile-logout.json").bufferedReader().use { it.readText() }
		} ?: ""
	}

	override fun getSpacingHelper(adapter: UniversalAdapter): SpacingHelper {
		return ProfileSpacingHelper(adapter)
	}

	private fun openLoginActivity() {
		(activity as? ILoginInteractor)?.startActivityLogin(LoginEntrySource.PROFILE)
	}

	override fun goToTopLevel(): Boolean = if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
		binding.rv.partialSmoothScrollToPosition(0)
		true
	} else {
		false
	}

	override fun handleClickActionEvent(actionData: ActionItemData?) {
		when (val data = actionData?.actionData) {
			is LogoutActionData -> {
				trackLogoutDialogueOptionClick(data.type)
				viewModel.fetchLogoutResponse(shouldLogoutFromAllDevices = data.type == LogoutType.ALL_DEVICES)
			}
			else -> {}
		}
	}

	override fun <T> get(clazz: Class<T>): T? {
		if (clazz.isAssignableFrom(InteractionClickHandler::class.java)) return this as? T?
		return null
	}

	override fun getBaseViewModel(): BaseViewModel? {
		return null
	}

	override fun getScreenVisitMode(): ScreenVisitTrackMode {
		return ScreenVisitTrackMode.AUTO
	}

	override fun getScreenEventName(): String {
		return ScreenEventName.ProfileScreen.event
	}

	override fun getCustomScreenProperties(): HashMap<String, Any?>? {
		return null
	}

	override fun getScreenType(): ScreenType {
		return ScreenType.ProfileScreen
	}

	override fun onAttach(context: Context) {
		super.onAttach(context)
		intentHandlerForResult = IntentHandlerForResult(
			registry = activity?.activityResultRegistry, lifecycle = lifecycle, resultHandlers = listOf(
				PaymentIntentResultHandler(
					WeakReference(activity), WeakReference(this@ProfileFragment), pageId
				)
			)
		)
		addOwnerScopedActionHandler()
	}
}
