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
import com.blinkit.blinkitCommonsKit.base.preferences.PreferencesManager
import com.blinkit.blinkitCommonsKit.base.preferences.constants.Constants
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants
import com.blinkit.blinkitCommonsKit.network.constants.NetworkConstants.HeaderValues.PREPROD_DEFAULT_ID
import com.grofers.customerapp.BuildConfig
import com.grofers.customerapp.R
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.databinding.DeeplinkFragmentBinding
import com.grofers.customerapp.databinding.LayoutDevOptionsBinding
import com.grofers.customerapp.utils.LoginSignUpUtils
import com.zomato.chatsdk.chatuikit.helpers.hideKeyboard
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.utils.getScreenWidth
import kotlin.system.exitProcess
import payments.zomato.setText


class DevOptionsFragment : DialogFragment() {
    companion object {
        const val TAG = "devoptionsF"
    }

    enum class Environment {
        MFT,
        PREPROD,
        CANARY,
        DEFAULT
    }


    private lateinit var binding: LayoutDevOptionsBinding
    private var version: String? = null
    private var stagingServer: String? = null
    private var preprodId : Int = 1

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.layoutParams = FrameLayout.LayoutParams(
            (ResourceUtils.getContext().getScreenWidth() * 0.8).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.setCanceledOnTouchOutside(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = LayoutDevOptionsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        wireUpWidgets()
        wireUpActions()
    }

    private fun wireUpActions() {
        setOnSubmitClickListener()
        setDeepLinkClickListener()
        setupAppVersion()
        setStagingServerSwitch()
        setCanarySwitch()
        setPreprodSwitch()
        setOnResetButtonClickListener()
    }

    private fun setOnSubmitClickListener() {
        binding.submitBtn.setOnClickListener {
            val activity: Activity? = getActivity()
            if (activity != null) {
                LoginSignUpUtils.logoutUser(true)
                saveEnvironment()
                LeakCanaryInitializer.configureLeakCanary()
                val intent = activity.packageManager
                    .getLaunchIntentForPackage(activity.packageName)
                activity.finishAffinity() // Finishes all activities.
                activity.startActivity(intent) // Start the launch activity
                exitProcess(0)
            }
        }
    }

    private fun setDeepLinkClickListener() {
        binding.deeplinkBtn.setOnClickListener(View.OnClickListener { v: View? ->
            val deepLinkView =
                DeeplinkFragmentBinding.inflate(LayoutInflater.from(requireActivity()))
            val deepLinkHelper = BlDeepLinkHelper(deepLinkView)
            val alertDialogBuilder: AlertDialog.Builder =
                AlertDialog.Builder(requireActivity(), R.style.QdAlertDialogTheme)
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
                    val editView =
                        DeeplinkFragmentBinding.inflate(LayoutInflater.from(requireActivity()))
                    val alertDialogBuilder =
                        AlertDialog.Builder(context, R.style.QdAlertDialogTheme)
                    editView.tvTitle.text = ResourceUtils.getString(R.string.kong_server)
                    editView.tvTitle.visibility = View.VISIBLE
                    editView.inputTextField.hint = ResourceUtils.getString(R.string.hint_server)
                    alertDialogBuilder.setView(editView.root)
                    alertDialogBuilder
                        .setCancelable(false)
                        .setPositiveButton(
                            R.string.ok
                        ) { dialog, id ->
                            binding.stagingServerLl.visibility = View.VISIBLE
                            binding.stagingServer.text =
                                editView.inputTextField.editText.text.toString()
                            stagingServer = editView.inputTextField.editText.text.toString()
                            changeEnvironmentValue(Environment.MFT)
                            hideKeyboard(activity)
                        }
                        .setNegativeButton(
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
                    editView.inputTextField.editText.addTextChangedListener(object : TextWatcher {
                        override fun beforeTextChanged(
                            s: CharSequence,
                            start: Int,
                            count: Int,
                            after: Int
                        ) {
                        }

                        override fun onTextChanged(
                            s: CharSequence,
                            start: Int,
                            before: Int,
                            count: Int
                        ) {
                            // no-op
                        }

                        override fun afterTextChanged(s: Editable) {
                            alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled =
                                !TextUtils.isEmpty(s)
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
            mutableListOf(1, 2, 3, 4, 5)
        )

        preprodId = PreferencesManager.getInt(
            NetworkConstants.Headers.PREPROD_API_ENV_ID,
            PREPROD_DEFAULT_ID
        )

        binding.preprodDropDown.setSelection(
             preprodId - 1
        )

        binding.preprodDropDown.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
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
                    NetworkConstants.Headers.API_ENV,
                    Constants.Common.PREPROD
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
                    NetworkConstants.Headers.API_ENV,
                    Constants.Common.CANARY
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

    private fun setupAppVersion() {
        binding.appVersionSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                val context: Context? = activity
                if (context != null) {
                    val editView =
                        DeeplinkFragmentBinding.inflate(LayoutInflater.from(requireActivity()))
                    editView.inputTextField.setInputType(InputType.TYPE_CLASS_NUMBER)
                    val alertDialogBuilder =
                        AlertDialog.Builder(context, R.style.QdAlertDialogTheme)
                    editView.inputTextField.setText(getChangedAppVersion().toString())
                    alertDialogBuilder.setView(editView.root)
                    alertDialogBuilder
                        .setCancelable(false)
                        .setPositiveButton(
                            R.string.ok
                        ) { dialog, id ->
                            binding.appVersionLl.visibility = View.VISIBLE
                            binding.appVersion.text = editView.inputTextField.editText.text.toString()
                            version = editView.inputTextField.editText.text.toString()
                            hideKeyboard(activity)
                        }
                        .setNegativeButton(
                            R.string.cancel
                        ) { dialog, id ->
                            binding.appVersionSwitch.setChecked(false)
                            binding.appVersionLl.visibility = View.GONE
                            version = null
                            dialog.cancel()
                            hideKeyboard(activity)
                        }
                    val alertDialog = alertDialogBuilder.create()
                    alertDialog.show()
                    editView.inputTextField.editText.addTextChangedListener(object : TextWatcher {
                        override fun beforeTextChanged(
                            s: CharSequence,
                            start: Int,
                            count: Int,
                            after: Int
                        ) {
                            // no-op
                        }

                        override fun onTextChanged(
                            s: CharSequence,
                            start: Int,
                            before: Int,
                            count: Int
                        ) {
                            // no-op
                        }

                        override fun afterTextChanged(s: Editable) {
                            alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled =
                                !TextUtils.isEmpty(s)
                        }
                    })
                }
            } else {
                version = null
                binding.appVersionLl.visibility = View.GONE
            }
        }
    }


    private fun wireUpWidgets() {
        if (LoginSignUpUtils.isUserLoggedIn()) {
            binding.userIdNumber.text =
                PreferencesManager.getLong(CommonLib.SharedPrefsKeys.USER_ID, 0).toString()
        }
        if (PreferencesManager.getBoolean(Constants.Common.DEV_APP_VERSION_CHECKED, false)) {
            binding.appVersionSwitch.isChecked = true
            version = PreferencesManager.get(Constants.Common.DEV_APP_VERSION, "")
            binding.appVersionLl.visibility = View.VISIBLE
            binding.appVersion.text = version
        }
        setEnvironment()
        binding.leakCanarySwitch.isChecked = LeakCanaryInitializer.getLeakCanaryEnabledStatus()
        binding.snippetTypeSwitch.isChecked =
            PreferencesManager.getBoolean(Constants.Common.SHOW_SNIPPET_TYPE, false)
    }

    private fun setEnvironment() {
        val isStagingChecked =
            PreferencesManager.getBoolean(Constants.Common.STAGING_SERVER_CHECKED, false)
        val isPreProdCheecked =
            PreferencesManager.getBoolean(Constants.Common.PREPROD_CHECKED, false)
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
                NetworkConstants.Headers.PREPROD_API_ENV_ID,
                preprodId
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

        PreferencesManager.putBooleanNow(
            Constants.Common.SHOW_SNIPPET_TYPE,
            binding.snippetTypeSwitch.isChecked
        )
        version?.let {
            saveAppVersion(it)
        } ?: kotlin.run {
            deleteAppVersion()
        }
        stagingServer?.let {
            PreferencesManager.putBooleanNow(Constants.Common.STAGING_SERVER_CHECKED, true)
            PreferencesManager.putStringNow(Constants.Common.STAGING_SERVER_NAME, it)
        } ?: kotlin.run {
            PreferencesManager.putBooleanNow(Constants.Common.STAGING_SERVER_CHECKED, false)
            PreferencesManager.deleteStringNow(Constants.Common.STAGING_SERVER_NAME)
        }
        PreferencesManager.putBooleanNow(Constants.Common.PREF_KEY_IS_LEAK_CANARY_ENABLED, binding.leakCanarySwitch.isChecked)
    }

    private fun getChangedAppVersion(): Int {
        PreferencesManager.get(
            Constants.Common.DEV_APP_VERSION,
            NetworkConstants.HeaderValues.DEFAULT_VALUE
        ).takeIf { it.isNotEmpty() }?.let {
            return it.toInt()
        }
        return BuildConfig.VERSION_CODE_API
    }

    private fun saveAppVersion(version: String) {
        PreferencesManager.putBooleanNow(Constants.Common.DEV_APP_VERSION_CHECKED, true)
        PreferencesManager.putStringNow(Constants.Common.DEV_APP_VERSION, version)
    }

    private fun deleteAppVersion() {
        PreferencesManager.putBooleanNow(Constants.Common.DEV_APP_VERSION_CHECKED, false)
        PreferencesManager.deleteStringNow(Constants.Common.DEV_APP_VERSION)
    }

    private fun setOnResetButtonClickListener() {
        binding.resetBtn.setOnClickListener { v ->
            changeEnvironmentValue(Environment.DEFAULT)
            binding.appVersionSwitch.isChecked = false
            binding.snippetTypeSwitch.isChecked = false
            binding.leakCanarySwitch.isChecked = false
        }
    }
}