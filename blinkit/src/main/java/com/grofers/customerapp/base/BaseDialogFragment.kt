package com.grofers.customerapp.fragments

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.grofers.customerapp.analyticsv2.screen.*
import com.grofers.customerapp.analyticsv2.screen.pageattributes.PageAttributesHandler
import com.grofers.customerapp.analyticsv2.screen.pageattributes.PageAttributesModel
import com.grofers.customerapp.models.widgets.PageMeta
import com.grofers.customerapp.utils.analytics.PageMetaUtils
import java.util.HashMap

abstract class BaseDialogFragment: DialogFragment(), TrackableScreen {

    companion object {
        const val ARG_PARENT_PAGE_ATTRIBUTES_MODEL = "parent_page_attrs"
    }

    private var trackScreenManager: ITrackScreen? = null
    private var rootView: View? = null
    private lateinit var parentPageAttributesModel: PageAttributesModel

    /**
     * always use this method to create default bundle arguments for fragment extending this base fragment
     */
    fun createBundle(parentPageAttributesModel: PageAttributesModel): Bundle {
        return Bundle().apply {
            putParcelable(ARG_PARENT_PAGE_ATTRIBUTES_MODEL, parentPageAttributesModel)
        }
    }

    /**
     * use this method to unpack attributes from arguments of fragment
     */
    fun unpackBundle() {
        parentPageAttributesModel = arguments?.getParcelable(ARG_PARENT_PAGE_ATTRIBUTES_MODEL)
                ?: PageAttributesHandler.getCurrentPageModel()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(getLayoutId(), container,
                false)
        unpackBundle()
        if (ScreenVisitTrackMode.AUTO === getScreenVisitMode()) {
            trackScreenVisit()
        }
        return rootView
    }

    abstract fun getLayoutId(): Int

    override fun onResume() {
        super.onResume()
        if (getScreenVisitMode() !== ScreenVisitTrackMode.NONE) {
            PageAttributesHandler.updateSubPage(getScreenAttributesModel())
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        PageAttributesHandler.removeSubPage(getScreenUUID())
    }

    override fun getPageVisitHandler(): ITrackScreen? {
        if (trackScreenManager == null) {
            trackScreenManager = TrackSubPageManager(parentPageAttributesModel)
        }
        return trackScreenManager
    }

    abstract override fun getScreenVisitMode(): ScreenVisitTrackMode

    override fun getScreenEntrySource(): String? {
        // not needed
        return null
    }

    abstract override fun getScreenType(): ScreenType

    override fun getScreenUUID(): String {
        return parentPageAttributesModel.pageInstanceUniqueId
    }

    override fun getScreenAttributesModel(): PageAttributesModel {
        return PageAttributesModel(getScreenUUID(), PageMetaUtils.constructPageMeta(getScreenMetaFromResponse(), getScreenType(), getCustomScreenProperties()))
    }

    override fun getCustomScreenProperties(): HashMap<String, Any?>? {
        // override this to add custom keys in dialog visits
        return null
    }

    private fun getScreenMetaFromResponse(): PageMeta? {
        return null
    }

    private fun trackScreenVisit() {
        if (getPageVisitHandler() != null && getScreenVisitMode() !== ScreenVisitTrackMode.NONE) {
            getPageVisitHandler()!!.trackScreenVisit(getScreenAttributesModel())
        }
    }

}