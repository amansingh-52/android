package com.grofers.customerapp.ui.overlay;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ProgressBar;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.databinding.BindingAdapter;

import com.grofers.customerapp.R;
import com.grofers.quickdelivery.quickDeliveryCrystalPage.util.ViewUtils;
import com.zomato.commons.helpers.ResourceUtils;
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener;
import com.zomato.ui.atomiclib.utils.ViewUtilsKt;
import com.zomato.ui.atomiclib.utils.rv.ItemViewModelInterface;
import com.zomato.ui.lib.molecules.ShimmerChildView;
import com.zomato.ui.lib.molecules.ShimmerView;

import java.util.List;

/**
 * Created by yash on 11/8/17.
 */

/**
 * Use this View in activity layout xml and setType FULL_SCREEN to have full page overlay view
 * also can be used as recycler view item : set type RECYCLER_VIEW_ITEM and provide the data on bind to show either progressBar or no content view as item of recycler view
 */
public class NitroOverlay<T extends NitroOverlayData> extends FrameLayout implements ItemViewModelInterface<T> {

    public static int DEFAULT_SMALL_HEIGHT = 2 * ResourceUtils.getDimensionPixelOffset(R.dimen.nitro_dummy_bottom_space);
    private NoContentView noContentView;
    private ShimmerView shimmerView;
    private ProgressBar progressBar;
    private ViewStub viewStubNCV;
    private ViewStub viewStubShimmer;
    private OnButtonClickListener refreshViewClickListener;
    private T data;
    private OverlayClickInterface overlayClickInterface;
    private int sizeType;
    @ColorInt
    private int backgroundColor;
    private int progressBarType = NitroOverlayType.ProgressBarType.MINI;
    private int DEFAULT_PADDING = ResourceUtils.getDimensionPixelOffset(R.dimen.size_48);
    private int screenHeight = ViewUtils.INSTANCE.getScreenHeight();

    private Rect viewRect = new Rect();

    @NonNull
    private NoContentViewData noContentViewData = new NoContentViewData(NoContentView.TYPE_SOMETHING_WRONG);

    private OnButtonClickListener defaultRefreshClickListener = new OnButtonClickListener() {
        @Override
        public void onClick(@Nullable View button) {
            if (overlayClickInterface == null) return;
            overlayClickInterface.onRetryClicked(data);
        }
    };

    public NitroOverlay(@NonNull Context context) {
        this(context, null);
    }

    public NitroOverlay(@NonNull Context context, @NitroOverlayType.OverlaySizeType int sizeType) {
        this(context);
        setSizeType(sizeType);
    }

    public NitroOverlay(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        getAttributesFromXml(context, attrs);
        initialize(context);
    }

    public NitroOverlay(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        getAttributesFromXml(context, attrs);
        initialize(context);
    }

    public NitroOverlay(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        getAttributesFromXml(context, attrs);
        initialize(context);
    }

    @BindingAdapter("snippetData")
    public static void setItem(NitroOverlay nitroOverlay, NitroOverlayData nitroOverlayData) {
        nitroOverlay.setItem(nitroOverlayData);
    }

    public OnButtonClickListener getRefreshViewClickListener() {
        return refreshViewClickListener;
    }

    @Deprecated
    public void setCustomRefreshViewClickListener(OnButtonClickListener refreshViewClickListener) {
        if (refreshViewClickListener == null)
            refreshViewClickListener = defaultRefreshClickListener;
        this.refreshViewClickListener = refreshViewClickListener;
        setNcvRefreshListener();
    }

    @NitroOverlayType.OverlaySizeType
    public int getSizeType() {
        return sizeType;
    }

    public void setSizeType(@NitroOverlayType.OverlaySizeType int sizeType) {
        this.sizeType = sizeType;
        setupViewSize();
    }

    @NitroOverlayType.ProgressBarType
    public int getProgressBarType() {
        return progressBarType;
    }

    public void setProgressBarType(@NitroOverlayType.ProgressBarType int progressBarType) {
        this.progressBarType = progressBarType;
        setupViewSize();
    }

    public void setOverlayType(@NitroOverlayType.OverlayType int overlayType) {
        if (data != null) {
            data.setOverlayType(overlayType);
            notifyDataChanged();
        }
    }

    public int getOverlayType() {
        return data.getOverlayType();
    }

    @Deprecated
    public NoContentView getNoContentView() {
        return noContentView;
    }

    private void setNoContentViewData(@NonNull NoContentViewData noContentViewData) {
        this.noContentViewData = noContentViewData;
        setNCVType();
    }

    private void setNCVType() {
        if (noContentView != null) {
            if (sizeType == NitroOverlayType.OverlaySizeType.RECYCLER_VIEW_ITEM) {
              //  noContentView.showOnlyRefreshView();
            }
            noContentView.setItem(noContentViewData);
        }
    }

