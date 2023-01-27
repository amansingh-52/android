package com.grofers.customerapp.utils.appupdateutil

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.blinkit.blinkitCommonsKit.ui.popup.BlinkitDialogFragment
import com.blinkit.blinkitCommonsKit.ui.popup.BottomShowcaseData
import com.grofers.customerapp.databinding.LayoutAppForceUpdateDialogBinding
import com.grofers.quickdelivery.base.action.ActionManager
import com.zomato.ui.atomiclib.utils.getSafely
import com.zomato.ui.atomiclib.utils.setTextData

class InAppForceUpdateDialog : DialogFragment() {
    private lateinit var binding: LayoutAppForceUpdateDialogBinding
    private var bottomShowcaseData: BottomShowcaseData? = null

    companion object {
        const val BOTTOM_SHOW_CASE_DATA = "bottom_show_case_data"
        const val TAG = "in_app_force_update_dialog"

        fun showDialog(bottomShowcaseData: BottomShowcaseData, manager: FragmentManager) {
            val arguments = Bundle()
            arguments.putSerializable(BOTTOM_SHOW_CASE_DATA, bottomShowcaseData)
            val fragment = InAppForceUpdateDialog()
            fragment.arguments = arguments
            fragment.show(manager, TAG)
            fragment.isCancelable = false
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = LayoutAppForceUpdateDialogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initDialog()
        initView()
    }

    private fun initDialog() {
        bottomShowcaseData =
            arguments?.getSerializable(BlinkitDialogFragment.BOTTOM_SHOW_CASE_DATA) as? BottomShowcaseData
                ?: run {
                    dismiss()
                    return
                }
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.WHITE))
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }

    private fun initView() {
        binding.title.setTextData(bottomShowcaseData?.title)
        binding.description.setTextData(bottomShowcaseData?.description)
        bottomShowcaseData?.buttons?.getSafely(0)?.let { buttonData ->
            binding.updateAppButton.text = buttonData.text
            binding.updateAppButton.setOnClickListener {
                buttonData.clickAction?.let { it1 -> ActionManager.performAction(context, it1) }
            }
        }
    }
}