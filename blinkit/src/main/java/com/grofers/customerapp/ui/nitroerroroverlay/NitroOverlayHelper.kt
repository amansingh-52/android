package com.grofers.customerapp.ui.nitroerroroverlay

import android.content.Context
import android.view.View
import com.blinkit.blinkitCommonsKit.base.constants.ScreenType
import com.blinkit.blinkitCommonsKit.base.views.loadingErrorOverlay.LoadingErrorOverlaySizeType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.LoadingErrorOverlay
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.ApiRequestType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.constants.LoadingErrorState
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.models.LoadingErrorOverlayType
import com.blinkit.blinkitCommonsKit.ui.customviews.loadingErrorOverlay.models.LoadingErrorStateData
import com.grofers.customerapp.R
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlaySizeType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.OverlayType
import com.grofers.customerapp.ui.nitroerroroverlay.annotations.ProgressBarSizeType
import com.grofers.customerapp.ui.nitroerroroverlay.models.NitroOverlayData
import com.grofers.customerapp.ui.nitroerroroverlay.nocontentview.annotations.NoContentViewType
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.commons.network.utils.NetworkUtils
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener

object NitroOverlayHelper {

    fun getLoadingErrorView(
        context: Context,
        applicationContext: Context,
        loadingErrorStateData: LoadingErrorStateData
    ): View {
        return when (loadingErrorStateData.apiRequestType) {

            ApiRequestType.DEFAULT , ApiRequestType.PARTIAL  -> {
                when (loadingErrorStateData.state) {

                    LoadingErrorState.LOADING -> {
                        NitroOverlay<NitroOverlayData>(context).apply {
                            setItem(NitroOverlayData().apply {
                                overlayType = OverlayType.SHIMMER_VIEW
                                overlaySizeType = getOverlaySizeType(
                                    loadingErrorStateData.loadingErrorOverlaySizeType,
                                    OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                                )
                                progressBarSizeType = ProgressBarSizeType.DEFAULT
                                shimmerLayoutID = getShimmerLayoutId(loadingErrorStateData)
                                shimmerPhrasesResourceId = R.array.qd_shimmer_phrases_array
                            })
                        }
                    }

                    LoadingErrorState.ERROR -> {
                        NitroOverlay<NitroOverlayData>(context).apply {
                            setItem(NitroOverlayData().apply {
                                overlayType = OverlayType.NO_CONTENT_VIEW
                                overlaySizeType = getOverlaySizeType(
                                    loadingErrorStateData.loadingErrorOverlaySizeType,
                                    OverlaySizeType.FULL_SCREEN
                                )
                                ncvType =
                                    if (NetworkUtils.isNetworkAvailable(applicationContext)) NoContentViewType.TYPE_SOMETHING_WRONG
                                    else NoContentViewType.TYPE_NO_INTERNET
                                ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvData.bgColor = loadingErrorStateData.bgColor ?: ResourceUtils.getColor(R.color.sushi_white)
                            })
                        }
                    }

                    LoadingErrorState.EMPTY -> {
                        NitroOverlay<NitroOverlayData>(context).apply {
                            setItem(NitroOverlayData().apply {
                                overlayType = OverlayType.NO_CONTENT_VIEW
                                overlaySizeType = getOverlaySizeType(
                                    loadingErrorStateData.loadingErrorOverlaySizeType,
                                    OverlaySizeType.MINI
                                )
                                ncvType = getEmptyNcvType(loadingErrorStateData)
                                ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvData.bgColor = loadingErrorStateData.bgColor ?: ResourceUtils.getColor(R.color.sushi_white)
                            })
                        }
                    }

                    LoadingErrorState.CUSTOM -> {
                        NitroOverlay<NitroOverlayData>(context).apply {
                            setItem(NitroOverlayData().apply {
                                overlayType = OverlayType.NO_CONTENT_VIEW
                                overlaySizeType = getOverlaySizeType(
                                    loadingErrorStateData.loadingErrorOverlaySizeType,
                                    OverlaySizeType.MINI
                                )
                                ncvType = getEmptyNcvType(loadingErrorStateData)
                                ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvData.bgColor = loadingErrorStateData.bgColor
                                    ?: ResourceUtils.getColor(R.color.sushi_white)
                                ncvData.imageUrl = loadingErrorStateData.imageUrl
                                ncvData.titleText = loadingErrorStateData.heading?.text
                                ncvData.subtitleText = loadingErrorStateData.subHeading?.text
                                ncvData.textButtonData= loadingErrorStateData.textButtonData

                            })
                        }
                    }

                    LoadingErrorState.NONE -> {
                        NitroOverlay<NitroOverlayData>(context).apply {
                            setItem(NitroOverlayData().apply {
                                overlayType = OverlayType.NONE
                                overlaySizeType = getOverlaySizeType(
                                    loadingErrorStateData.loadingErrorOverlaySizeType,
                                    OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                                )
                            })
                        }
                    }

                    else -> View(context)
                }
            }

            ApiRequestType.PAGINATED -> {
                when (loadingErrorStateData.state) {

                    LoadingErrorState.LOADING -> {
                        NitroOverlay<NitroOverlayData>(context).apply {
                            setItem(NitroOverlayData().apply {
                                overlayType = getOverlayType( loadingErrorOverlayType = loadingErrorStateData.loadingErrorOverlayType, defaultValue = OverlayType.PROGRESS_VIEW)
                                overlaySizeType = getOverlaySizeType(
                                    loadingErrorStateData.loadingErrorOverlaySizeType,
                                    OverlaySizeType.RECYCLER_VIEW_ITEM
                                )
                                shimmerLayoutID = getShimmerLayoutId(loadingErrorStateData)
                                progressBarSizeType = ProgressBarSizeType.MINI
                            })
                        }
                    }

                    LoadingErrorState.ERROR -> {
                        NitroOverlay<NitroOverlayData>(context).apply {
                            setItem(NitroOverlayData().apply {
                                overlayType = OverlayType.NO_CONTENT_VIEW
                                overlaySizeType = getOverlaySizeType(
                                    loadingErrorStateData.loadingErrorOverlaySizeType,
                                    OverlaySizeType.RECYCLER_VIEW_ITEM
                                )
                                ncvType =
                                    if (NetworkUtils.isNetworkAvailable(applicationContext)) NoContentViewType.TYPE_SOMETHING_WRONG
                                    else NoContentViewType.TYPE_NO_INTERNET
                                ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvData.bgColor = loadingErrorStateData.bgColor ?: ResourceUtils.getColor(R.color.sushi_white)
                            })
                        }
                    }

                    LoadingErrorState.EMPTY -> {
                        NitroOverlay<NitroOverlayData>(context).apply {
                            setItem(NitroOverlayData().apply {
                                overlayType = OverlayType.NO_CONTENT_VIEW
                                overlaySizeType = getOverlaySizeType(
                                    loadingErrorStateData.loadingErrorOverlaySizeType,
                                    OverlaySizeType.RECYCLER_VIEW_ITEM
                                )
                                ncvType = NoContentViewType.TYPE_EMPTY_CONTENT
                                ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvData.bgColor = loadingErrorStateData.bgColor ?: ResourceUtils.getColor(R.color.sushi_white)
                            })
                        }
                    }

                    LoadingErrorState.NONE -> {
                        NitroOverlay<NitroOverlayData>(context).apply {
                            setItem(NitroOverlayData().apply {
                                overlayType = OverlayType.NONE
                                overlaySizeType = getOverlaySizeType(
                                    loadingErrorStateData.loadingErrorOverlaySizeType,
                                    OverlaySizeType.RECYCLER_VIEW_ITEM
                                )
                            })
                        }
                    }

                    else -> View(context)
                }
            }
            else -> View(context)
        }
    }

