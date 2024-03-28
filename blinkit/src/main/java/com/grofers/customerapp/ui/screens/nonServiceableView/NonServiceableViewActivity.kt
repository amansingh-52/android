package com.grofers.customerapp.ui.screens.nonServiceableView

import android.os.Bundle
import android.view.LayoutInflater
import androidx.lifecycle.lifecycleScope
import com.blinkit.blinkitCommonsKit.models.base.IRequestCodeProvider
import com.blinkit.blinkitCommonsKit.models.base.QDPageModel
import com.blinkit.blinkitCommonsKit.utils.extensions.openFragment
import com.grofers.customerapp.databinding.ActivityNonServiceViewBinding
import com.grofers.customerapp.ui.screens.login.ActivityLogin
import com.grofers.quickdelivery.base.ViewBindingActivity
import com.grofers.quickdelivery.config.ConfigCall
import com.grofers.quickdelivery.config.models.PrimaryCallRequestModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.Serializable

class NonServiceableViewActivity: ViewBindingActivity<ActivityNonServiceViewBinding>() {

	override val bindingInflater: (LayoutInflater) -> ActivityNonServiceViewBinding
		get() = ActivityNonServiceViewBinding::inflate

	override fun setup(savedInstanceState: Bundle?) {
		super.setup(savedInstanceState)

		supportFragmentManager.openFragment(
			NonServiceableViewFragment.newInstance(), binding.container.id
		)

		lifecycleScope.launch {
			ConfigCall.primaryConfigFlow.collectLatest {
				when (it) {
					is PrimaryCallRequestModel.Success -> {
						if (it.response.isServiceArea) finish()
					}
					else -> {}
				}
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
): Serializable, QDPageModel, IRequestCodeProvider {

	override val clazz: Class<*>
		get() = NonServiceableViewActivity::class.java
}
