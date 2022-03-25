package com.grofers.customerapp.ui.screens.profile.views

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.fragment.app.FragmentTransaction
import com.grofers.customerapp.R

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val ft: FragmentTransaction = supportFragmentManager.beginTransaction()
        ft.replace(R.id.container, ProfileFragment.newInstance(null))
        ft.commit()
    }
}