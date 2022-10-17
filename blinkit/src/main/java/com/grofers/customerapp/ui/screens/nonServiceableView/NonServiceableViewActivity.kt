package com.grofers.customerapp.ui.screens.nonServiceableView

import android.view.LayoutInflater
import androidx.lifecycle.lifecycleScope
import com.blinkit.blinkitCommonsKit.models.base.QDPageCustomModel
import com.blinkit.blinkitCommonsKit.utils.extensions.openFragment
import com.grofers.customerapp.common.configcall.ConfigCall
import com.grofers.customerapp.databinding.ActivityNonServiceViewBinding
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.quickdelivery.base.ViewBindingActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.Serializable

class NonServiceableViewActivity : ViewBindingActivity<ActivityNonServiceViewBinding>() {
    override val bindingInflater: (LayoutInflater) -> ActivityNonServiceViewBinding
        get() = ActivityNonServiceViewBinding::inflate

    override fun setup() {
        supportFragmentManager.openFragment(
            NonServiceableViewFragment.newInstance(),
            binding.container.id
        )

        lifecycleScope.launch {
            ConfigCall.getAppConfigRefreshFlow().collectLatest {
                if (it?.configData?.isServiceArea == true) finish()
            }
        }
    }

    companion object {
        fun getModel() = NonServiceableModel(
            requestCode = 2100,
        )
    }

    override fun onBackPressed() {
        setResult(ActivityLogin.CODE_FINISH)
        super.onBackPressed()
    }
}

data class NonServiceableModel(
    override var requestCode: Int? = null,
) : Serializable, QDPageCustomModel() {
    override val clazz: Class<*>
        get() = NonServiceableViewActivity::class.java
}