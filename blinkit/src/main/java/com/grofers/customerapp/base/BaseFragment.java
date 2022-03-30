/*
 * Copyright 2015 Amandeep Anguralla
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.grofers.customerapp.base;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.grofers.customerapp.base.interfaces.ChangeFragment;
import com.grofers.customerapp.common.CommonLib;
import com.grofers.customerapp.common.GrofersToast;

import javax.inject.Inject;

/**
 * Created by Amandeep Anguralla on 3/19/15.
 */
public abstract class BaseFragment extends Fragment {

    protected Context mContext;
    private ChangeFragment mChangeFragment;

//    @Inject
//    protected UniversalAttributes universalAttributes;
//
//    @Inject
//    protected AnalyticsManager analyticsManager;
//
//    @Inject
//    protected GrofersDatabaseManager grofersDatabaseManager;
//
//    @Inject
//    protected ApiManager apiManager;
//
//    @Inject
//    protected DeeplinkAction deeplinkAction;

    protected GrofersToast grofersToast;

    private String uniqueId;
    private String screenEntrySource;

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
//        AndroidSupportInjection.inject(this);
        mContext = context;
        grofersToast = new GrofersToast(mContext);
        if (context instanceof ChangeFragment)
            mChangeFragment = (ChangeFragment) context;
        else
            throw new ClassCastException(context.getClass().getSimpleName() + " does not implement ChangeFragment interface");
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        populateAttrsFromBundle(savedInstanceState);
        super.onCreate(savedInstanceState);
    }

    @Override
    public void onStart() {
        super.onStart();
//        universalAttributes.updateScreenAttribute(true, this, screenAttributesHandler.getScreenAttributes());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
//        if (ScreenVisitTrackMode.AUTO == getScreenVisitMode()) {
//            trackScreenVisit();
//        }
    }

//    protected void trackScreenVisit() {
//        if (getPageVisitHandler() != null && getScreenVisitMode() != ScreenVisitTrackMode.NONE) {
//            getPageVisitHandler().trackScreenVisit(getScreenAttributesModel());
//        }
//    }
//
//    @Override
//    public ITrackScreen getPageVisitHandler() {
//        if (trackScreenManager == null) {
//            trackScreenManager = new TrackScreenManager();
//        }
//        return trackScreenManager;
//    }
//
//    @NotNull
//    @Override
//    public ScreenVisitTrackMode getScreenVisitMode() {
//        return ScreenVisitTrackMode.NONE;
//    }
//
//    @NotNull
//    @Override
//    abstract public ScreenType getScreenType();
//
//    protected PageMeta getScreenMetaFromResponse() {
//        return null;
//    }
//
//    @NotNull
//    @Override
//    public PageAttributesModel getScreenAttributesModel() {
//        return new PageAttributesModel(getScreenUUID(), PageMetaUtils.constructPageMeta(getScreenMetaFromResponse(), getScreenType(), getCustomScreenProperties()));
//    }
//
//    public HashMap<String, Object> getCustomScreenProperties() {
//        return null;
//    }

    @Override
    public void onResume() {
        super.onResume();
        updatePageAttributes();
//        analyticsManager.sendScreenVisitEvent(this);
    }

    protected void updatePageAttributes() {
//        PageAttributesHandler.INSTANCE.updatePage(getScreenAttributesModel());
    }

    protected ChangeFragment getFragmentLoader() {
        return this.mChangeFragment;
    }

    protected void hideKeyboard(View view) {
        InputMethodManager imm = ((InputMethodManager) mContext.getSystemService(Context.INPUT_METHOD_SERVICE));
        if (imm != null)
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    protected void showKeyboard(final View view) {
        view.postDelayed(new Runnable() {
            @Override
            public void run() {
                view.requestFocus();
                InputMethodManager imm = (InputMethodManager) mContext.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null)
                    imm.showSoftInput(view, InputMethodManager.RESULT_UNCHANGED_SHOWN);
            }
        }, 50);
    }

    protected void showAToast(final String st) {
        grofersToast.showToastMessage(st);
    }

    public boolean onBackPressed() {
        return true;
    }

    public Context getContext() {
        return this.mContext;
    }

    @Override
    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        populateAttrsFromBundle(savedInstanceState);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(CommonLib.BundleConstants.SCREEN_UUID, uniqueId);
        outState.putString(CommonLib.BundleConstants.ENTRY_SOURCE, screenEntrySource);
    }

    private void populateAttrsFromBundle(@Nullable Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            // unique id
            if (savedInstanceState.containsKey(CommonLib.BundleConstants.SCREEN_UUID)) {
                uniqueId = savedInstanceState.getString(CommonLib.BundleConstants.SCREEN_UUID);
            }
            // entry source
            if (savedInstanceState.containsKey(CommonLib.BundleConstants.DEEPLINK)) {
                String deeplink = savedInstanceState.getString(CommonLib.BundleConstants.DEEPLINK);
                if (deeplink != null) {
                    Uri parsedDeeplink = Uri.parse(deeplink);
                    screenEntrySource = parsedDeeplink.getQueryParameter(CommonLib.BundleConstants.ENTRY_SOURCE);
                }
            } else if (savedInstanceState.containsKey(CommonLib.BundleConstants.ENTRY_SOURCE)) {
                screenEntrySource = savedInstanceState.getString(CommonLib.BundleConstants.ENTRY_SOURCE);
            }
        }
    }
}
