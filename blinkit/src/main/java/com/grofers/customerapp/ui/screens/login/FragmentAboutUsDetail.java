package com.grofers.customerapp.ui.screens.login;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.widget.Toolbar;

import com.grofers.annotations.DaggerFragment;
import com.grofers.customerapp.R;
import com.grofers.customerapp.activities.ActivityVerification;
import com.grofers.customerapp.activities.BaseActivity;
import com.grofers.customerapp.analyticsv2.screen.ScreenType;
import com.grofers.customerapp.analyticsv2.screen.ScreenVisitTrackMode;
import com.grofers.customerapp.base.BaseFragment;
import com.grofers.customerapp.interfaces.LegacyWebViewCallback;
import com.grofers.customerapp.utils.CommonLib;
import com.grofers.customerapp.webview.GrofersWebView;

import org.jetbrains.annotations.NotNull;

import fr.castorflex.android.circularprogressbar.CircularProgressBar;

@DaggerFragment(isEFragment = false)
public class FragmentAboutUsDetail extends BaseFragment implements LegacyWebViewCallback {

    private final String LOG_TAG = FragmentAboutUsDetail.class.getSimpleName();

    private GrofersWebView webView;
    private String url, title;
    private CircularProgressBar mCircularProgressBar;
    private BaseActivity parentActivity;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        if (savedInstanceState == null) {
            Bundle bundle = getArguments();
            url = bundle.getString(CommonLib.BundleConstants.URL);
            title = bundle.getString(CommonLib.BundleConstants.TITLE);
        } else {
            url = savedInstanceState.getString(CommonLib.BundleConstants.URL);
            title = savedInstanceState.getString(CommonLib.BundleConstants.TITLE);
        }

        View view = inflater.inflate(R.layout.fragment_aboutus_detail, container, false);
        webView = view.findViewById(R.id.aboutUs_web_view);
        webView.setEnabled(false);
        mCircularProgressBar = view.findViewById(R.id.web_loading_progress);
        mCircularProgressBar.setVisibility(View.VISIBLE);
        webView.setCircularProgressBar(mCircularProgressBar);
        webView.loadUrl(url);
        setHasOptionsMenu(true);
        setupActionBar(view.findViewById(R.id.toolbar));
        return view;
    }

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        if (activity instanceof BaseActivity)
            parentActivity = (BaseActivity) activity;
        else
            throw new ClassCastException(activity.getClass().getSimpleName() + " is not parent activity of FragmentAboutUsDetail");
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(CommonLib.BundleConstants.URL, url);
        outState.putString(CommonLib.BundleConstants.TITLE, title);
    }

    private void setupActionBar(Toolbar toolbar) {
        if (toolbar == null) return;
        final ActionBar actionBar;
        if (getContext() != null){
            ((ActivityVerification)getContext()).setSupportActionBar(toolbar);
            actionBar = ((ActivityVerification)getContext()).getSupportActionBar();
            if (actionBar != null) {
                actionBar.setDisplayShowHomeEnabled(true);
                actionBar.setDisplayShowCustomEnabled(true);
                actionBar.setDisplayHomeAsUpEnabled(true);
                actionBar.setElevation(0f);
            }
        }
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            if (getContext() != null) {
                ((ActivityVerification) getContext()).onBackPressed();
            }
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
        mCircularProgressBar.setVisibility(View.GONE);
        view.stopLoading();
        Bundle bundle = new Bundle();
        bundle.putString(CommonLib.BundleConstants.URL, url);
        bundle.putString(CommonLib.BundleConstants.TITLE, title);
        getFragmentLoader().loadFragment(bundle, CommonLib.ID_NO_INTERNET, CommonLib.TAG_NO_INTERNET);
    }

    @NotNull
    @Override
    public ScreenVisitTrackMode getScreenVisitMode() {
        return ScreenVisitTrackMode.AUTO;
    }

    @NotNull
    @Override
    public ScreenType getScreenType() {
        return ScreenType.AboutUsDetailPage;
    }
}
