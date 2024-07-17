package com.grofers.customerapp.devoptions

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants.HeaderValues.DEFAULT_API_END_POINT
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants.HeaderValues.PREPROD_DEFAULT_ID
import com.blinkit.blinkitCommonsKit.utils.CommonUtils
import com.blinkit.blinkitCommonsKit.utils.extensions.capitalizeText
import com.blinkit.droiddex.DroidDex
import com.blinkit.droiddex.constants.PerformanceClass
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.R
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.common.deviceInfo.DeviceInfo
import com.grofers.customerapp.common.models.appIcons.AppIcon
import com.grofers.customerapp.common.models.appIcons.AppIconPayload
import com.grofers.customerapp.databinding.DeeplinkFragmentBinding
import com.grofers.customerapp.databinding.LayoutDevOptionsBinding
import com.grofers.customerapp.utils.AppIconUtil
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.grofers.quickdelivery.config.userstate.AppUserState
import com.zomato.chatsdk.chatuikit.helpers.hideKeyboard
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.utils.getScreenWidth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.system.exitProcess

class DevOptionsFragment: DialogFragment() { companion object {

	const val TAG = "devoptionsF"
}

	enum class Environment { MFT, PREPROD, CANARY, DEFAULT
	}

	private lateinit var binding: LayoutDevOptionsBinding
	private var version: String? = null
	private var stagingServer: String? = null
	private var preprodId: Int = 1
	private var appIcon: String = AppIconUtil.appIcon.key.lowercase().capitalizeText()
	private var apiHost: String? = null

