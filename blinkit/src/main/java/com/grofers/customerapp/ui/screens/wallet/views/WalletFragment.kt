package com.grofers.customerapp.ui.screens.wallet.views

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.util.Supplier
import androidx.lifecycle.ViewModelProvider
import com.blinkit.blinkitCommonsKit.base.interaction.constants.BlinkitInteractionSources
import com.blinkit.blinkitCommonsKit.base.rv.BaseRecyclerViewInitializerImpl
import com.blinkit.blinkitCommonsKit.base.rv.RendererListHelper
import com.blinkit.blinkitCommonsKit.base.rv.interfaces.BaseRvViewInitializer
import com.blinkit.blinkitCommonsKit.base.viewmodel.BaseViewModel
import com.blinkit.blinkitCommonsKit.base.viewmodel.factory.ViewModelProviderFactory
import com.blinkit.blinkitCommonsKit.ui.interaction.BlinkitSnippetInteractionProvider
import com.grofers.blinkitanalytics.screen.ScreenEventName
import com.grofers.blinkitanalytics.screen.ScreenType
import com.grofers.blinkitanalytics.screen.ScreenVisitTrackMode
import com.grofers.customerapp.R
import com.grofers.customerapp.base.toolbar.BaseToolbarFragment
import com.grofers.customerapp.databinding.FragmentWalletBinding
import com.grofers.customerapp.ui.screens.wallet.WalletRepository
import com.grofers.customerapp.ui.screens.wallet.WalletViewModel
import com.zomato.commons.helpers.ResourceUtils

class WalletFragment : BaseToolbarFragment<FragmentWalletBinding>() {

    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FragmentWalletBinding
        get() = FragmentWalletBinding::inflate

    private val baseRvView: BaseRvViewInitializer by lazy {
        BaseRecyclerViewInitializerImpl(
            recyclerView = binding.rvWallet,
            owner = this,
            viewModel = viewModel,
            verticalRenders = getVerticalRenderers(),
            activity = requireActivity(),
            spacingConfigurationProvider = ::getSpacingConfigProvider,
            loadingErrorOverlay = binding.loadingErrorOverlay
        )
    }
    private val viewModel: WalletViewModel by lazy {
        val supplier: Supplier<WalletViewModel> =
            Supplier<WalletViewModel> {
                WalletViewModel(
                    repository = WalletRepository(),
                    snippetInteractionProvider = BlinkitSnippetInteractionProvider(
                        BlinkitInteractionSources.WALLET
                    )
                )
            }
        ViewModelProvider(
            this,
            ViewModelProviderFactory(WalletViewModel::class.java, supplier)
        ).get(
            WalletViewModel::class.java
        )
    }

    private fun getVerticalRenderers(): MutableList<Any> {
        return RendererListHelper.getCommonVerticalRendererList(
            viewModel
        )
    }

    override fun setup() {
        initViews()
        initObserver()

    }

    private fun initObserver() {
        viewModel.walletBalance.observe(viewLifecycleOwner) {
            it?.let {
                binding.tvBalance.text = String.format(
                    ResourceUtils.getString(R.string.wallet_balance),
                    it
                )
                binding.tvAvailBalance.text = ResourceUtils.getString(R.string.available_balance)
            }
        }
    }

    private fun initViews() {
        baseRvView.init()
    }

    override fun getInitialScreenTitle(): String = ResourceUtils.getString(R.string.wallet_details_title)

    companion object {
        @JvmStatic
        fun newInstance(bundle: Bundle?) =
            WalletFragment().apply {
                arguments = bundle ?: Bundle()
            }
    }

    override fun getBaseViewModel(): BaseViewModel? {
        return null
    }

    override fun getScreenVisitMode(): ScreenVisitTrackMode {
        return ScreenVisitTrackMode.AUTO
    }

    override fun getScreenEventName(): String {
        return ScreenEventName.Wallet.event
    }

    override fun getCustomScreenProperties(): HashMap<String, Any?>? {
        return null
    }

    override fun getScreenType(): ScreenType {
        return ScreenType.Wallet
    }
}