package com.grofers.customerapp.ui.screens.splash

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.grofers.customerapp.R
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.customerapp.ui.screens.home.HomeActivity
import com.grofers.customerapp.ui.screens.profile.views.ProfileActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        onSplashCompleted()
    }

    private fun onSplashCompleted() {
        val oldIntent = intent
        val newIntent = Intent(
            oldIntent.action, oldIntent.data,
            this, ActivityLogin::class.java
        )
        newIntent.putExtra(CommonLib.BundleConstants.SOURCE, "Splash")
        startActivity(newIntent)
        finish()
    }
}