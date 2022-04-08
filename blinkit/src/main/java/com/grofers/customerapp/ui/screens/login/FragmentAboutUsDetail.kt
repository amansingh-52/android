package com.grofers.customerapp.ui.screens.login

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebViewClient
import com.grofers.customerapp.base.toolbar.BaseToolbarFragment
import com.grofers.customerapp.common.CommonLib
import com.grofers.customerapp.databinding.FragmentAboutusDetailBinding


class FragmentAboutUsDetail : BaseToolbarFragment<FragmentAboutusDetailBinding>() {
    //    private val LOG_TAG = FragmentAboutUsDetail::class.java.simpleName
//    private var webView: WebView? = null
//    private var url: String? = null
//    private var title: String? = null
//
//    //private CircularProgressBar mCircularProgressBar;
//    private var parentActivity: BaseActivity? = null
//    override fun onCreateView(
//        inflater: LayoutInflater,
//        container: ViewGroup?,
//        savedInstanceState: Bundle?
//    ): View? {
//        super.onCreateView(inflater, container, savedInstanceState)
//        if (savedInstanceState == null) {
//            val bundle = arguments
//            url = bundle!!.getString(CommonLib.BundleConstants.URL)
//            title = bundle.getString(CommonLib.BundleConstants.TITLE)
//        } else {
//            url = savedInstanceState.getString(CommonLib.BundleConstants.URL)
//            title = savedInstanceState.getString(CommonLib.BundleConstants.TITLE)
//        }
//        val view: View = inflater.inflate(R.layout.fragment_aboutus_detail, container, false)
//        webView = view.findViewById(R.id.aboutUs_web_view)
//        webView.getSettings().javaScriptEnabled
//        webView.setWebViewClient(WebViewClient())
//        webView.setEnabled(false)
//        //        mCircularProgressBar = view.findViewById(R.id.web_loading_progress);
////        mCircularProgressBar.setVisibility(View.VISIBLE);
////        webView.setCircularProgressBar(mCircularProgressBar);
//        webView.loadUrl(url!!)
//        setHasOptionsMenu(true)
//        setupActionBar(view.findViewById(R.id.toolbar))
//        return view
//    }
//
//    override fun onAttach(activity: Activity) {
//        super.onAttach(activity)
//        parentActivity =
//            if (activity is BaseActivity) activity else throw ClassCastException(
//                activity.javaClass.simpleName + " is not parent activity of FragmentAboutUsDetail"
//            )
//    }
//
//    override fun onSaveInstanceState(outState: Bundle) {
//        super.onSaveInstanceState(outState)
//        outState.putString(CommonLib.BundleConstants.URL, url)
//        outState.putString(CommonLib.BundleConstants.TITLE, title)
//    }
//
//    private fun setupActionBar(toolbar: Toolbar?) {
//        if (toolbar == null) return
//        val actionBar: ActionBar
//        if (context != null) {
//            (context as ActivityVerification?).setSupportActionBar(toolbar)
//            actionBar = (context as ActivityVerification?).getSupportActionBar()
//            if (actionBar != null) {
//                actionBar.setDisplayShowHomeEnabled(true)
//                actionBar.setDisplayShowCustomEnabled(true)
//                actionBar.setDisplayHomeAsUpEnabled(true)
//                actionBar.elevation = 0f
//            }
//        }
//    } //    @Override
//    //    public boolean onOptionsItemSelected(MenuItem item) {
//    //        if (item.getItemId() == android.R.id.home) {
//    //            if (getContext() != null) {
//    //                ((ActivityVerification) getContext()).onBackPressed();
//    //            }
//    //        }
//    //        return super.onOptionsItemSelected(item);
//    //    }
//    //
//    //    @Override
//    //    public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
//    //        //mCircularProgressBar.setVisibility(View.GONE);
//    //        view.stopLoading();
//    //        Bundle bundle = new Bundle();
//    //        bundle.putString(CommonLib.BundleConstants.URL, url);
//    //        bundle.putString(CommonLib.BundleConstants.TITLE, title);
//    //        getFragmentLoader().loadFragment(bundle, CommonLib.ID_NO_INTERNET, CommonLib.TAG_NO_INTERNET);
//    //    }
//    //    @NotNull
//    //    @Override
//    //    public ScreenVisitTrackMode getScreenVisitMode() {
//    //        return ScreenVisitTrackMode.AUTO;
//    //    }
//    //
//    //    @NotNull
//    //    @Override
//    //    public ScreenType getScreenType() {
//    //        return ScreenType.AboutUsDetailPage;
//    //    }
    override val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> FragmentAboutusDetailBinding
        get() = FragmentAboutusDetailBinding::inflate

    var url: String? = null

    var title: String? = null


    override fun setup() {
        title?.let { setScreenTitle(it) }
        initViews()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        if (savedInstanceState == null) {
            val bundle = arguments
            url = bundle?.getString(CommonLib.BundleConstants.URL)
            title = bundle?.getString(CommonLib.BundleConstants.TITLE)
        } else {
            url = savedInstanceState.getString(CommonLib.BundleConstants.URL)
            title = savedInstanceState.getString(CommonLib.BundleConstants.TITLE)
        }
        return super.onCreateView(inflater, container, savedInstanceState)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(CommonLib.BundleConstants.URL, url)
        outState.putString(CommonLib.BundleConstants.TITLE, title)
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun initViews() {
        Log.i("url", url.toString())
        url?.let { binding.aboutUsWebView.loadUrl(it) }
        binding.aboutUsWebView.settings.javaScriptEnabled = true
        binding.aboutUsWebView.webViewClient = WebViewClient()
    }


    companion object {
        @JvmStatic
        fun newInstance(bundle: Bundle?) =
            FragmentAboutUsDetail().apply {
                arguments = bundle ?: Bundle()
            }
    }

    override fun getInitialScreenTitle(): String = ""

}