package com.grofers.customerapp.ui.screens.profile.views

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentTransaction
import com.grofers.customerapp.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val ft: FragmentTransaction = supportFragmentManager.beginTransaction()
        ft.replace(R.id.container, ProfileFragment.newInstance(null))
        ft.commit()
    }
}