    private void getAttributesFromXml(Context context, AttributeSet attrs) {
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.BNitroOverlay);
        sizeType = a.getInt(R.styleable.BNitroOverlay_overlay_size_type, NitroOverlayType.OverlaySizeType.RECYCLER_VIEW_ITEM);
        backgroundColor = a.getInt(R.styleable.BNitroOverlay_nitro_overlay_background_color, ViewUtilsKt.getColorFromAttr(getContext(), android.R.attr.windowBackground));
        a.recycle();
    }

    private void setupViewSize() {
        if (ViewCompat.isLaidOut(this)) {
            continueViewResizing();
        } else {
            getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    if (getMeasuredWidth() > 0 && getMeasuredHeight() > 0) {
                        continueViewResizing();
                    }
                }
            });
        }
    }

    private void continueViewResizing() {
        getGlobalVisibleRect(viewRect);
        int viewHeight = screenHeight - viewRect.top;

        //Setup LayoutParams for the view wrt to sizeType
        ViewGroup.LayoutParams rootLayoutParams = getLayoutParams();
        if (rootLayoutParams != null) {
            switch (sizeType) {
                case NitroOverlayType.OverlaySizeType.FULL_SCREEN:
                    rootLayoutParams.height = viewHeight;
                    break;
                case NitroOverlayType.OverlaySizeType.FULL_SCREEN_NO_BOUNDS:
                    rootLayoutParams.height = screenHeight;
                    break;
                case NitroOverlayType.OverlaySizeType.RECYCLER_VIEW_ITEM:
                case NitroOverlayType.OverlaySizeType.RECYCLER_VIEW_ITEM_FILL:
                    rootLayoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    break;
                case NitroOverlayType.OverlaySizeType.MINI:
                    rootLayoutParams.height = DEFAULT_SMALL_HEIGHT;
                    break;
            }
        }
        setLayoutParams(rootLayoutParams);

        int size = ResourceUtils.getDimensionPixelOffset(R.dimen.b_progressview_size_mini);
        switch (progressBarType) {
            case NitroOverlayType.ProgressBarType.MINI:
                size = ResourceUtils.getDimensionPixelOffset(R.dimen.b_progressview_size_mini);
                break;

            case NitroOverlayType.ProgressBarType.DEFAULT:
                size = ResourceUtils.getDimensionPixelOffset(R.dimen.b_progressview_size_default);
                break;
        }

        //Setup Progress Bar LayoutParams
        FrameLayout.LayoutParams progressBarParams = (FrameLayout.LayoutParams) progressBar.getLayoutParams();
        progressBarParams.width = size;
        progressBarParams.height = size;
        progressBarParams.gravity = Gravity.CENTER;
        progressBarParams.topMargin = DEFAULT_PADDING;
        progressBarParams.bottomMargin = DEFAULT_PADDING;
        progressBar.setLayoutParams(progressBarParams);
    }

    private void setNcvRefreshListener() {
        if (refreshViewClickListener != null && noContentView != null) {
            noContentView.setOnRefreshClickListener(refreshViewClickListener);
        }
    }

    private void initialize(Context context) {
        LayoutInflater.from(context).inflate(R.layout.layout_overlay, this, true);
        setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                //do nothing
            }
        });
        progressBar = findViewById(R.id.progress_bar2);
        viewStubNCV = findViewById(R.id.view_stub_ncv_import);
        viewStubShimmer = findViewById(R.id.view_stub_shimmer_import);
        setBackgroundColor(backgroundColor);
        setupViewSize();
        setNcvRefreshListener();
    }

    @Override
    public void setItem(T data) {
        this.data = data;
        notifyDataChanged();
    }

    public void setItemWithAnimation(T data, Animator animatorEnter, Animator animatorExit) {
        this.data = data;
        notifyDataChangedAndAnimate(animatorEnter, animatorExit);
    }

    public T getData() {
        return data;
    }

    private void notifyDataChanged() {
        if (data == null || data.getOverlayType() == NitroOverlayType.OverlayType.NONE) {
            setVisibility(GONE);
            return;
        }
        setVisibility(VISIBLE);
        setBackgroundColor(data.getBackgroundColor());
        if (data.isShowNcv()) {
            inflateOrNotifyNCV();
        } else if (data.isShowShimmerView()) {
            inflateOrNotifyShimmer();
        } else {
            notifyViews();
        }
    }

    private void notifyDataChangedAndAnimate(Animator animatorEnter, Animator animatorExit) {
        if (data == null || data.getOverlayType() == NitroOverlayType.OverlayType.NONE) {
            animatorExit.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    setVisibility(GONE);
                    animatorExit.removeListener(this);
                }

                @Override
                public void onAnimationCancel(Animator animation) {
                    super.onAnimationCancel(animation);
                    animatorExit.removeListener(this);
                }
            });
            animatorExit.start();
            return;
        }
        setVisibility(VISIBLE);
        animatorEnter.start();
        setBackgroundColor(data.getBackgroundColor());
        if (data.isShowNcv()) {
            inflateOrNotifyNCV();
        } else if (data.isShowShimmerView()) {
            inflateOrNotifyShimmer();
        } else {
            notifyViews();
        }
    }

    private void inflateOrNotifyShimmer() {
        if (shimmerView == null) {
            //It has not been inflated yet
            viewStubShimmer.setOnInflateListener(new ViewStub.OnInflateListener() {
                @Override
                public void onInflate(ViewStub stub, View inflated) {
                    shimmerView = (ShimmerView) inflated;
                    notifyViews();
                }
            });
            viewStubShimmer.inflate();
        } else {
            //It has been inflated
            notifyViews();
        }
    }

    private void inflateOrNotifyNCV() {
        if (noContentView == null) {
            //It has not been inflated yet
            viewStubNCV.setOnInflateListener(new ViewStub.OnInflateListener() {
                @Override
                public void onInflate(ViewStub stub, View inflated) {
                    noContentView = (NoContentView) inflated;
                    notifyViews();
                }
            });
            viewStubNCV.inflate();
        } else {
            //It has been inflated
            notifyViews();
        }
    }

    private void notifyViews() {
        sizeType = data.getSizeType();
        progressBarType = data.getProgressBarType();
        setupViews();
        setupViewSize();
    }

    private void setupViews() {
        notifyProgressLayout();
        notifyShimmerLayout();
        notifyNCVLayout();
    }

    private void notifyProgressLayout() {
        boolean showProgressBar = data.isShowProgressView();
        if (progressBar != null) {
            progressBar.setVisibility(showProgressBar ? View.VISIBLE : View.GONE);
        }
    }

    private void notifyShimmerLayout() {
        boolean showShimmerView = data.isShowShimmerView();
        if (shimmerView != null) {
            shimmerView.setVisibility(showShimmerView ? View.VISIBLE : View.GONE);
            if (showShimmerView) {
                if (data.isShimmerDark()) {
                    shimmerView.setShimmerColor(getContext().getResources().getColor(R.color.default_shimmer_color_force_dark));
                } else if (data.getShimmerColor() != NitroOverlayData.Companion.getUNSET_VALUE()) {
                    shimmerView.setShimmerColor(data.getShimmerColor());
                }
                shimmerView.setBackgroundColor(data.getBackgroundColor());
                shimmerView.setShimmerLayout(data.getShimmerLayoutID());
                int shimmerChildTextViewArray = data.getShimmerPhrasesResourceId();
                if (shimmerChildTextViewArray != NitroOverlayData.Companion.getUNSET_VALUE()) {
                    shimmerView.setShimmerChildTextViewArray(shimmerChildTextViewArray, R.id.title);
                } else {
                    List<String> shimmerChildPhrasesArray = data.getShimmerPhrasesArray();
                    if (shimmerChildPhrasesArray != null) {
                        shimmerView.setShimmerChildTextViewArray(shimmerChildPhrasesArray, R.id.title);
                    }
                }
                if (data.getShimmerChildViewColor() != NitroOverlayData.Companion.getUNSET_VALUE()) {
                    setShimmerChildViewBgColor(shimmerView, data.getShimmerChildViewColor());
                }
                shimmerView.startShimmerAnimation();
            } else {
                shimmerView.stopShimmerAnimation();
            }
        }
    }

    private void setShimmerChildViewBgColor(ViewGroup viewGroup, int bgColor) {
        if (viewGroup != null) {
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                View view = viewGroup.getChildAt(i);
                if (view != null) {
                    if (view instanceof ShimmerChildView) {
                        view.setBackgroundColor(bgColor);
                    } else if (view instanceof ViewGroup) {
                        setShimmerChildViewBgColor((ViewGroup) view, bgColor);
                    }
                }
            }
        }
    }

    /*
     *  - FULL_SCREEN : The ideology behind full screen is to take its height as
     *  screen_height - [top content]. The problem with this approach is in calculation of mid
     *  point bottom content is not considered.
     *
     *  - FULL_SCREEN_NO_BOUNDS - This takes the full screen as its height and does not subtract
     *  anything from the screen height.
     */

    private void notifyNCVLayout() {
        boolean showNCV = data.isShowNcv();
        if (noContentView != null) {
            noContentView.setVisibility(showNCV ? View.VISIBLE : View.GONE);
            if (showNCV) {
                noContentView.setBackgroundColor(data.getBackgroundColor());
                setNoContentViewData(data.getNoContentViewData());
                setCustomRefreshViewClickListener(data.getNcvRefreshClickListener());
            }
        }
    }

    public void setOverlayClickInterface(OverlayClickInterface overlayClickInterface) {
        this.overlayClickInterface = overlayClickInterface;
    }

    public interface OverlayClickInterface<P extends NitroOverlayData> {
        void onRetryClicked(P p);
    }
}
