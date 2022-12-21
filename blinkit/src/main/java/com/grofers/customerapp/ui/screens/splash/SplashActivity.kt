package com.grofers.customerapp.ui.screens.splash

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.ui.screens.home.HomeActivity
import io.branch.referral.Branch

class SplashActivity : AppCompatActivity() {

     private val splashSource = "Splash"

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
        ).apply {
            putExtras(oldIntent)
            putExtra(CommonLib.BundleConstants.SOURCE, splashSource)
        }
        startActivity(newIntent)
        finish()
    }
}