package com.grofers.customerapp.ui.screens.splash

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.ui.screens.home.HomeActivity
import io.branch.referral.Branch

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Branch.expectDelayedSessionInitialization(true)
        onSplashCompleted()
    }

    private fun onSplashCompleted() {
        val oldIntent = intent
        val newIntent = Intent(
            oldIntent.action, oldIntent.data,
            this, HomeActivity::class.java
        )
        newIntent.putExtra(
            CommonLib.BundleConstants.DEEPLINK_URI,
            oldIntent.getStringExtra(CommonLib.BundleConstants.DEEPLINK_URI)
        )
        newIntent.putExtra(
            CommonLib.Firebase.TAG_SOURCE,
            oldIntent.getStringExtra(CommonLib.Firebase.TAG_SOURCE)
        )
        newIntent.putExtra(CommonLib.BundleConstants.SOURCE, "Splash")
        startActivity(newIntent)
        finish()
    }
}