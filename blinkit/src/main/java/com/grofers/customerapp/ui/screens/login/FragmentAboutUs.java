package com.grofers.customerapp.ui.screens.login;

import com.grofers.customerapp.base.BaseFragment;

public class FragmentAboutUs extends BaseFragment {

//    private final String LOG_TAG = FragmentAboutUs.class.getSimpleName();
//
//    @Inject
//    protected RemoteConfigUtils remoteConfigUtils;
//
//    @BindView(R.id.desc_about_us)
//    protected TextView txtAboutUs;
//
//    @BindView(R.id.about_us_version)
//    protected TextView aboutUsVersion;
//
//    @BindView(R.id.relative_privacy_policy)
//    protected ViewGroup privacyPolicyRelative;
//
//    @BindView(R.id.relative_terms_conditions)
//    protected ViewGroup termsConditionsRelative;
//
//    @Nullable
//    @Override
//    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
//        super.onCreateView(inflater, container, savedInstanceState);
//        return inflater.inflate(R.layout.fragment_aboutus, container, false);
//    }
//
//    @Override
//    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
//        super.onViewCreated(view, savedInstanceState);
//        ButterKnife.bind(this, view);
//        UIUtils.toggleVisibilityAndSetText(remoteConfigUtils.getAppAboutUsText(), txtAboutUs);
//        aboutUsVersion.setText(getString(R.string.about_us_v) + CommonLib.Headers.appVersionName);
//        privacyPolicyRelative.setOnClickListener(this);
//        termsConditionsRelative.setOnClickListener(this);
//    }
//
//    @Override
//    public void onResume() {
//        super.onResume();
//        initializeActionBar();
//    }
//
//    @Override
//    public void onClick(View view) {
//        Bundle bundle = new Bundle();
//        switch (view.getId()) {
//            case R.id.relative_privacy_policy:
//                bundle.putString(CommonLib.BundleConstants.URL, remoteConfigUtils.getPrivacyPolicyUrl());
//                bundle.putString(CommonLib.BundleConstants.TITLE, getString(R.string.str_privacy_policty));
//                getFragmentLoader().loadFragment(bundle, ActivityAboutUs.ID_ABOUT_US_DETAIL, "privacy_policy");
//                break;
//            case R.id.relative_terms_conditions:
//                bundle.putString(CommonLib.BundleConstants.URL, remoteConfigUtils.getTermsAndConditionsUrl());
//                bundle.putString(CommonLib.BundleConstants.TITLE, getString(R.string.str_terms_conditions));
//                getFragmentLoader().loadFragment(bundle, ActivityAboutUs.ID_ABOUT_US_DETAIL, "terms&conditions");
//                break;
//            default:
//                throw new UnsupportedOperationException("Id not found " + view.getId());
//
//        }
//    }
//
//    private void initializeActionBar() {
//        final ViewGroup actionBarLayout = (ViewGroup) ((ActivityAboutUs) getContext()).getLayoutInflater().inflate(R.layout.action_bar_common, null);
//
//        // Set up your ActionBar
//        final ActionBar actionBar = getActionBarAboutUs();
//        actionBar.setDisplayShowHomeEnabled(true);
//        actionBar.setDisplayShowTitleEnabled(false);
//        actionBar.setDisplayShowCustomEnabled(true);
//        actionBar.setHomeButtonEnabled(true);
//        actionBar.setDisplayHomeAsUpEnabled(true);
//        actionBar.setCustomView(actionBarLayout);
//        actionBar.setElevation(1f);
//
//        TextView title = actionBarLayout.findViewById(R.id.common_action_bar_title);
//        title.setText(getString(R.string.title_aboutUs));
//    }
//
//    private ActionBar getActionBarAboutUs() {
//        return ((ActivityAboutUs) getContext()).getSupportActionBar();
//    }
//
//    @NotNull
//    @Override
//    public ScreenVisitTrackMode getScreenVisitMode() {
//        return ScreenVisitTrackMode.AUTO;
//    }
//
//    @NotNull
//    @Override
//    public ScreenType getScreenType() {
//        return ScreenType.AboutUsPage;
//    }
}
