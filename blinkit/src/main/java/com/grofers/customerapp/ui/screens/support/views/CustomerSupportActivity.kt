package com.grofers.customerapp.ui.screens.support.views

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.blinkit.blinkitCommonsKit.models.base.QDPageModel
import com.grofers.customerapp.R
import com.grofers.customerapp.base.DEEPLINK_MODEL
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.ui.screens.support.utils.Constants
import com.grofers.customerapp.ui.screens.support.utils.Constants.ZOMATO_CHAT_BOT_REQUEST_CODE
import com.zomato.chatsdk.init.ChatSdk.createChatSDKIntent
import com.zomato.chatsdk.utils.helpers.ChatSDKReturnCodes
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.activity_customer_support.*

@AndroidEntryPoint
class CustomerSupportActivity : AppCompatActivity() {

    private val customerSupportArgumentModel by lazy {
        intent?.getSerializableExtra(DEEPLINK_MODEL) as? CustomerSupportModel
    }

    private val orderId: String by lazy {
        intent.getStringExtra(CommonLib.BundleConstants.ORDER_ID) ?: (customerSupportArgumentModel?.orderId
            ?: CommonLib.EMPTY_STRING)
    }

    private var tryAgainCounter = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        openZomatoChatBot()
        setContentView(R.layout.activity_customer_support)
        setupUI()
    }

    private fun setupUI() {
        txtTryAgain.setOnClickListener {
            openZomatoChatBot()
            ++tryAgainCounter
            if (tryAgainCounter == 3) {
                txtTryAgain.visibility = View.GONE
            }
        }
    }

    private fun openZomatoChatBot() {
        val hashMap = hashMapOf<String, String>().apply {
            put(Constants.PAYLOAD_FLOWTYPE, Constants.FLOWTYPE_VALUE)
            put(Constants.PAYLOAD_ORDER_ID, orderId)
        }
        val intent = createChatSDKIntent(conversationContext = orderId, payloadVars = hashMap)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivityForResult(intent, ZOMATO_CHAT_BOT_REQUEST_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ZOMATO_CHAT_BOT_REQUEST_CODE) {
            when (resultCode) {
                ChatSDKReturnCodes.DEEPLINK_ERROR -> {
                }
                ChatSDKReturnCodes.DEEPLINK_TYPE_UNKNOWN -> {
                }
                ChatSDKReturnCodes.INITIALIZE_ERROR -> {
                }
                ChatSDKReturnCodes.LOGOUT_USER -> {
                }
                ChatSDKReturnCodes.TOKEN_INVALID -> {
                }
                else -> {
                    finish()
                }
            }
        }
    }

    companion object {
        fun getModel(params: Map<String, Any>) = CustomerSupportModel(params[CommonLib.BundleConstants.ORDER_ID] as? String)
    }

    data class CustomerSupportModel(val orderId: String? = null) : QDPageModel {
        override val clazz: Class<*>
            get() = CustomerSupportActivity::class.java
    }
}