    fun setDataInExistingView(
        view: View,
        applicationContext: Context,
        loadingErrorStateData: LoadingErrorStateData
    ) {
        (view as? NitroOverlay<NitroOverlayData>)?.apply {
            when (loadingErrorStateData.apiRequestType) {

                ApiRequestType.DEFAULT, ApiRequestType.PARTIAL  -> {
                    when (loadingErrorStateData.state) {

                        LoadingErrorState.LOADING -> {
                            setItem(NitroOverlayData().apply {
                                overlayType = OverlayType.SHIMMER_VIEW
                                overlaySizeType = getOverlaySizeType(
                                    loadingErrorStateData.loadingErrorOverlaySizeType,
                                    OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                                )
                                progressBarSizeType = ProgressBarSizeType.DEFAULT
                                shimmerLayoutID =
                                    getShimmerLayoutId(loadingErrorStateData)
                            })
                        }

                        LoadingErrorState.ERROR -> {
                            setItem(NitroOverlayData().apply {
                                overlayType = OverlayType.NO_CONTENT_VIEW
                                overlaySizeType = getOverlaySizeType(
                                    loadingErrorStateData.loadingErrorOverlaySizeType,
                                    OverlaySizeType.FULL_SCREEN
                                )
                                ncvType =
                                    if (NetworkUtils.isNetworkAvailable(applicationContext)) NoContentViewType.TYPE_SOMETHING_WRONG
                                    else NoContentViewType.TYPE_NO_INTERNET
                                ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvData.bgColor = loadingErrorStateData.bgColor ?: ResourceUtils.getColor(R.color.sushi_white)
                            })
                        }

                        LoadingErrorState.EMPTY -> {
                            setItem(NitroOverlayData().apply {
                                overlayType = OverlayType.NO_CONTENT_VIEW
                                overlaySizeType = getOverlaySizeType(
                                    loadingErrorStateData.loadingErrorOverlaySizeType,
                                    OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                                )
                                ncvType = getEmptyNcvType(loadingErrorStateData)
                                ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvData.bgColor = loadingErrorStateData.bgColor ?: ResourceUtils.getColor(R.color.sushi_white)
                            })
                        }

                        LoadingErrorState.NONE -> {
                            setItem(NitroOverlayData().apply {
                                overlayType = getOverlaySizeType(
                                    loadingErrorStateData.loadingErrorOverlaySizeType,
                                    OverlayType.NONE
                                )
                                overlaySizeType = OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                            })
                        }
                        LoadingErrorState.CUSTOM -> {
                                setItem(NitroOverlayData().apply {
                                    overlayType = OverlayType.NO_CONTENT_VIEW
                                    overlaySizeType = getOverlaySizeType(
                                        loadingErrorStateData.loadingErrorOverlaySizeType,
                                        OverlaySizeType.MINI
                                    )
                                    ncvType = getEmptyNcvType(loadingErrorStateData)
                                    ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                        loadingErrorStateData.refreshClickListener?.onClick(it)
                                    }
                                    ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                        loadingErrorStateData.refreshClickListener?.onClick(it)
                                    }
                                    ncvData.bgColor = loadingErrorStateData.bgColor
                                        ?: ResourceUtils.getColor(R.color.sushi_white)
                                    ncvData.imageUrl = loadingErrorStateData.imageUrl
                                    ncvData.titleText = loadingErrorStateData.heading?.text
                                    ncvData.subtitleText = loadingErrorStateData.subHeading?.text
                                    ncvData.textButtonData= loadingErrorStateData.textButtonData
                                })
                        }
                        else -> {
                        }
                    }
                }

                ApiRequestType.PAGINATED -> {
                    when (loadingErrorStateData.state) {

                        LoadingErrorState.LOADING -> {
                            setItem(NitroOverlayData().apply {
                                overlayType = getOverlayType( loadingErrorOverlayType = loadingErrorStateData.loadingErrorOverlayType, defaultValue = OverlayType.PROGRESS_VIEW)
                                overlaySizeType = getOverlaySizeType(
                                    loadingErrorStateData.loadingErrorOverlaySizeType,
                                    OverlaySizeType.RECYCLER_VIEW_ITEM
                                )
                                backgroundColor = loadingErrorStateData.bgColor
                                    ?: ResourceUtils.getColor(R.color.sushi_white)
                                shimmerLayoutID = getShimmerLayoutId(loadingErrorStateData)
                                progressBarSizeType = ProgressBarSizeType.MINI
                            })
                        }

                        LoadingErrorState.ERROR -> {
                            setItem(NitroOverlayData().apply {
                                overlayType = OverlayType.NO_CONTENT_VIEW
                                overlaySizeType = getOverlaySizeType(
                                    loadingErrorStateData.loadingErrorOverlaySizeType,
                                    OverlaySizeType.RECYCLER_VIEW_ITEM
                                )
                                ncvType =
                                    if (NetworkUtils.isNetworkAvailable(applicationContext)) NoContentViewType.TYPE_SOMETHING_WRONG
                                    else NoContentViewType.TYPE_NO_INTERNET
                                ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvData.bgColor = loadingErrorStateData.bgColor ?: ResourceUtils.getColor(R.color.sushi_white)
                            })
                        }

                        LoadingErrorState.EMPTY -> {
                            setItem(NitroOverlayData().apply {
                                overlayType = OverlayType.NO_CONTENT_VIEW
                                overlaySizeType = getOverlaySizeType(
                                    loadingErrorStateData.loadingErrorOverlaySizeType,
                                    OverlaySizeType.RECYCLER_VIEW_ITEM
                                )
                                ncvType = NoContentViewType.TYPE_EMPTY_CONTENT
                                ncvSolidButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvTextButtonRefreshClickListener = OnButtonClickListener {
                                    loadingErrorStateData.refreshClickListener?.onClick(it)
                                }
                                ncvData.bgColor = loadingErrorStateData.bgColor ?: ResourceUtils.getColor(R.color.sushi_white)
                            })
                        }

                        LoadingErrorState.NONE -> {
                            setItem(NitroOverlayData().apply {
                                overlayType = getOverlaySizeType(
                                    loadingErrorStateData.loadingErrorOverlaySizeType,
                                    OverlayType.NONE
                                )
                                overlaySizeType = OverlaySizeType.RECYCLER_VIEW_ITEM
                            })
                        }

                        else -> {
                        }
                    }
                }

                else -> {
                }
            }
        }
    }

    private fun getShimmerLayoutId(loadingErrorStateData: LoadingErrorStateData): Int {
        return loadingErrorStateData.shimmerLayoutId ?: R.layout.shimmer_home_order
    }

    @NoContentViewType
    private fun getEmptyNcvType(loadingErrorStateData: LoadingErrorStateData): Int {
        return when (loadingErrorStateData.screenType) {
            ScreenType.ORDER_HISTORY -> NoContentViewType.TYPE_EMPTY_ORDER
            ScreenType.WALLET -> NoContentViewType.TYPE_EMPTY_WALLET
            ScreenType.FILTERS -> NoContentViewType.TYPE_EMPTY_FILTER
            else -> NoContentViewType.TYPE_CUSTOM
        }
    }

    private fun getOverlaySizeType(
        loadingErrorOverlaySizeType: LoadingErrorOverlaySizeType?,
        defaultValue: Int
    ): Int {
        loadingErrorOverlaySizeType?.let {
            return when (it) {
                LoadingErrorOverlaySizeType.FULL_SCREEN -> OverlaySizeType.FULL_SCREEN
                LoadingErrorOverlaySizeType.FULL_SCREEN_NO_BOUNDS -> OverlaySizeType.FULL_SCREEN_NO_BOUNDS
                LoadingErrorOverlaySizeType.MINI -> OverlaySizeType.MINI
                LoadingErrorOverlaySizeType.RECYCLER_VIEW_ITEM_FILL -> OverlaySizeType.RECYCLER_VIEW_ITEM_FILL
                LoadingErrorOverlaySizeType.RECYCLER_VIEW_ITEM -> OverlaySizeType.RECYCLER_VIEW_ITEM
                LoadingErrorOverlaySizeType.FULL_SCREEN_WITH_PADDING -> OverlaySizeType.FULL_SCREEN_WITH_PADDING
                LoadingErrorOverlaySizeType.NO_CHANGE -> OverlaySizeType.NO_CHANGE
            }
        }
        return defaultValue
    }

    private fun getOverlayType(
        loadingErrorOverlayType: LoadingErrorOverlayType?,
        defaultValue: Int
    ): Int {
        loadingErrorOverlayType?.let {
            return when (it) {
                LoadingErrorOverlayType.NONE-> OverlayType.NONE
                LoadingErrorOverlayType.NO_CONTENT_VIEW -> OverlayType.NO_CONTENT_VIEW
                LoadingErrorOverlayType.PROGRESS_VIEW -> OverlayType.PROGRESS_VIEW
                LoadingErrorOverlayType.SHIMMER_VIEW -> OverlayType.SHIMMER_VIEW
            }
        }
        return defaultValue
    }
}