	override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
		super.onViewCreated(view, savedInstanceState)
		view.layoutParams = FrameLayout.LayoutParams(
			(ResourceUtils.getContext().getScreenWidth() * 0.8).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT
		)
		dialog?.setCanceledOnTouchOutside(true)
	}

	override fun onCreateView(
		inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
	): View {
		binding = LayoutDevOptionsBinding.inflate(inflater, container, false)
		return binding.root
	}

	override fun onActivityCreated(savedInstanceState: Bundle?) {
		super.onActivityCreated(savedInstanceState)
		wireUpWidgets()
		wireUpActions()

		viewLifecycleOwner.lifecycleScope.launch {
			while (true) {
				setDevicePerformanceLevels()
				delay(5000)
			}
		}
	}

	private fun wireUpActions() {
		setOnSubmitClickListener()
		setDeepLinkClickListener()
		setupAppVersion()
		setStagingServerSwitch()
		setCanarySwitch()
		setPreprodSwitch()
		setDeeplinkValidatorSwitch()
		setAppIconSwitch()
		setOnResetButtonClickListener()
		setFCMTokenCopyButtonClickListener()
		setupApiHostConfiguration()
	}

	private fun setDeeplinkValidatorSwitch() {
		binding.deeplinkValidatorSwitch.isChecked =
			PreferencesManager.getBoolean(NetworkConstants.Headers.SHOULD_VALIDATE_DEEPLINK, false)
	}

	private fun setOnSubmitClickListener() {
		binding.submitBtn.setOnClickListener {
			val activity: Activity? = activity
			if (activity != null) {
				lifecycleScope.launch(Dispatchers.IO + CommonUtils.loggerExceptionHandler) {
					AppUserState.logoutUser(true)
					withContext(Dispatchers.Main) {
						saveEnvironment()
						saveAppIcon()
						LeakCanaryInitializer.configureLeakCanary()
						val intent = activity.packageManager.getLaunchIntentForPackage(activity.packageName)
						activity.finishAffinity() // Finishes all activities.
						activity.startActivity(intent) // Start the launch activity
						exitProcess(0)
					}
				}
			}
		}
	}

	private fun saveAppIcon() {
		AppIconUtil.saveAppIconToSharedPref(
			listOf(
				AppIconPayload(
					_icon = appIcon, startTimestamp = System.currentTimeMillis(), endTimestamp = Long.MAX_VALUE
				)
			)
		)
	}

	private fun setDeepLinkClickListener() {
		binding.deeplinkBtn.setOnClickListener(View.OnClickListener { v: View? ->
			val deepLinkView = DeeplinkFragmentBinding.inflate(LayoutInflater.from(requireActivity()))
			val deepLinkHelper = BlDeepLinkHelper(deepLinkView)
			val alertDialogBuilder: AlertDialog.Builder = AlertDialog
				.Builder(requireActivity(), R.style.QdAlertDialogTheme)
				.setCancelable(true)
				.setView(deepLinkView.root)
				.setPositiveButton(R.string.alert_ok) { dialog, id ->
					if (activity != null) {
						deepLinkHelper.openDeeplink(requireActivity())
					}
					deepLinkHelper.saveDeepLinkPreferences()
					deepLinkHelper.closeKeyboard(activity)
				}
				.setNegativeButton(R.string.cancel) { dialog, id ->
					deepLinkHelper.closeKeyboard(
						activity
					)
				}
			val alertDialog = alertDialogBuilder.create()
			alertDialog.show()
		})
	}

	private fun setStagingServerSwitch() {
		binding.stagingServerSwitch.setOnCheckedChangeListener { _, isChecked ->
			if (isChecked) {
				val context: Context? = activity
				if (context != null) {
					val editView = DeeplinkFragmentBinding.inflate(LayoutInflater.from(requireActivity()))
					val alertDialogBuilder = AlertDialog.Builder(context, R.style.QdAlertDialogTheme)
					editView.tvTitle.text = ResourceUtils.getString(R.string.kong_server)
					editView.tvTitle.visibility = View.VISIBLE
					editView.inputTextField.hint = ResourceUtils.getString(R.string.hint_server)
					alertDialogBuilder.setView(editView.root)
					alertDialogBuilder.setCancelable(false).setPositiveButton(
						R.string.ok
					) { dialog, id ->
						binding.stagingServerLl.visibility = View.VISIBLE
						binding.stagingServer.text = editView.inputTextField.editText.text.toString()
						stagingServer = editView.inputTextField.editText.text.toString()
						changeEnvironmentValue(Environment.MFT)
						hideKeyboard(activity)
					}.setNegativeButton(
						R.string.cancel
					) { dialog, id ->
						binding.stagingServerLl.visibility = View.GONE
						binding.stagingServerSwitch.isChecked = false
						stagingServer = null
						dialog.cancel()
						hideKeyboard(activity)
					}
					val alertDialog = alertDialogBuilder.create()
					alertDialog.show()
					alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false
					editView.inputTextField.editText.addTextChangedListener(object: TextWatcher {
						override fun beforeTextChanged(
							s: CharSequence, start: Int, count: Int, after: Int
						) {
						}

						override fun onTextChanged(
							s: CharSequence, start: Int, before: Int, count: Int
						) {
							// no-op
						}

						override fun afterTextChanged(s: Editable) {
							alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = !TextUtils.isEmpty(s)
						}
					})
				}
			} else {
				binding.stagingServerLl.visibility = View.GONE
				stagingServer = null
			}
		}
	}

	private fun setPreprodSwitch() {
		binding.preprodDropDown.adapter = ArrayAdapter(
			requireContext(),
			android.R.layout.simple_spinner_item,
			mutableListOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20)
		)

		preprodId = PreferencesManager.getInt(
			NetworkConstants.Headers.PREPROD_API_ENV_ID, PREPROD_DEFAULT_ID
		)

		binding.preprodDropDown.setSelection(
			preprodId - 1
		)

		binding.preprodDropDown.onItemSelectedListener = object: AdapterView.OnItemSelectedListener {
			override fun onItemSelected(
				parent: AdapterView<*>?, view: View?, position: Int, id: Long
			) {
				preprodId = (binding.preprodDropDown.adapter.getItem(position) as? Int) ?: 1
			}

			override fun onNothingSelected(parent: AdapterView<*>?) {
				//no-op
			}
		}


		binding.preprodSwitch.setOnCheckedChangeListener { _, isChecked ->
			if (isChecked) {
				PreferencesManager.putStringNow(
					NetworkConstants.Headers.API_ENV, Constants.Common.PREPROD
				)
				changeEnvironmentValue(Environment.PREPROD)
			} else {
				binding.preprodSwitch.isChecked = false
			}
		}
	}

	private fun setCanarySwitch() {
		binding.canarySwitch.setOnCheckedChangeListener { _, isChecked ->
			if (isChecked) {
				PreferencesManager.putStringNow(
					NetworkConstants.Headers.API_ENV, Constants.Common.CANARY
				)
				changeEnvironmentValue(Environment.CANARY)
			} else {
				binding.canarySwitch.isChecked = false
			}
		}
	}

	private fun changeEnvironmentValue(key: Environment) {
		when (key) {
			Environment.MFT -> {
				binding.canarySwitch.isChecked = false
				binding.preprodSwitch.isChecked = false
			}
			Environment.CANARY -> {
				binding.preprodSwitch.isChecked = false
				binding.stagingServerSwitch.isChecked = false
			}
			Environment.PREPROD -> {
				binding.canarySwitch.isChecked = false
				binding.stagingServerSwitch.isChecked = false
			}
			else -> {
				binding.stagingServerSwitch.isChecked = false
				binding.canarySwitch.isChecked = false
				binding.preprodSwitch.isChecked = false
			}
		}
	}

	private fun setupApiHostConfiguration() {
		binding.apiHost.text = getChangedApiHost()

		binding.apiHostSwitch.setOnCheckedChangeListener { _, isChecked ->
			if (isChecked) {
				openAPiHostDialog()
				binding.apiHostLl.visibility = View.VISIBLE
			} else {
				apiHost = null
				binding.apiHostLl.visibility = View.GONE
			}

			binding.apiHost.setOnClickListener { openAPiHostDialog() }
		}
	}

	private fun setupAppVersion() {
		binding.appVersionSwitch.setOnCheckedChangeListener { _, isChecked ->
			if (isChecked) {
				val context: Context? = activity
				if (context != null) {
					val editView = DeeplinkFragmentBinding.inflate(LayoutInflater.from(requireActivity()))
					editView.inputTextField.setInputType(InputType.TYPE_CLASS_NUMBER)
					val alertDialogBuilder = AlertDialog.Builder(context, R.style.QdAlertDialogTheme)
					editView.inputTextField.setText(getChangedAppVersion().toString())
					alertDialogBuilder.setView(editView.root)
					alertDialogBuilder.setCancelable(false).setPositiveButton(
						R.string.ok
					) { dialog, id ->
						binding.appVersionLl.visibility = View.VISIBLE
						binding.appVersion.text = editView.inputTextField.editText.text.toString()
						version = editView.inputTextField.editText.text.toString()
						hideKeyboard(activity)
					}.setNegativeButton(
						R.string.cancel
					) { dialog, id ->
						binding.appVersionSwitch.isChecked = false
						binding.appVersionLl.visibility = View.GONE
						version = null
						dialog.cancel()
						hideKeyboard(activity)
					}
					val alertDialog = alertDialogBuilder.create()
					alertDialog.show()
					editView.inputTextField.editText.addTextChangedListener(object: TextWatcher {
						override fun beforeTextChanged(
							s: CharSequence, start: Int, count: Int, after: Int
						) {
							// no-op
						}

						override fun onTextChanged(
							s: CharSequence, start: Int, before: Int, count: Int
						) {
							// no-op
						}

						override fun afterTextChanged(s: Editable) {
							alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = !TextUtils.isEmpty(s)
						}
					})
				}
			} else {
				version = null
				binding.appVersionLl.visibility = View.GONE
			}
		}
	}

	private fun openAPiHostDialog() {

		(activity as? Context)?.let {
			val editView = DeeplinkFragmentBinding.inflate(LayoutInflater.from(requireActivity()))
			val alertDialogBuilder = AlertDialog.Builder(it, R.style.QdAlertDialogTheme)
			editView.inputTextField.setText(getChangedApiHost())
			alertDialogBuilder.setView(editView.root)
			alertDialogBuilder.setCancelable(false).setPositiveButton(
				R.string.ok
			) { _, _ ->
				binding.apiHost.text = editView.inputTextField.editText.text.toString()
				apiHost = editView.inputTextField.editText.text.toString()
				hideKeyboard(activity)
			}.setNegativeButton(
				R.string.cancel
			) { dialog, _ ->
				dialog.cancel()
				hideKeyboard(activity)
			}.setNeutralButton(R.string.reset) { _, _ ->
				binding.apiHost.text = DEFAULT_API_END_POINT
				apiHost = DEFAULT_API_END_POINT
				hideKeyboard(activity)
			}

			val alertDialog = alertDialogBuilder.create()
			alertDialog.show()
			editView.inputTextField.editText.addTextChangedListener(object: TextWatcher {
				override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}

				override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}

				override fun afterTextChanged(s: Editable) {
					alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = !TextUtils.isEmpty(s)
				}
			})
		}
	}

	private fun wireUpWidgets() {
		if (LoginSignUpUtils.isUserLoggedIn()) {
			binding.userIdContainer.visibility = View.VISIBLE
			binding.userIdNumber.text = PreferencesManager.getLong(CommonLib.SharedPrefsKeys.USER_ID, 0).toString()
		} else {
			binding.userIdContainer.visibility = View.GONE
		}
		setDevicePerformanceLevels()
		if (PreferencesManager.getBoolean(Constants.Common.DEV_APP_VERSION_CHECKED, false)) {
			binding.appVersionSwitch.isChecked = true
			version = PreferencesManager.get(Constants.Common.DEV_APP_VERSION, "")
			binding.appVersionLl.visibility = View.VISIBLE
			binding.appVersion.text = version
		}
		setEnvironment()
		if (BuildConfig.DEBUG) {
			binding.leakCanaryContainer.visibility = View.VISIBLE
			binding.leakCanarySwitch.isChecked = LeakCanaryInitializer.getLeakCanaryEnabledStatus()
		} else {
			binding.leakCanaryContainer.visibility = View.GONE
		}
		binding.snippetTypeSwitch.isChecked = PreferencesManager.getBoolean(Constants.Common.SHOW_SNIPPET_TYPE, false)

		setApiHost()
	}

	private fun setApiHost() {
		if (PreferencesManager.getBoolean(Constants.Common.DEV_API_HOST_CHECKED, false)) {
			binding.apiHostSwitch.isChecked = true
			apiHost = PreferencesManager.get(Constants.Common.DEV_API_HOST, "")
			binding.apiHostLl.visibility = View.VISIBLE
			binding.apiHost.text = version
		}
	}

	private fun setDevicePerformanceLevels() {
		binding.cpuPerformanceName.text = DroidDex.getPerformanceLevel(PerformanceClass.CPU).name
		binding.memoryPerformanceName.text = DroidDex.getPerformanceLevel(PerformanceClass.MEMORY).name
		binding.storagePerformanceName.text = DroidDex.getPerformanceLevel(PerformanceClass.STORAGE).name
		binding.networkPerformanceName.text = DroidDex.getPerformanceLevel(PerformanceClass.NETWORK).name
		binding.batteryPerformanceName.text = DroidDex.getPerformanceLevel(PerformanceClass.BATTERY).name
	}

	private fun setEnvironment() {
		val isStagingChecked = PreferencesManager.getBoolean(Constants.Common.STAGING_SERVER_CHECKED, false)
		val isPreProdCheecked = PreferencesManager.getBoolean(Constants.Common.PREPROD_CHECKED, false)
		val isCanryChecked = PreferencesManager.getBoolean(Constants.Common.CANARY_CHECKED, false)
		if (isStagingChecked) {
			binding.stagingServerSwitch.isChecked = isStagingChecked
			changeEnvironmentValue(Environment.MFT)
			binding.stagingServerLl.visibility = View.VISIBLE
			stagingServer = PreferencesManager.get(Constants.Common.STAGING_SERVER_NAME, "")
			binding.stagingServer.text = stagingServer
		} else if (isPreProdCheecked) {
			binding.preprodSwitch.isChecked = isPreProdCheecked
			changeEnvironmentValue(Environment.PREPROD)
		} else if (isCanryChecked) {
			binding.canarySwitch.isChecked = isCanryChecked
			changeEnvironmentValue(Environment.CANARY)
		} else {
			changeEnvironmentValue(Environment.DEFAULT)
		}
	}

	private fun saveEnvironment() {
		if (binding.stagingServerSwitch.isChecked) {
			PreferencesManager.putBooleanNow(Constants.Common.STAGING_SERVER_CHECKED, true)
			PreferencesManager.putBooleanNow(Constants.Common.PREPROD_CHECKED, false)
			PreferencesManager.putBooleanNow(Constants.Common.CANARY_CHECKED, false)
		} else if (binding.preprodSwitch.isChecked) {
			PreferencesManager.putBooleanNow(Constants.Common.STAGING_SERVER_CHECKED, false)
			PreferencesManager.putBooleanNow(Constants.Common.PREPROD_CHECKED, true)
			PreferencesManager.putBooleanNow(Constants.Common.CANARY_CHECKED, false)
			PreferencesManager.putIntNow(
				NetworkConstants.Headers.PREPROD_API_ENV_ID, preprodId
			)
		} else if (binding.canarySwitch.isChecked) {
			PreferencesManager.putBooleanNow(Constants.Common.STAGING_SERVER_CHECKED, false)
			PreferencesManager.putBooleanNow(Constants.Common.PREPROD_CHECKED, false)
			PreferencesManager.putBooleanNow(Constants.Common.CANARY_CHECKED, true)
		} else {
			PreferencesManager.putBooleanNow(Constants.Common.STAGING_SERVER_CHECKED, false)
			PreferencesManager.putBooleanNow(Constants.Common.PREPROD_CHECKED, false)
			PreferencesManager.putBooleanNow(Constants.Common.CANARY_CHECKED, false)
			PreferencesManager.deleteStringNow(NetworkConstants.Headers.API_ENV)
		}

		if (!binding.preprodSwitch.isChecked) {
			PreferencesManager.remove(
				NetworkConstants.Headers.PREPROD_API_ENV_ID
			)
		}

		binding.deeplinkValidatorSwitch.takeIf { it.isChecked }?.let {
			PreferencesManager.putBooleanNow(NetworkConstants.Headers.SHOULD_VALIDATE_DEEPLINK, true)
		} ?: kotlin.run {
			PreferencesManager.remove(NetworkConstants.Headers.SHOULD_VALIDATE_DEEPLINK)
		}

		PreferencesManager.putBooleanNow(
			Constants.Common.SHOW_SNIPPET_TYPE, binding.snippetTypeSwitch.isChecked
		)
		version?.let {
			saveAppVersion(it)
		} ?: kotlin.run {
			deleteAppVersion()
		}

		apiHost.takeIf { it != DEFAULT_API_END_POINT }?.let {
			saveApiHost(it)
		} ?: kotlin.run {
			resetApiHost()
		}

		stagingServer?.let {
			PreferencesManager.putBooleanNow(Constants.Common.STAGING_SERVER_CHECKED, true)
			PreferencesManager.putStringNow(Constants.Common.STAGING_SERVER_NAME, it)
		} ?: kotlin.run {
			PreferencesManager.putBooleanNow(Constants.Common.STAGING_SERVER_CHECKED, false)
			PreferencesManager.deleteStringNow(Constants.Common.STAGING_SERVER_NAME)
		}
		PreferencesManager.putBooleanNow(
			Constants.Common.PREF_KEY_IS_LEAK_CANARY_ENABLED, binding.leakCanarySwitch.isChecked
		)
	}

	private fun setAppIconSwitch() {
		val iconList = AppIcon.entries.map { it.key.lowercase().capitalizeText() }
		binding.appIconDropDown.adapter = ArrayAdapter(
			requireContext(), android.R.layout.simple_spinner_item, iconList
		)

		binding.appIconDropDown.setSelection(iconList.indexOf(appIcon))

		binding.appIconDropDown.onItemSelectedListener = object: AdapterView.OnItemSelectedListener {
			override fun onItemSelected(
				parent: AdapterView<*>?, view: View?, position: Int, id: Long
			) {
				appIcon = (binding.appIconDropDown.adapter.getItem(position) as? String) ?: appIcon
			}

			override fun onNothingSelected(parent: AdapterView<*>?) {
			}
		}
	}

	private fun getChangedAppVersion(): Int {
		PreferencesManager.get(
			Constants.Common.DEV_APP_VERSION, ""
		).takeIf { it.isNotEmpty() }?.let {
			return it.toInt()
		}
		return BuildConfig.VERSION_CODE_API
	}

	private fun getChangedApiHost(): String {
		return apiHost ?: PreferencesManager.get(
			Constants.Common.DEV_API_HOST, DEFAULT_API_END_POINT
		).takeIf { it.isNotEmpty() && it.isNotBlank() } ?: DEFAULT_API_END_POINT
	}

	private fun saveAppVersion(version: String) {
		PreferencesManager.putBooleanNow(Constants.Common.DEV_APP_VERSION_CHECKED, true)
		PreferencesManager.putStringNow(Constants.Common.DEV_APP_VERSION, version)
	}

	private fun saveApiHost(host: String) {
		PreferencesManager.putBooleanNow(Constants.Common.DEV_API_HOST_CHECKED, true)
		PreferencesManager.putStringNow(Constants.Common.DEV_API_HOST, host)
	}

	private fun deleteAppVersion() {
		PreferencesManager.putBooleanNow(Constants.Common.DEV_APP_VERSION_CHECKED, false)
		PreferencesManager.deleteStringNow(Constants.Common.DEV_APP_VERSION)
	}

	private fun resetApiHost() {
		PreferencesManager.putBooleanNow(Constants.Common.DEV_API_HOST_CHECKED, false)
		PreferencesManager.deleteStringNow(Constants.Common.DEV_API_HOST)
	}

	private fun setOnResetButtonClickListener() {
		binding.resetBtn.setOnClickListener { v ->
			changeEnvironmentValue(Environment.DEFAULT)
			binding.appVersionSwitch.isChecked = false
			binding.snippetTypeSwitch.isChecked = false
			binding.leakCanarySwitch.isChecked = false
		}
	}

	private fun setFCMTokenCopyButtonClickListener() {
		binding.fcmTokenCopyBtn.setOnClickListener {
			CommonUtils.copyTextToClipboard(
				activity, DeviceInfo.getRegistrationId(), getString(R.string.qd_copied_to_clipboard)
			)
		}
	}
}
