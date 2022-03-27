//package com.grofers.customerapp.ui.screens.locationPicker;
//
//import android.app.Activity;
//import android.content.Context;
//import android.content.Intent;
//import android.location.Location;
//import android.location.LocationManager;
//import android.os.Bundle;
//import android.text.Editable;
//import android.text.TextUtils;
//import android.text.TextWatcher;
//import android.view.Gravity;
//import android.view.MenuItem;
//import android.view.View;
//import android.view.ViewGroup;
//import android.view.inputmethod.EditorInfo;
//import android.view.inputmethod.InputMethodManager;
//import android.widget.ImageView;
//import android.widget.TextView;
//
//import androidx.annotation.NonNull;
//import androidx.annotation.Nullable;
//import androidx.appcompat.widget.Toolbar;
//import androidx.core.content.ContextCompat;
//import androidx.fragment.app.DialogFragment;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.grofers.annotations.AnalyticsVisit;
//import com.grofers.annotations.AnalyticsVisitParamValue;
//import com.grofers.annotations.DaggerActivity;
//import com.grofers.customerapp.R;
//import com.grofers.customerapp.adapters.AdapterLocalitySearch;
//import com.grofers.customerapp.analyticsv2.BrowsingFlowAnalytics;
//import com.grofers.customerapp.analyticsv2.events.models.EventConstants;
//import com.grofers.customerapp.analyticsv2.screen.ScreenType;
//import com.grofers.customerapp.analyticsv2.screen.ScreenVisitTrackMode;
//import com.grofers.customerapp.customclickhandlers.RecyclerViewItemClick;
//import com.grofers.customerapp.customdialogs.CustomDialogBox;
//import com.grofers.customerapp.customviews.EditTextRegularFontKeyboard;
//import com.grofers.customerapp.customviews.IconTextView;
//import com.grofers.customerapp.data.DBWrapper;
//import com.grofers.customerapp.interfaces.CustomListener;
//import com.grofers.customerapp.interfaces.NoticeDialogListener;
//import com.grofers.customerapp.interfaces.RetroErrorListener;
//import com.grofers.customerapp.locationService.AutoSuggestionApiListener;
//import com.grofers.customerapp.locationService.ILocationPresenter;
//import com.grofers.customerapp.locationService.LocationDetailApiListener;
//import com.grofers.customerapp.locationService.LocationProvider;
//import com.grofers.customerapp.locationService.LocationService;
//import com.grofers.customerapp.log.Log;
//import com.grofers.customerapp.models.GeoCodeJSON.GooglePlacesLocationObject;
//import com.grofers.customerapp.models.GeoCodeJSON.PlacesApiKeyResult;
//import com.grofers.customerapp.models.address.Address;
//import com.grofers.customerapp.models.address.AddressList;
//import com.grofers.customerapp.models.locationInfo.CoordinatesModel;
//import com.grofers.customerapp.models.orderhistory.RecyclerItem;
//import com.grofers.customerapp.singletons.DeviceLocation;
//import com.grofers.customerapp.singletons.MerchantChange;
//import com.grofers.customerapp.utils.AddressSelectionType;
//import com.grofers.customerapp.utils.AddressUtils;
//import com.grofers.customerapp.utils.Api;
//import com.grofers.customerapp.utils.CommonLib;
//import com.grofers.customerapp.utils.PermissionUtils;
//import com.grofers.customerapp.utils.RemoteConfigUtils;
//import com.grofers.customerapp.utils.analytics.AnalyticsManager;
//
//import org.androidannotations.annotations.AfterViews;
//import org.androidannotations.annotations.Bean;
//import org.androidannotations.annotations.Click;
//import org.androidannotations.annotations.EActivity;
//import org.androidannotations.annotations.EditorAction;
//import org.androidannotations.annotations.FocusChange;
//import org.androidannotations.annotations.InstanceState;
//import org.androidannotations.annotations.Receiver;
//import org.androidannotations.annotations.TextChange;
//import org.androidannotations.annotations.BindView;
//import org.jetbrains.annotations.NotNull;
//import org.json.JSONArray;
//import org.json.JSONException;
//import org.json.JSONObject;
//
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//
//import javax.inject.Inject;
//
//import butterknife.BindView;
//import fr.castorflex.android.circularprogressbar.CircularProgressBar;
//
//public class ActivityPickLocality extends AuthBaseActivity
//        implements NoticeDialogListener, DeviceLocation.DeviceLocationResultCallback,
//        EditTextRegularFontKeyboard.OnBackPressedInterface {
//    private static final String LOG_TAG = ActivityPickLocality.class.getSimpleName();
//
//    private static final int LOCATION_SETTINGS = 111;
//
//    private final int TYPE_CLEAR = 0;
//
//    private final int TYPE_SUGGESTION = 1;
//
//    private final int TYPE_CACHED_SEARCH = 2;
//
//    private final int ID_FETCH_ADDRESS_SERVICEABILITY = -1;
//
//    @Inject
//    protected RemoteConfigUtils remoteConfigUtils;
//
//    @Inject
//    protected DeviceLocation deviceLocation;
//
//    @Inject
//    protected MerchantChange merchantChange;
//
//    @Inject
//    protected LocationProvider locationProvider;
//
//    @BindView(R.id.toolbar_search)
//    protected Toolbar toolbarSearch;
//
//    @BindView(R.id.ll_use_my_location)
//    protected ViewGroup useMyLocationLL;
//
//    @BindView(R.id.ll_no_result)`
//    protected ViewGroup noResultLL;
//
//    @BindView(R.id.tv_no_result_title)
//    protected TextView noResultTitle;
//
//    @BindView(R.id.search_edittext)
//    protected EditTextRegularFontKeyboard editText;
//
//    @BindView(R.id.ic_delete)
//    protected IconTextView delete;
//
//    @BindView(R.id.ic_back)
//    protected IconTextView back;
//
//    @BindView(R.id.localities_list_recycler_view)
//    protected RecyclerView mRecyclerView;
//
//    @BindView(R.id.pb_search)
//    protected CircularProgressBar mProgressBar;
//
//    @BindView(R.id.fl_location_container)
//    ViewGroup fragmentContainer;
//
//    @BindView(R.id.non_deliverable)
//    protected ViewGroup nonDeliverable;
//
//    @BindView(R.id.choose_ic_pic)
//    protected ImageView nonDeliverableIcon;
//
//    @BindView(R.id.non_deliverable_title)
//    protected TextView nonDeliverableTitle;
//
//    @BindView(R.id.non_deliverable_txt)
//    protected TextView nonDeliverableTxt;
//
//    @BindView(R.id.option)
//    protected TextView nonDeliverableOption;
//
//    @BindView(R.id.option_2_button)
//    protected TextView nonDeliverableUseLoc;
//    @InstanceState
//    protected ArrayList<Address> addresses;
//
//    @InstanceState
//    protected boolean addressesFetched, refreshRequired = true, reloadSuggestions = true;
//
//    @InstanceState
//    protected GooglePlacesLocationObject placesLocationObject;
//
//    private String apiKey;
//
//    @InstanceState
//    protected boolean isBrowsingLocations = false;
//
//    private enum PermissionStatus {
//        RESET, GRANTED, DENIED
//    }
//
//    private enum SelectedAddressType {
//        CURRENT_LOC, SAVED_LOC, RECENT_LOC, SEARCHED_LOC
//    }
//
//    private PermissionStatus permissionGrantedAndGetLocation;
//
//    private String citiesForDisplay;
//
//    private String searchQuery = CommonLib.DEFAULT;
//    private String searchIndex = CommonLib.DEFAULT;
//
//    private boolean showLaunchPermSetting = false;
//
//    @Bean
//    protected AdapterLocalitySearch mAdapter;
//
//    private List<GooglePlacesLocationObject> mSuggestionsList;
//
//    private List<RecyclerItem> recyclerItems;
//
//    private LocationManager locationManager;
//
//    private boolean fetchedNewApiKey, suggestionClicked;
//    private boolean isNonServiceableScreen;
//
//    private LocationService locationService;
//    private ILocationPresenter locationPresenter;
//    private SelectedAddressType selectedAddressType;
//    private Address retryAddressObject;
//    private GooglePlacesLocationObject retryLocationObject;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        permissionGrantedAndGetLocation = PermissionStatus.RESET;
//        mSuggestionsList = new ArrayList<>();
//        isBrowsingLocations = getIntent().getBooleanExtra(CommonLib.BundleConstants.IS_BROWSING_LOCATIONS, false);
//        setFragmentContainerID(R.id.fl_location_container);
//        locationService = locationProvider.getInstance();
//        locationPresenter = locationProvider.getPresenterInstance();
//    }
//
//    @AfterViews
//    void initialize() {
//        setSupportActionBar(toolbarSearch);
//        useMyLocationLL.requestFocus();
//        back.setOnClickListener(v -> onBackPressed());
//
//        apiKey = CommonLib.API_KEY;
//        citiesForDisplay = DBWrapper.get(CommonLib.SharedPrefsKeys.CITIES_STRING, "");
//        LinearLayoutManager mLayoutManager = new LinearLayoutManager(this);
//        mRecyclerView.setLayoutManager(mLayoutManager);
//        mRecyclerView.setHasFixedSize(true);
//        delete.setVisibility(View.GONE);
//        RecyclerViewItemClick.addTo(mRecyclerView)
//                .setOnItemClickListener(new RecyclerViewItemClick.OnItemClickListener() {
//                    @Override
//                    public void onItemClicked(RecyclerView recyclerView, int position, View v) {
//                        try {
//                            onSuggestionClick(position);
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//                });
//        mRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
//            @Override
//            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
//                super.onScrollStateChanged(recyclerView, newState);
//                if (newState == RecyclerView.SCROLL_STATE_DRAGGING)
//                    hideKeyboard(editText);
//            }
//
//        });
//        beforeSearch();
//        startSearchingForEmpty();
//        editText.setOnBackPressedInterface(this);
//    }
//
//    @Click({R.id.ll_use_my_location, R.id.option_2_button})
//    void useMyLocationClicked() {
//        selectedAddressType = SelectedAddressType.CURRENT_LOC;
//        if (PermissionUtils
//                .hasPermission(PermissionUtils.REQUEST_LOCATION, ActivityPickLocality.this)) {
//            if (locationManager == null) {
//                locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
//            }
//            requestLocation();
//        } else {
//            if (PermissionUtils.hasAskedBefore(PermissionUtils.REQUEST_LOCATION) &&
//                    !PermissionUtils.shouldShowRPR(PermissionUtils.requestCodeMap.get(PermissionUtils.REQUEST_LOCATION), ActivityPickLocality.this)) {
//                showLaunchPermSettingDialog();
//            } else {
//                PermissionUtils.requestPermissions(new int[]{PermissionUtils.REQUEST_LOCATION}, ActivityPickLocality.this, PermissionUtils.REQUEST_LOCATION);
//            }
//        }
//    }
//
//    @Click(R.id.ic_delete)
//    void onDeleteClicked() {
//        if (isNonServiceableScreen) {
//            isNonServiceableScreen = false;
//        }
//        mProgressBar.setVisibility(View.GONE);
//        suggestionClicked = false;
//        editText.setText("");
//        beforeSearch();
//        startSearchingForEmpty();
//    }
//
//    @FocusChange(R.id.search_edittext)
//    void onEditTxtFocusChange(View v, boolean hasFocus) {
//        if (hasFocus) {
//            showKeyboard(editText);
//        } else {
//            hideKeyboard(editText);
//        }
//    }
//
//    @Override
//    public void backPressedEditText() {
//        if (editText.isCursorVisible()) {
//            hideKeyboard(editText);
//        } else {
//            super.onBackPressed();
//        }
//    }
//
//    @Click(R.id.search_edittext)
//    void showSuggestionList() {
//        nonDeliverable.setVisibility(View.GONE);
//        mRecyclerView.setVisibility(View.VISIBLE);
//        showKeyboard(editText);
//        editText.setCursorVisible(true);
//    }
//
//    @TextChange(R.id.search_edittext)
//    void onEditTxtChanged(CharSequence s) {
//        if (suggestionClicked) {
//            return;
//        }
//
//        if (TextUtils.isEmpty(s) || s.toString().length() <= 2) {
//            showSuggestionList();
//            delete.setVisibility(View.GONE);
//        } else {
//            delete.setVisibility(View.VISIBLE);
//            updateSuggestionsAdapter(TYPE_CLEAR);
//        }
//    }
//
//    @EditorAction(R.id.search_edittext)
//    void onEditorAction(TextView v, int actionId) {
//        if (actionId == EditorInfo.IME_ACTION_SEARCH) {
//            hideKeyboard(editText);
//            searchQuery = v.getText().toString();
//            startSearching(searchQuery);
//        }
//    }
//
//    @Override
//    protected void onStart() {
//        if (mGoogleApiClient != null) {
//            mGoogleApiClient.connect();
//        }
//        super.onStart();
//    }
//
//    @Override
//    protected void onStop() {
//        if (mGoogleApiClient != null && mGoogleApiClient.isConnected()) {
//            mGoogleApiClient.disconnect();
//        }
//        super.onStop();
//    }
//
//    @Override
//    public boolean onOptionsItemSelected(MenuItem item) {
//        if (item.getItemId() == android.R.id.home) {
//            finish();
//            overridePendingTransition(R.anim.slide_in_from_left, R.anim.slide_out_to_right);
//        }
//        return super.onOptionsItemSelected(item);
//    }
//
//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//
//        switch (requestCode) {
//            case LOCATION_SETTINGS: {
//                if (resultCode == Activity.RESULT_OK) {
//                    requestLocation();
//                }
//                break;
//            }
//            case CommonLib.DialogConstants.ID_PICK_LOCALITY: {
//                if (!isFromOnBoarding() && resultCode == RESULT_OK && data != null) {
//                    setResult(RESULT_OK, data);
//                    finish();
//                }
//                break;
//            }
//        }
//    }
//
//    @Override
//    public void loadFragment(Bundle bundle, int fragmentId, String tag) {
//        super.loadFragment(bundle, fragmentId, tag);
//        toolbarSearch.setVisibility(View.GONE);
//        useMyLocationLL.setVisibility(View.GONE);
//        mRecyclerView.setVisibility(View.GONE);
//        switch (fragmentId) {
//            case CommonLib.ID_SERVER_ERROR:
//                loadServerErrorFragment();
//                break;
//            case CommonLib.ID_NO_INTERNET:
//                loadNoInternetFragment();
//                break;
//            default:
//                break;
//        }
//    }
//
//    private void beforeSearch() {
//        if (isNonServiceableScreen) {
//            isNonServiceableScreen = false;
//        }
//        delete.setVisibility(View.GONE);
//        mRecyclerView.setVisibility(View.VISIBLE);
//    }
//
//    private void startSearchingForEmpty() {
//        refreshRequired = true;
//        mProgressBar.setVisibility(View.GONE);
//        retrieveLocalityList();
//        useMyLocationLL.setVisibility(View.VISIBLE);
//    }
//
//    private void beforeActualSearching() {
//        useMyLocationLL.setVisibility(View.GONE);
//        mProgressBar.setVisibility(View.VISIBLE);
//        mSuggestionsList.clear();
//        delete.setVisibility(View.VISIBLE);
//    }
//
//    protected void startSearching(final String text) {
//        if (isNonServiceableScreen) {
//            isNonServiceableScreen = false;
//        }
//        mRecyclerView.setVisibility(View.VISIBLE);
//
//        if (TextUtils.isEmpty(text)) {
//            retrieveLocalityList();
//            useMyLocationLL.setVisibility(View.VISIBLE);
//        } else {
//            useMyLocationLL.setVisibility(View.GONE);
//        }
//
//        if (!TextUtils.isEmpty(text)) {
//            mProgressBar.setVisibility(View.VISIBLE);
//            mSuggestionsList.clear();
//            updateSuggestionsAdapter(TYPE_CLEAR);
//            locationService.getSuggestionsForString(text,
//                    Double.parseDouble(DBWrapper.get(CommonLib.SharedPrefsKeys.LATITUDE, "0")),
//                    Double.parseDouble(DBWrapper.get(CommonLib.SharedPrefsKeys.LONGITUDE, "0")),
//                    new AutoSuggestionApiListener() {
//                        @Override
//                        public void showLoader() {
//
//                        }
//
//                        @Override
//                        public void updateTheSearchResults(
//                                @NotNull ArrayList<GooglePlacesLocationObject> locationObjects) {
//                            if (editText.getText() != null && editText.getText().length() > 2) {
//                                updateAutoSuggestionResults(locationObjects);
//                            }
//                        }
//
//                        @Override
//                        public void showError(int message) {
//                            showAToast(getString(message), Gravity.CENTER, 0, 0);
//                        }
//
//                        @Override
//                        public void processResponse(@NotNull String response, @NotNull String query) {
//                            if (editText.getText() != null && editText.getText().length() > 2) {
//                                reloadSuggestions = false;
//                                ActivityPickLocality.this.processResponse(response, text);
//                            }
//                        }
//
//                        @Override
//                        public void hideLoader() {
//                            mProgressBar.setVisibility(View.INVISIBLE);
//                        }
//                    });
//        }
//    }
//
//    protected void fetchNewApiKeyAndStartSearching(final String text) {
//        apiManager.fetchNewApiKey(new CustomListener<PlacesApiKeyResult>() {
//            @Override
//            public void onResponse(PlacesApiKeyResult response, Map<String, String> headers, String apiUrl) {
//                if (response.isSuccess()) {
//                    apiKey = response.getKey();
//                    fetchedNewApiKey = true;
//                    CommonLib.changePlacesApiKey(apiKey);
//                    startSearching(text);
//                }
//            }
//        }, new RetroErrorListener() {
//            @Override
//            public void onErrorResponse(Throwable t) {
//                Log.e(LOG_TAG, "onErrorResponse() called with " + "error = [" + t + "]", CommonLib.Priority.VERY_HIGH);
//            }
//
//            @Override
//            public void onErrorResponse(Object response, int statusCode, Map headers, String apiUrl) {
//                Log.e(LOG_TAG, "onErrorResponse() called with " + "status code = [" + statusCode + "]", CommonLib.Priority.VERY_HIGH);
//            }
//        });
//    }
//
//    protected void noMatchFound() {
//        if (editText.getText() != null) {
//            searchQuery = editText.getText().toString();
//        }
//        useMyLocationLL.setVisibility(View.VISIBLE);
//        noResultLL.setVisibility(View.VISIBLE);
//        nonDeliverable.setVisibility(View.GONE);
//        mRecyclerView.setVisibility(View.GONE);
//    }
//
//    protected void errorTypeSearchForLocality() {
//        mRecyclerView.setVisibility(View.GONE);
//        nonDeliverableTitle.setVisibility(View.VISIBLE);
//        nonDeliverableTitle.setText(getString(R.string.search_for_locality));
//        nonDeliverableTxt.setVisibility(View.VISIBLE);
//        nonDeliverableIcon.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.emp_location_not_found));
//        nonDeliverableTxt.setText(getString(R.string.select_localities_in, citiesForDisplay));
//        nonDeliverableOption.setVisibility(View.VISIBLE);
//        nonDeliverableUseLoc.setVisibility(View.VISIBLE);
//        nonDeliverable.setVisibility(View.VISIBLE);
//    }
//
//    public void retrieveLocalityList() {
//        mSuggestionsList.clear();
//
//        if(CommonLib.isUserLoggedIn()) {
//            grofersDatabaseManager.retrieveLocalityListAsync(locationList -> mSuggestionsList.addAll(locationList));
//
//            updateSuggestionsAdapter(TYPE_CACHED_SEARCH);
//        }
//    }
//
//    @Override
//    protected void onResume() {
//        super.onResume();
//        if (PermissionUtils.hasPermission(PermissionUtils.REQUEST_LOCATION, ActivityPickLocality.this)) {
//            if (locationManager == null) {
//                locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
//            }
//        }
//
//        trackScreenVisit();
//
//        addObserver();
//
//        String searchQuery = "";
//        if (editText.getText() != null) {
//            searchQuery = editText.getText().toString();
//        }
//
//        if (refreshRequired && !TextUtils.isEmpty(searchQuery)) {
//            reloadLocationCall(searchQuery);
//        } else if (refreshRequired && isFromOnBoarding() && placesLocationObject != null) {
//            handleSuggestionClick(placesLocationObject);
//        }
//
//        if (reloadSuggestions && !TextUtils.isEmpty(searchQuery)) {
//            reloadLocationCall(searchQuery);
//            reloadSuggestions = true;
//        }
//    }
//
//    private void reloadLocationCall(String searchQuery) {
//        onEditTxtChanged(searchQuery);
//        editText.setText(searchQuery);
//        editText.setSelection(searchQuery.length());
//        editText.setCursorVisible(true);
//    }
//
//    @Override
//    protected void onPostResume() {
//        super.onPostResume();
//        if (permissionGrantedAndGetLocation == PermissionStatus.GRANTED) {
//            requestLocation();
//            permissionGrantedAndGetLocation = PermissionStatus.RESET;
//        } else if (permissionGrantedAndGetLocation == PermissionStatus.DENIED) {
//            if (showLaunchPermSetting) {
//                showLaunchPermSettingDialog();
//            } else {
//                if (editText.isCursorVisible()) {
//                    hideKeyboard(editText);
//                }
//                showAToast(getString(R.string.location_denied_toast));
//                showLaunchPermSetting = true;
//            }
//            permissionGrantedAndGetLocation = PermissionStatus.RESET;
//        }
//    }
//
//    @Receiver(actions = LocationManager.PROVIDERS_CHANGED_ACTION, registerAt = Receiver.RegisterAt.OnResumeOnPause)
//    void onReceive() {
//        if (CommonLib.isGPSEnabled(locationManager)) {
//            useMyLocationLL.setVisibility(View.VISIBLE);
//        }
//    }
//
//    private void setAddressAndStartActivity(Address address) {
//        Intent intent = new Intent();
//        intent.putExtra(CommonLib.BundleConstants.LOCATION_SOURCE, Address.SOURCE_KEYBOARD);
//        intent.putExtra(CommonLib.BundleConstants.ADDRESS, address);
//
//        sendEvents(address);
//
//        refreshRequired = false;
//
//        if (!isBrowsingLocations) {
//            AddressUtils.updateDBWhenAddressChanged(address.getId());
//        }
//
//        if (isBrowsingLocations || isFromOnBoarding() || selectedAddressType == SelectedAddressType.SAVED_LOC) {
//            saveAndFinish(intent);
//        } else {
//            address.setLocationSource(Address.SOURCE_KEYBOARD);
//            AddressUtils.openActivityAddNewAddressIntent(this, CommonLib.DialogConstants.ID_PICK_LOCALITY, address, null, AddressSelectionType.PICK_ADDRESS);
//        }
//    }
//
//
//    private void setAddressAndStartActivity(String lat, String lon) {
//        Address address = new Address();
//        address.apiLocationInfoResponse.setCoordinate(new CoordinatesModel(Double.parseDouble(lat), Double.parseDouble(lon)));
//        address.setLat(Double.parseDouble(lat));
//        address.setLon(Double.parseDouble(lon));
//        address.setLocationSource(Address.SOURCE_GPS);
//
//        if (!isBrowsingLocations) {
//            AddressUtils.updateDBWhenAddressChanged(address.getId());
//        }
//
//        if (!isBrowsingLocations && !isFromOnBoarding()) {
//            sendEvents(address);
//            refreshRequired = false;
//            AddressUtils.openActivityAddNewAddressIntent(this, CommonLib.DialogConstants.ID_PICK_LOCALITY, address, null, AddressSelectionType.PICK_ADDRESS);
//        } else {
//            Intent intent = new Intent();
//            intent.putExtra(CommonLib.BundleConstants.LATITUDE, lat);
//            intent.putExtra(CommonLib.BundleConstants.LONGITUDE, lon);
//            intent.putExtra(CommonLib.BundleConstants.LOCATION_SOURCE, Address.SOURCE_GPS);
//            saveAndFinish(intent);
//        }
//    }
//
//    private void sendEvents(Address address) {
//        switch (selectedAddressType) {
//            case SEARCHED_LOC: {
//                AddressUtils.sendEventsForClick(EventConstants.Value.SEARCH_RESULT, address.getId(),
//                        searchQuery, this.searchIndex, address.getLocationType(), address.getPlaceId());
//            }
//            break;
//            case SAVED_LOC: {
//                AddressUtils.sendEventsForClick(EventConstants.Value.SAVED_ADDRESS, address.getId());
//            }
//            break;
//            case RECENT_LOC: {
//                AddressUtils.sendEventsForClick(EventConstants.Value.RECENT_SEARCH, address.getId());
//            }
//            break;
//            case CURRENT_LOC: {
//                AddressUtils.sendEventsForClick(EventConstants.Value.DETECT_MY_LOCATION, address.getId());
//            }
//            break;
//        }
//    }
//
//    private void saveAndFinish(Intent intent) {
//        setResult(RESULT_OK, intent);
//        finish();
//        overridePendingTransition(R.anim.slide_in_from_left, R.anim.slide_out_to_right);
//    }
//
//    private void onUseMyLocationSelected(Location location) {
//        setAddressAndStartActivity(Double.toString(location.getLatitude()), Double.toString(location.getLongitude()));
//    }
//
//    @Override
//    protected void onPause() {
//        super.onPause();
//        hideKeyboard(editText);
//    }
//
//    @Override
//    public void onDialogNegativeClick(@NonNull DialogFragment dialog, Bundle bundle, int id) {
//        if (id == CommonLib.DialogIds.ID_DIALOG_POST_NEVER_ASK_AGAIN) {
//            dialog.dismiss();
//        }
//    }
//
//    @Override
//    public void onDialogPositiveClick(@NonNull DialogFragment dialog, Bundle bundle, int id) {
//        dialog.dismiss();
//        if (id == CommonLib.DialogIds.ID_DIALOG_POST_NEVER_ASK_AGAIN) {
//            launchSystemSettings(getString(R.string.location_permission_toast), ActivityPickLocality.this);
//        }
//    }
//
//    @Override
//    public void onDialogNeutralClick(@NonNull DialogFragment dialog, Bundle bundle, int id) {
//
//    }
//
//    @Override
//    public void onDialogDismiss(@NonNull DialogFragment dialog, @Nullable Bundle bundle, int id) {
//
//    }
//
//    @Override
//    public void gotLocation(final Location location) {
//        if (location != null) {
//            onUseMyLocationSelected(location);
//        } else {
//            showAToast(getString(R.string.wait_pick_locality));
//        }
//    }
//
//    @Override
//    public void showLoader() {}
//
//    @Override
//    public void hideLoader() {}
//
//    @Override
//    public void failed() {
//        loadFragment(null, CommonLib.ID_SERVER_ERROR, CommonLib.TAG_SERVER_ERROR);
//    }
//
//    public void requestLocation() {
//        ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(editText.getWindowToken(), 0);
//
//        deviceLocation.fetchDeviceLocation(ActivityPickLocality.this, ActivityPickLocality.this, DeviceLocation.LocationUpdateType.ONE_SHOT);
//    }
//
//    void onSuggestionClick(int position) {
//        hideKeyboard(editText);
//
//        if (recyclerItems.get(position).getObjectArray() == null) {
//            return;
//        }
//
//        switch ((int) recyclerItems.get(position).getObjectArray()[1]) {
//            case RecyclerItem.LocalityViewType.TYPE_ADDRESS:
//                selectedAddressType = SelectedAddressType.SAVED_LOC;
//                handleAddressClick(recyclerItems.get(position));
//                break;
//            case RecyclerItem.LocalityViewType.TYPE_PREV_SEARCH:
//                selectedAddressType = SelectedAddressType.RECENT_LOC;
//                RecyclerItem item = recyclerItems.get(position);
//                handleSuggestionClick(item);
//                break;
//            case RecyclerItem.LocalityViewType.TYPE_SUGGESTION:
//                selectedAddressType = SelectedAddressType.SEARCHED_LOC;
//                if (editText.getText() != null) {
//                    searchQuery = editText.getText().toString();
//                }
//                searchIndex = String.valueOf(position);
//                handleSuggestionClick(recyclerItems.get(position));
//                break;
//            default:
//                break;
//        }
//    }
//
//    protected void handleAddressClick(RecyclerItem recyclerItem) {
//        final Address address = (Address) recyclerItem.getObjectArray()[0];
//
//        if (isBrowsingLocations || addresses.contains(address)) {
//            setAddressAndStartActivity(address);
//        }
//    }
//
//    protected void handleSuggestionClick(final GooglePlacesLocationObject googlePlacesLocationObject) {
//        if (!googlePlacesLocationObject.isCached()) {
//            locationPresenter.makePlaceDetailsCall(googlePlacesLocationObject, new LocationDetailApiListener() {
//                @Override
//                public void processResponse(@NotNull Address addressObject, @NotNull GooglePlacesLocationObject locationObject) {
//                    locationService.resetAutoCompleteSessionToken();
//                    suggestionClicked = true;
//                    if (!isFromOnBoarding()) {
//                        setAddressAndStartActivity(addressObject);
//                    } else {
//                        workWithPlaceDetailResponse(addressObject, googlePlacesLocationObject);
//                    }
//                }
//
//                @Override
//                public void showError(int messageId) {
//                    showAToast(getString(messageId));
//                    mRecyclerView.setVisibility(View.GONE);
//                    refreshRequired = false;
//                }
//
//                @Override
//                public void noResultFound() {
//                    CustomDialogBox dialogBox = new CustomDialogBox();
//                    Bundle bundle = new Bundle();
//                    bundle.putString(CustomDialogBox.TITLE, "Location not found");
//                    bundle.putString(CustomDialogBox.MESSAGE, "Please try searching for a nearby landmark.");
//                    bundle.putString(CustomDialogBox.BUTTON_POSITIVE, "Ok");
//                    bundle.putInt(CustomDialogBox.ID, CommonLib.ID_PLACE_ID_FAILED);
//
//                    dialogBox.setArguments(bundle);
//                    dialogBox.show(getSupportFragmentManager(), CommonLib.DialogConstants.PLACE_ID_FAILED);
//                }
//            });
//        } else {
//            Address address = AddressUtils.updateAddressWithGoogleInfo(googlePlacesLocationObject.getAddress(), googlePlacesLocationObject);
//            setAddressAndStartActivity(address);
//        }
//    }
//
//    protected void workWithPlaceDetailResponse(Address addressObject, final GooglePlacesLocationObject locationObject) {
//        if (isBrowsingLocations) {
//            setAddressAndStartActivity(addressObject);
//            return;
//        }
//        processLocationChange(addressObject, locationObject, addressObject.apiLocationInfoResponse.isServiceable());
//    }
//
//    private void processLocationChange(Address addressObject, GooglePlacesLocationObject locationObject, boolean isAddressServiceable) {
//        boolean isValidAddressObject = AddressUtils.isValidLocality(addressObject);
//        if (isAddressServiceable && isValidAddressObject) {
//            String localityName;
//            long timeStamp = System.currentTimeMillis();
//            localityName = !TextUtils.isEmpty(AddressUtils.getCurrentAddString(addressObject)) ?
//                    AddressUtils.getCurrentAddString(addressObject) : locationObject.getName();
//            AddressUtils.insertOrUpdateLastSearchResults(grofersDatabaseManager, localityName, addressObject.getCity(),
//                     addressObject.getLocality(), String.valueOf(addressObject.getLat()),
//                     String.valueOf(addressObject.getLon()), timeStamp);
//
//            setAddressAndStartActivity(addressObject);
//
//            mSuggestionsList.clear();
//            updateSuggestionsAdapter(TYPE_CLEAR);
//        } else if (isAddressServiceable) {
//            errorTypeSearchForLocality();
//        } else {
//            // Error Message NoResultTypeDontDeliverInLocality
//            errorTypeDoNotDeliverInLocality(AddressUtils.getCurrentAddString(addressObject));
//        }
//    }
//
//    protected void errorTypeDoNotDeliverInLocality(String locality) {
//        String address = !TextUtils.isEmpty(locality) ? locality : getString(R.string.default_locality);
//
//        isNonServiceableScreen = true;
//        nonDeliverableIcon.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.emp_non_serviceable));
//        mRecyclerView.setVisibility(View.GONE);
//        nonDeliverable.setVisibility(View.VISIBLE);
//        nonDeliverableTitle.setVisibility(View.VISIBLE);
//        nonDeliverableTxt.setVisibility(View.GONE);
//        nonDeliverableTitle.setText(getString(R.string.not_in_locality, address));
//        nonDeliverableOption.setVisibility(View.GONE);
//        nonDeliverableUseLoc.setVisibility(View.GONE);
//        BrowsingFlowAnalytics.nonServiceableScreenShown(address);
//    }
//
//    protected void handleSuggestionClick(RecyclerItem recyclerItem) {
//        this.placesLocationObject = (GooglePlacesLocationObject) recyclerItem.getObjectArray()[0];
//        handleSuggestionClick(placesLocationObject);
//    }
//
//    @Override
//    public void onBackPressed() {
//        super.onBackPressed();
//    }
//
//    protected void updateSuggestionsAdapter(int type) {
//        mRecyclerView.setVisibility(View.VISIBLE);
//        useMyLocationLL.setVisibility(View.GONE);
//        nonDeliverable.setVisibility(View.GONE);
//        noResultLL.setVisibility(View.GONE);
//        if (recyclerItems == null) {
//            mRecyclerView.setAdapter(mAdapter);
//            recyclerItems = new ArrayList<>();
//        }
//        recyclerItems.clear();
//        switch (type) {
//            case TYPE_CLEAR:
//                mRecyclerView.setVisibility(View.GONE);
//                mSuggestionsList.clear();
//                break;
//            case TYPE_CACHED_SEARCH:
//                checkLoginAndFetchAddresses();
//                break;
//            case TYPE_SUGGESTION:
//                populateSuggestionList(RecyclerItem.LocalityViewType.TYPE_SUGGESTION);
//                break;
//            default:
//                break;
//        }
//        mAdapter.updateAdapter(recyclerItems);
//    }
//
//    protected void populateSuggestionList(int type) {
//        int currentIndex = 0;
//        RecyclerItem recyclerItem;
//        for (GooglePlacesLocationObject locationObject : mSuggestionsList) {
//            if (mSuggestionsList.size() == 1) {
//                recyclerItem = new RecyclerItem(RecyclerItem.LocalityViewType.TYPE_NON_HEADER, locationObject, type, RecyclerItem.LocalityViewType.TYPE_ONLY_ITEM);
//            } else if (currentIndex == 0) {
//                recyclerItem = new RecyclerItem(RecyclerItem.LocalityViewType.TYPE_NON_HEADER, locationObject, type, RecyclerItem.LocalityViewType.TYPE_FIRST_ITEM);
//            } else if (currentIndex == mSuggestionsList.size() - 1) {
//                recyclerItem = new RecyclerItem(RecyclerItem.LocalityViewType.TYPE_NON_HEADER, locationObject, type, RecyclerItem.LocalityViewType.TYPE_LAST_ITEM);
//            } else {
//                recyclerItem = new RecyclerItem(RecyclerItem.LocalityViewType.TYPE_NON_HEADER, locationObject, type, RecyclerItem.LocalityViewType.TYPE_MID_ITEM);
//            }
//            currentIndex++;
//            recyclerItems.add(recyclerItem);
//        }
//    }
//
//    protected void populateAddresses(ArrayList<Address> addresses) {
//        this.addresses = addresses;
//        if (addresses != null && addresses.size() > 0) {
//            RecyclerItem recyclerItem = new RecyclerItem(RecyclerItem.LocalityViewType.TYPE_HEADER, remoteConfigUtils.getSavedAddressesText());
//            recyclerItems.add(recyclerItem);
//            int currentIndex = 0;
//            for (Address address : addresses) {
//                updateAddressWithLocationInfo(address);
//                if (addresses.size() == 1) {
//                    recyclerItem = new RecyclerItem(RecyclerItem.LocalityViewType.TYPE_NON_HEADER, address, RecyclerItem.LocalityViewType.TYPE_ADDRESS, RecyclerItem.LocalityViewType.TYPE_ONLY_ITEM);
//                } else if (currentIndex == 0) {
//                    recyclerItem = new RecyclerItem(RecyclerItem.LocalityViewType.TYPE_NON_HEADER, address, RecyclerItem.LocalityViewType.TYPE_ADDRESS, RecyclerItem.LocalityViewType.TYPE_FIRST_ITEM);
//                } else if (currentIndex == addresses.size() - 1) {
//                    recyclerItem = new RecyclerItem(RecyclerItem.LocalityViewType.TYPE_NON_HEADER, address, RecyclerItem.LocalityViewType.TYPE_ADDRESS, RecyclerItem.LocalityViewType.TYPE_LAST_ITEM);
//                } else {
//                    recyclerItem = new RecyclerItem(RecyclerItem.LocalityViewType.TYPE_NON_HEADER, address, RecyclerItem.LocalityViewType.TYPE_ADDRESS, RecyclerItem.LocalityViewType.TYPE_MID_ITEM);
//                }
//                currentIndex++;
//                recyclerItems.add(recyclerItem);
//            }
//            mAdapter.notifyDataSetChanged();
//        }
//    }
//
//    private void updateAddressWithLocationInfo(Address address) {
//        address.getApiLocationInfoResponse().getDisplayAddress().setAddressLine(!TextUtils.isEmpty(address.getAddressLineFirst())
//                ? address.getAddressLineFirst() + ", " + address.getAddressLineSecond()
//                : address.getAddressLineSecond());
//    }
//
//    protected void afterAddressCall() {
//        mProgressBar.setVisibility(View.GONE);
//        if (!mSuggestionsList.isEmpty()) {
//            RecyclerItem recyclerItem = new RecyclerItem(RecyclerItem.LocalityViewType.TYPE_HEADER, remoteConfigUtils.getRecentSearchesText());
//            recyclerItems.add(recyclerItem);
//            populateSuggestionList(RecyclerItem.LocalityViewType.TYPE_PREV_SEARCH);
//            mAdapter.notifyDataSetChanged();
//        }
//    }
//
//    public void checkLoginAndFetchAddresses() {
//        if (!CommonLib.isUserLoggedIn() || isBrowsingLocations) {
//            afterAddressCall();
//            return;
//        }
//        if (addressesFetched) {
//            populateAddresses(addresses);
//            afterAddressCall();
//        } else {
//            fetchAddresses();
//        }
//    }
//
//    protected void fetchAddresses() {
//        mProgressBar.setVisibility(View.VISIBLE);
//        apiManager.getUserAddresses(null, new CustomListener<AddressList>() {
//            @Override
//            public void onResponse(AddressList addressList, Map<String, String> headers, String addressesUrl) {
//                addressesFetched = true;
//                populateAddresses(addressList.getAddresses());
//                afterAddressCall();
//            }
//        }, new RetroErrorListener() {
//            @Override
//            public void onErrorResponse(Throwable t) {
//                afterAddressCall();
//                if (t instanceof IOException) {
//                    loadFragment(null, CommonLib.ID_NO_INTERNET, CommonLib.TAG_NO_INTERNET);
//                } else {
//                    loadFragment(null, CommonLib.ID_SERVER_ERROR, CommonLib.TAG_SERVER_ERROR);
//                }
//            }
//
//            @Override
//            public void onErrorResponse(Object response, int statusCode, Map headers, String apiUrl) {
//                afterAddressCall();
//                if (statusCode == CommonLib.HttpStatus.AUTH_KEY_EXPIRED) {
//                    requestAuthKey();
//                } else {
//                    loadFragment(null, CommonLib.ID_SERVER_ERROR, CommonLib.TAG_SERVER_ERROR);
//                }
//            }
//        });
//    }
//
//    @Override
//    public void onRequestSucceed(String response, int id, @Nullable Bundle bundle) {
//        super.onRequestSucceed(response, id, bundle);
//        if (!isFromOnBoarding()) {
//            checkLoginAndFetchAddresses();
//        }
//    }
//
//    @Override
//    public void noResourceButtonClicked(Bundle bundle) {
//        useMyLocationLL.setVisibility(View.VISIBLE);
//        toolbarSearch.setVisibility(View.VISIBLE);
//        mRecyclerView.setVisibility(View.VISIBLE);
//        fragmentContainer.setVisibility(View.GONE);
//        retrieveLocalityList();
//    }
//
//    private void addObserver() {
//        editText.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
//
//            }
//
//            @Override
//            public void onTextChanged(CharSequence s, int start, int before, int count) {
//                searchForLocationSuggestions(s);
//            }
//
//            @Override
//            public void afterTextChanged(Editable s) {
//
//            }
//        });
//    }
//
//    private void searchForLocationSuggestions(CharSequence query) {
//        if (suggestionClicked) {
//            return;
//        }
//        beforeSearch();
//        if (query.length() > 2) {
//            beforeActualSearching();
//            startSearching(query.toString());
//        } else {
//            startSearchingForEmpty();
//        }
//    }
//
//    void processResponse(final String response, final String query) {
//        List<GooglePlacesLocationObject> mSuggestionsList = new ArrayList<>();
//        try {
//            JSONObject jsonObj = new JSONObject(response);
//            if (jsonObj.getString(Api.GoogleApi.PlacesAutoComplete.STATUS)
//                    .equals(Api.GoogleApi.PlacesAutoComplete.RESULT_OK)) {
//                if (!jsonObj.isNull(Api.GoogleApi.PlacesAutoComplete.PREDICTIONS)) {
//                    JSONArray results = jsonObj
//                            .getJSONArray(Api.GoogleApi.PlacesAutoComplete.PREDICTIONS);
//
//                    for (int i = 0; i < results.length(); i++) {
//                        try {
//                            JSONObject result = results.getJSONObject(i);
//                            if (!result.isNull(Api.GoogleApi.PlacesAutoComplete.DESCRIPTION)) {
//                                GooglePlacesLocationObject location = new GooglePlacesLocationObject();
//                                List<String> types = new ArrayList<>();
//                                JSONArray a = (JSONArray) result
//                                        .get(Api.GoogleApi.PlacesAutoComplete.TYPES);
//                                if (a != null) {
//                                    for (int i1 = 0; i1 < a.length(); i1++) {
//                                        types.add(i1, a.get(i1).toString());
//                                    }
//                                }
//                                if (AddressUtils.isSuggestionToBeDisplayed(types)) {
//                                    location.setTypes(types);
//                                    location.setName(result.getString(Api.GoogleApi.PlacesAutoComplete.DESCRIPTION));
//                                    location.setPlaceId(result.getString(Api.GoogleApi.PlacesAutoComplete.PLACE_ID));
//                                    Log.m(LOG_TAG, "Location fetched by google" + location, CommonLib.Priority.VERY_LOW);
//                                    mSuggestionsList.add(location);
//                                }
//                            }
//                        } catch (Exception ignored) {
//                        }
//                    }
//                }
//            } else if (jsonObj.getString(Api.GoogleApi.PlacesAutoComplete.STATUS)
//                    .equals(Api.GoogleApi.PlacesAutoComplete.OVER_QUERY_LIMIT)) {
//                if (!fetchedNewApiKey) {
//                    fetchNewApiKeyAndStartSearching(query);
//                }
//                Log.e(LOG_TAG, "Over query limit of google places autocomplete", CommonLib.Priority.VERY_HIGH);
//            } else if (jsonObj.getString(Api.GoogleApi.PlacesAutoComplete.STATUS)
//                    .equals(Api.GoogleApi.PlacesAutoComplete.REQUEST_DENIED)) {
//                if (!fetchedNewApiKey) {
//                    fetchNewApiKeyAndStartSearching(query);
//                }
//                Log.e(LOG_TAG, "Request denied by google places autocomplete", CommonLib.Priority.VERY_HIGH);
//            } else if (jsonObj.getString(Api.GoogleApi.PlacesAutoComplete.STATUS)
//                    .equals(Api.GoogleApi.PlacesAutoComplete.INVALID_REQUEST)) {
//                Log.e(LOG_TAG, "Invalid google places autocomplete api", CommonLib.Priority.MEDIUM);
//            } else if (jsonObj.getString(Api.GoogleApi.PlacesAutoComplete.STATUS)
//                    .equals(Api.GoogleApi.PlacesAutoComplete.ZERO_RESULTS)) {
//                Log.e(LOG_TAG, "No results found for " + query, CommonLib.Priority.LOW);
//            } else {
//                Log.e(LOG_TAG, "something went wrong with google places autocomplete", CommonLib.Priority.VERY_HIGH);
//            }
//        } catch (JSONException exception) {
//            Log.e(LOG_TAG, exception, CommonLib.Priority.VERY_HIGH);
//        }
//        mProgressBar.setVisibility(View.INVISIBLE);
//        updateAutoSuggestionResults(mSuggestionsList);
//    }
//
//    private void updateAutoSuggestionResults(List<GooglePlacesLocationObject> mSuggestionsList) {
//        this.mSuggestionsList = mSuggestionsList;
//        if (mSuggestionsList.isEmpty()) {
//            noMatchFound();
//        } else {
//            updateSuggestionsAdapter(TYPE_SUGGESTION);
//        }
//    }
//
//    private boolean isFromOnBoarding() {
//        return DBWrapper.getBoolean(CommonLib.SharedPrefsKeys.SHOW_ONBOARDING, true);
//    }
//
//    @Override
//    public void hideKeyboard(View view) {
//        super.hideKeyboard(view);
//        editText.setCursorVisible(false);
//    }
//
//    @Override
//    public void showKeyboard(View view) {
//        super.showKeyboard(view);
//        suggestionClicked = false;
//        editText.setCursorVisible(true);
//        if (editText.getText() != null && !TextUtils.isEmpty(editText.getText())) {
//            editText.setSelection(editText.getText().length());
//        }
//    }
//
//    @Override
//    public void onCartContentChange() {
//
//    }
//
//    @Override
//    public void permissionGranted(int requestCode) {
//        super.permissionGranted(requestCode);
//        if (requestCode == PermissionUtils.REQUEST_LOCATION) {
//            permissionGrantedAndGetLocation = PermissionStatus.GRANTED;
//        }
//    }
//
//    @Override
//    public void permissionDenied(int requestCode) {
//    }
//
//    @Override
//    public void permissionDeniedNeverAskAgain(int requestCode) {
//        if (requestCode == PermissionUtils.REQUEST_LOCATION) {
//            permissionGrantedAndGetLocation = PermissionStatus.DENIED;
//        }
//    }
//
//    private void showLaunchPermSettingDialog() {
//        CustomDialogBox dialogBox = new CustomDialogBox();
//        Bundle bundle = new Bundle();
//        bundle.putString(CustomDialogBox.TITLE, getString(R.string.location_permission_title));
//        bundle.putString(CustomDialogBox.MESSAGE, getString(R.string.location_perm_post_never_ask_msg));
//        bundle.putString(CustomDialogBox.BUTTON_POSITIVE, getString(R.string.go_to_settings));
//        bundle.putString(CustomDialogBox.BUTTON_NEGATIVE, getString(R.string.cancel));
//        bundle.putInt(CustomDialogBox.ID, CommonLib.DialogIds.ID_DIALOG_POST_NEVER_ASK_AGAIN);
//
//        dialogBox.setArguments(bundle);
//        dialogBox.setCancelable(false);
//        dialogBox.show(getSupportFragmentManager(), CommonLib.DialogConstants.LAUNCH_PERM_SETTINGS);
//    }
//
//    @AnalyticsVisitParamValue(attributeName = AnalyticsManager.EventParamKey.IS_GPS_ENABLED)
//    public boolean isGpsEnabled() {
//        return PermissionUtils.hasPermission(PermissionUtils.REQUEST_LOCATION, this);
//    }
//
//    @NotNull
//    @Override
//    public ScreenVisitTrackMode getScreenVisitMode() {
//        return ScreenVisitTrackMode.MANUAL;
//    }
//
//    @NotNull
//    @Override
//    public ScreenType getScreenType() {
//        return ScreenType.PickLocality;
//    }
//}