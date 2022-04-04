package com.grofers.customerapp.utils;

//import android.animation.ObjectAnimator;
//import android.animation.PropertyValuesHolder;
//import android.animation.ValueAnimator;
//import android.app.Activity;
//import android.content.Context;
//import android.content.res.ColorStateList;
//import android.content.res.Resources;
//import android.graphics.Bitmap;
//import android.graphics.Canvas;
//import android.graphics.Color;
//import android.graphics.ColorMatrix;
//import android.graphics.ColorMatrixColorFilter;
//import android.graphics.Paint;
//import android.graphics.Rect;
//import android.graphics.drawable.ColorDrawable;
//import android.graphics.drawable.Drawable;
//import android.graphics.drawable.GradientDrawable;
//import android.text.Spanned;
//import android.text.TextUtils;
//import android.util.DisplayMetrics;
//import android.util.TypedValue;
//import android.view.Display;
//import android.view.View;
//import android.view.ViewGroup;
//import android.view.Window;
//import android.view.animation.DecelerateInterpolator;
//import android.view.animation.Interpolator;
//import android.view.animation.LinearInterpolator;
//import android.view.inputmethod.InputMethodManager;
//import android.widget.EditText;
//import android.widget.ImageView;
//import android.widget.TextView;
//
//import androidx.annotation.ColorInt;
//import androidx.annotation.ColorRes;
//import androidx.annotation.DimenRes;
//import androidx.annotation.Dimension;
//import androidx.annotation.DrawableRes;
//import androidx.annotation.NonNull;
//import androidx.annotation.StringRes;
//import androidx.collection.LruCache;
//import androidx.core.content.ContextCompat;
//import androidx.core.content.res.ResourcesCompat;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.grofers.customerapp.R;
//import com.grofers.customerapp.animation.GrAnimationUtils;
//import com.grofers.customerapp.application.GrofersApplication;
//import com.grofers.customerapp.common.CommonLib;
//import com.grofers.customerapp.log.Log;
//import com.grofers.customerapp.models.product.Product;
//import com.grofers.customerapp.models.widgets.Gradient;
//
//import java.util.List;

//public class UIUtils {
//
//    public static final String LOG_TAG = UIUtils.class.getSimpleName();
//
//    private static final Bitmap.Config BITMAP_CONFIG_DEFAULT = Bitmap.Config.ARGB_8888;
//
//    private static final int SCREENSHOT_MAX_MEMORY_SHARE_DIVISOR = 8;
//
//    public static void showKeyboard(final Context context, final View view) {
//        view.post(new Runnable() {
//            @Override
//            public void run() {
//                view.requestFocus();
//                InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
//                if (imm != null)
//                    imm.showSoftInput(view, InputMethodManager.RESULT_UNCHANGED_SHOWN);
//            }
//        });
//    }
//
//    public static void hideKeyboard(final Activity activity) {
//        try {
//            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
//            if (imm != null && activity != null && activity.getCurrentFocus() != null) {
//                imm.hideSoftInputFromWindow(activity.getCurrentFocus().getWindowToken(), 0);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    public static void hideKeyboard(final EditText editText) {
//        editText.post(new Runnable() {
//            @Override
//            public void run() {
//                editText.clearFocus();
//            }
//        });
//    }
//
//    public static Drawable getDrawable(Context context, @DrawableRes int drawableResId) {
//        return ResourcesCompat.getDrawable(context.getResources(), drawableResId, null);
//    }
//
//    public static void toggleVisibilityIfDataIsValid(Object dataObject, @NonNull View viewToToggle) {
//        toggleVisibilityIfDataIsValid(dataObject, viewToToggle, View.GONE);
//    }
//
//    public static void toggleVisibilityIfDataIsValid(Object dataObject, @NonNull View viewToToggle, int offVisibilityMode) {
//        viewToToggle.setVisibility(isDataValidForUI(dataObject) ? View.VISIBLE : offVisibilityMode);
//    }
//
//    public static void toggleVisibilityIfDataIsValid(Object dataObject, @NonNull View viewToToggle, int onVisibilityMode, int offVisibilityMode) {
//        viewToToggle.setVisibility(isDataValidForUI(dataObject) ? onVisibilityMode : offVisibilityMode);
//    }
//
//    public static void toggleVisibilityAndSetText(Spanned spannedString, TextView textViewToToggle) {
//        if (TextUtils.isEmpty(spannedString)) {
//            textViewToToggle.setVisibility(View.GONE);
//        } else {
//            textViewToToggle.setVisibility(View.VISIBLE);
//            textViewToToggle.setText(spannedString);
//        }
//    }
//
//    public static void toggleVisibilityAndSetText(@StringRes int stringId, TextView textViewToToggle) {
//        if (textViewToToggle == null)
//            return;
//        if (stringId == 0) {
//            textViewToToggle.setVisibility(View.GONE);
//        } else {
//            textViewToToggle.setVisibility(View.VISIBLE);
//            textViewToToggle.setText(stringId);
//        }
//    }
//
//    public static void toggleVisibilityAndSetText(String string, TextView textViewToToggle) {
//        if (textViewToToggle == null)
//            return;
//        if (TextUtils.isEmpty(string)) {
//            textViewToToggle.setVisibility(View.GONE);
//        } else {
//            textViewToToggle.setVisibility(View.VISIBLE);
//            textViewToToggle.setText(HtmlTextStore.INSTANCE.getHtmlText(string));
//        }
//    }
//
//    public static void toggleVisibilityAndSetTextString(String string, TextView textViewToToggle) {
//        if (textViewToToggle == null)
//            return;
//        if (TextUtils.isEmpty(string)) {
//            textViewToToggle.setVisibility(View.GONE);
//        } else {
//            textViewToToggle.setVisibility(View.VISIBLE);
//            textViewToToggle.setText(string);
//        }
//    }
//
//    public static void toggleVisibilityAndSetNonHtmlText(String string, TextView textViewToToggle) {
//        if (textViewToToggle == null)
//            return;
//        if (TextUtils.isEmpty(string)) {
//            textViewToToggle.setVisibility(View.GONE);
//        } else {
//            textViewToToggle.setVisibility(View.VISIBLE);
//            textViewToToggle.setText(string);
//        }
//    }
//
//    public static void toggleVisibilityAndSetCharsequence(CharSequence charSequence, TextView textViewToToggle) {
//        if (TextUtils.isEmpty(charSequence)) {
//            textViewToToggle.setVisibility(View.GONE);
//        } else {
//            textViewToToggle.setVisibility(View.VISIBLE);
//            textViewToToggle.setText(charSequence);
//        }
//    }
//
//    public static void toggleVisibility(View view, boolean visible) {
//        if (view != null)
//            view.setVisibility(visible ? View.VISIBLE : View.GONE);
//    }
//
//    public static void showTextIf(boolean condition, @StringRes int stringId, TextView textView) {
//        if (textView == null)
//            return;
//        if (condition) {
//            textView.setVisibility(View.VISIBLE);
//            textView.setText(stringId);
//        } else {
//            textView.setVisibility(View.GONE);
//        }
//    }
//
//    public static void showTextIf(boolean condition, String text, TextView textView) {
//        if (textView == null)
//            return;
//        if (condition) {
//            textView.setVisibility(View.VISIBLE);
//            textView.setText(text);
//        } else {
//            textView.setVisibility(View.GONE);
//        }
//    }
//
//    public static void toggleSBCColorForOffer(TextView textView, boolean isSbc) {
//        if (isSbc) {
//            textView.setTextColor(UIUtils.getColor(textView.getContext(), R.color.blue_07AEC1));
//        } else {
//            textView.setTextColor(UIUtils.getColor(textView.getContext(), R.color.green_4cae1a));
//        }
//    }
//
//    public static void toggleSBCBackgroundForOffer(View view, boolean isSbc) {
//        if (isSbc) {
//            view.setBackgroundResource(R.drawable.rectangle_blue_curved);
//        } else {
//            view.setBackgroundResource(R.drawable.rectangle_green_curved);
//        }
//    }
//
//    private static boolean isDataValidForUI(Object dataObject) {
//        if (dataObject != null) {
//            if (dataObject instanceof String) {
//                return !TextUtils.isEmpty((CharSequence) dataObject);
//            }
//            if (dataObject instanceof List) {
//                return ListUtils.isValidList((List<?>) dataObject);
//            }
//        }
//        return false;
//    }
//
//    @ColorInt
//    public static int getColor(Context context, int color) {
//        return ContextCompat.getColor(context, color);
//    }
//
//    @ColorInt
//    public static int getColor(String colorString) {
//        try {
//            return Color.parseColor(colorString);
//        } catch (IllegalArgumentException e) {
//            return getColor(GrofersApplication.getContext(), R.color.G01);
//        }
//    }
//
//    @ColorInt
//    public static int getColor(String offerBodyBgColor, Context context, @ColorRes int fallbackColorInt) {
//        if (!TextUtils.isEmpty(offerBodyBgColor)) {
//            try {
//                return getColor(offerBodyBgColor);
//            } catch (IllegalArgumentException e) {
//                return getColor(context, fallbackColorInt);
//            }
//        } else {
//            return UIUtils.getColor(context, fallbackColorInt);
//        }
//    }
//
//    public static ColorStateList getColorStateList(Context context, int color) {
//        return ContextCompat.getColorStateList(context, color);
//    }
//
//    @Dimension
//    public static float getDimension(Context context, int dimension) {
//        return context.getResources().getDimension(dimension);
//    }
//
//    public static ObjectAnimator getAlphaAnimator(View view, float startAlpha, float endAlpha) {
//        return getAlphaAnimator(view, startAlpha, endAlpha, GrAnimationUtils.DURATION_300, 0, new DecelerateInterpolator(GrAnimationUtils.DEFAULT_INTERPOLATOR_SCALE));
//    }
//
//    public static ObjectAnimator getAlphaAnimator(View view, float startAlpha, float endAlpha, long duration, long initialDelay, Interpolator interpolator) {
//        final ObjectAnimator alphaAnimator = ObjectAnimator.ofFloat(view, View.ALPHA, startAlpha, endAlpha);
//        alphaAnimator.setDuration(duration);
//        alphaAnimator.setStartDelay(initialDelay);
//        alphaAnimator.setInterpolator(interpolator);
//
//        return alphaAnimator;
//    }
//
//    public static ObjectAnimator getLoopedAlphaAnimator(View view, float startAlpha, float endAlpha, long duration, long initialDelay, Interpolator interpolator) {
//        final ObjectAnimator alphaAnimator = ObjectAnimator.ofFloat(view, View.ALPHA, startAlpha, endAlpha, startAlpha);
//        alphaAnimator.setDuration(duration);
//        alphaAnimator.setStartDelay(initialDelay);
//        alphaAnimator.setInterpolator(interpolator);
//
//        return alphaAnimator;
//    }
//
//    public static ObjectAnimator getScaleXAnimator(View view, float initialScaleX, float finalScaleX, long duration, long initialDelay, Interpolator interpolator) {
//        ObjectAnimator scaleXAnimator = ObjectAnimator.ofFloat(view, View.SCALE_X, initialScaleX, finalScaleX);
//        scaleXAnimator.setDuration(duration);
//        scaleXAnimator.setStartDelay(initialDelay);
//        scaleXAnimator.setInterpolator(interpolator);
//
//        return scaleXAnimator;
//    }
//
//    public static ObjectAnimator getScaleXAnimator(View view, long duration, long initialDelay, Interpolator interpolator, float... scaleXValues) {
//        ObjectAnimator scaleYAnimator = ObjectAnimator.ofFloat(view, View.SCALE_X, scaleXValues);
//        scaleYAnimator.setDuration(duration);
//        scaleYAnimator.setStartDelay(initialDelay);
//        scaleYAnimator.setInterpolator(interpolator);
//
//        return scaleYAnimator;
//    }
//
//    public static ObjectAnimator getScaleYAnimator(View view, float initialScaleY, float finalScaleY, long duration, long initialDelay, Interpolator interpolator) {
//        ObjectAnimator scaleYAnimator = ObjectAnimator.ofFloat(view, View.SCALE_Y, initialScaleY, finalScaleY);
//        scaleYAnimator.setDuration(duration);
//        scaleYAnimator.setStartDelay(initialDelay);
//        scaleYAnimator.setInterpolator(interpolator);
//
//        return scaleYAnimator;
//    }
//
//    public static ObjectAnimator getScaleYAnimator(View view, long duration, long initialDelay, Interpolator interpolator, float... scaleYValues) {
//        ObjectAnimator scaleYAnimator = ObjectAnimator.ofFloat(view, View.SCALE_Y, scaleYValues);
//        scaleYAnimator.setDuration(duration);
//        scaleYAnimator.setStartDelay(initialDelay);
//        scaleYAnimator.setInterpolator(interpolator);
//
//        return scaleYAnimator;
//    }
//
//    public static ObjectAnimator getTranslateXAnimator(View view, float finalPositionX) {
//        return getTranslateXAnimator(view, finalPositionX, GrAnimationUtils.DURATION_300, 0, new DecelerateInterpolator(GrAnimationUtils.DEFAULT_INTERPOLATOR_SCALE));
//    }
//
//    public static ObjectAnimator getTranslateXAnimator(View view, float finalPositionX, long duration, long initialDelay, Interpolator interpolator) {
//        ObjectAnimator translationXAnimator = ObjectAnimator.ofFloat(view, View.TRANSLATION_X, finalPositionX);
//        translationXAnimator.setDuration(duration);
//        translationXAnimator.setStartDelay(initialDelay);
//        translationXAnimator.setInterpolator(interpolator);
//
//        return translationXAnimator;
//    }
//
//    public static ObjectAnimator getTranslateXAnimator(View view, float initialPositionX, float finalPositionX, long duration, long initialDelay, Interpolator interpolator) {
//        ObjectAnimator translationXAnimator = ObjectAnimator.ofFloat(view, View.TRANSLATION_X, initialPositionX, finalPositionX);
//        translationXAnimator.setDuration(duration);
//        translationXAnimator.setStartDelay(initialDelay);
//        translationXAnimator.setInterpolator(interpolator);
//
//        return translationXAnimator;
//    }
//
//    public static ObjectAnimator getTranslateYAnimator(View view, float finalPositionY) {
//        return getTranslateYAnimator(view, finalPositionY, GrAnimationUtils.DURATION_300, 0, new DecelerateInterpolator(GrAnimationUtils.DEFAULT_INTERPOLATOR_SCALE));
//    }
//
//    public static ObjectAnimator getTranslateYAnimator(View view, float finalPositionY, long duration, long initialDelay, Interpolator interpolator) {
//        ObjectAnimator translationYAnimator = ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, finalPositionY);
//        translationYAnimator.setDuration(duration);
//        translationYAnimator.setStartDelay(initialDelay);
//        translationYAnimator.setInterpolator(interpolator);
//
//        return translationYAnimator;
//    }
//
//    public static ObjectAnimator getTranslateYAnimator(View view, float initialPositionY, float finalPositionY, long duration, long initialDelay, Interpolator interpolator) {
//        ObjectAnimator translationYAnimator = ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, initialPositionY, finalPositionY);
//        translationYAnimator.setDuration(duration);
//        translationYAnimator.setStartDelay(initialDelay);
//        translationYAnimator.setInterpolator(interpolator);
//
//        return translationYAnimator;
//    }
//
//    public static ObjectAnimator getRotationAnimator(View view, float initialAngle, float finalAngle) {
//        return getRotationAnimator(view, initialAngle, finalAngle, GrAnimationUtils.DURATION_300, 0, new DecelerateInterpolator(GrAnimationUtils.DEFAULT_INTERPOLATOR_SCALE));
//    }
//
//    public static ObjectAnimator getRotationAnimator(View view, float initialAngle, float finalAngle, long duration, long initialDelay, Interpolator interpolator) {
//        ObjectAnimator rotationAnimator = ObjectAnimator.ofFloat(view, View.ROTATION, initialAngle, finalAngle);
//        rotationAnimator.setDuration(duration);
//        rotationAnimator.setStartDelay(initialDelay);
//        rotationAnimator.setInterpolator(interpolator);
//
//        return rotationAnimator;
//    }
//
//    public static ObjectAnimator getScrollYAnimator(View view, int finalScrollY, long duration, long initialDelay, Interpolator interpolator) {
//        ObjectAnimator scrollYAnimator = ObjectAnimator.ofInt(view, "scrollY", finalScrollY);
//        scrollYAnimator.setDuration(duration);
//        scrollYAnimator.setStartDelay(initialDelay);
//        scrollYAnimator.setInterpolator(interpolator);
//
//        return scrollYAnimator;
//    }
//
//    public static ObjectAnimator getTextColorAnimator(TextView textView, int fromColor, int toColor) {
//        return getTextColorAnimator(textView, fromColor, toColor, GrAnimationUtils.DURATION_300, 0, new DecelerateInterpolator(GrAnimationUtils.DEFAULT_INTERPOLATOR_SCALE));
//    }
//
//    public static ObjectAnimator getTextColorAnimator(TextView textView, int fromColor, int toColor, long duration, long initialDelay, Interpolator interpolator) {
//        ObjectAnimator textColorAnimator = ObjectAnimator.ofArgb(textView, "textColor", fromColor, toColor);
//        textColorAnimator.setDuration(duration);
//        textColorAnimator.setStartDelay(initialDelay);
//        textColorAnimator.setInterpolator(interpolator);
//
//        return textColorAnimator;
//    }
//
//    public static ObjectAnimator getBackgroundColorAnimator(View view, int fromColor, int toColor) {
//        return getBackgroundColorAnimator(view, fromColor, toColor, GrAnimationUtils.DURATION_300, 0, new DecelerateInterpolator(GrAnimationUtils.DEFAULT_INTERPOLATOR_SCALE));
//    }
//
//    public static ObjectAnimator getBackgroundColorAnimator(View view, int fromColor, int toColor, long duration, long initialDelay, Interpolator interpolator) {
//        ObjectAnimator backgroundColorAnimator = ObjectAnimator.ofArgb(view, "backgroundColor", fromColor, toColor);
//        backgroundColorAnimator.setDuration(duration);
//        backgroundColorAnimator.setStartDelay(initialDelay);
//        backgroundColorAnimator.setInterpolator(interpolator);
//
//        return backgroundColorAnimator;
//    }
//
//    public static void animateExpandView(final View view, int duration, int targetHeight, Interpolator interpolator) {
//        view.setVisibility(View.VISIBLE);
//        animateHeightChangeForView(view, duration, targetHeight, interpolator);
//    }
//
//    public static void animateCollapseView(final View view, int duration, int targetHeight, Interpolator interpolator) {
//        animateHeightChangeForView(view, duration, targetHeight, interpolator);
//    }
//
//    public static void animateHeightChangeForView(final View view, int duration, int targetHeight, Interpolator interpolator) {
//        int prevHeight = view.getHeight();
//        ValueAnimator valueAnimator = ValueAnimator.ofInt(prevHeight, targetHeight);
//        valueAnimator.setInterpolator(interpolator);
//        valueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
//            @Override
//            public void onAnimationUpdate(ValueAnimator animation) {
//                view.getLayoutParams().height = (int) animation.getAnimatedValue();
//                view.requestLayout();
//            }
//        });
//        valueAnimator.setDuration(duration);
//        valueAnimator.start();
//    }
//
//    public static ObjectAnimator getScaleXYAnimation(float initialScaleX, float finalScaleX, float initialScaleY, float finalScaleY, View view) {
//        ObjectAnimator scale = ObjectAnimator.ofPropertyValuesHolder(view,
//                PropertyValuesHolder.ofFloat("scaleX", initialScaleX, finalScaleX),
//                PropertyValuesHolder.ofFloat("scaleY", initialScaleY, finalScaleY));
//
//        return scale;
//    }
//
//    public static ObjectAnimator getScaleXYAnimation(View view, float initialScaleX, float finalScaleX, float initialScaleY, float finalScaleY, long duration, Interpolator interpolator) {
//        ObjectAnimator scaleAnimator = ObjectAnimator.ofPropertyValuesHolder(view,
//                PropertyValuesHolder.ofFloat("scaleX", initialScaleX, finalScaleX),
//                PropertyValuesHolder.ofFloat("scaleY", initialScaleY, finalScaleY));
//
//        scaleAnimator.setDuration(duration);
//        scaleAnimator.setInterpolator(interpolator == null ? new LinearInterpolator() : interpolator);
//
//        return scaleAnimator;
//    }
//
//    public static int getSoftKeysHeight(Activity activity) {
//        DisplayMetrics metrics = new DisplayMetrics();
//        Display display = activity.getWindowManager().getDefaultDisplay();
//
//        display.getMetrics(metrics);
//        int usableHeight = metrics.heightPixels;
//
//        display.getRealMetrics(metrics);
//        int realHeight = metrics.heightPixels;
//
//        return realHeight > usableHeight ? realHeight - usableHeight : 0;
//    }
//
//    public static int[] getViewLocationOnScreen(View view) {
//        int locationArray[] = new int[2];
//        view.getLocationOnScreen(locationArray);
//        return locationArray;
//    }
//
//    public static int getVisibleViewHeight(View view) {
//        Rect rect = new Rect();
//        view.getGlobalVisibleRect(rect);
//        return rect.height();
//    }
//
//    public static int getStatusBarHeight(Context context) {
//        Rect rectangle = new Rect();
//        if (context instanceof Activity) {
//            Window window = ((Activity) context).getWindow();
//            window.getDecorView().getWindowVisibleDisplayFrame(rectangle);
//            return rectangle.top;
//        }
//        return 0;
//    }
//
//    public static int parseColor(Context context, String colorCode, int backupColorId) {
//        if (!TextUtils.isEmpty(colorCode)) {
//            int color;
//            try {
//                color = Color.parseColor(colorCode);
//                return color;
//            } catch (IllegalArgumentException exception) {
//                Log.e(LOG_TAG, exception, CommonLib.Priority.MEDIUM);
//                return getColor(context, backupColorId);
//            }
//        }
//        return getColor(context, backupColorId);
//    }
//
//    public static void darkenStatusBar(Activity activity, int color) {
//        activity.getWindow().setStatusBarColor(darkenColor(UIUtils.getColor(activity, color)));
//    }
//
//    public static void setStatusBarColor(Activity activity, int color) {
//        activity.getWindow().setStatusBarColor(UIUtils.getColor(activity, color));
//    }
//
//    private static int darkenColor(int color) {
//        float[] hsv = new float[3];
//        Color.colorToHSV(color, hsv);
//        hsv[2] *= 0.8f;
//        return Color.HSVToColor(hsv);
//    }
//
//    public static void strikeOutTextView(TextView textView) {
//        if (textView != null) {
//            textView.setPaintFlags(textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
//        }
//    }
//
//    public static float getResourceDimension(Resources resources, int id) {
//        return resources.getDimensionPixelSize(id);
//    }
//
//    public static void removeStrikeOutTextView(TextView textView) {
//        if (textView != null) {
//            textView.setPaintFlags(textView.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
//        }
//    }
//
//    public static Bitmap getBitmapFromView(View view, Canvas canvas, int width, int height) {
//        Bitmap bitmap = Bitmap.createBitmap(width, height, BITMAP_CONFIG_DEFAULT);
//        canvas.setBitmap(bitmap);
//        Drawable bgDrawable = view.getBackground();
//        if (bgDrawable != null)
//            bgDrawable.draw(canvas);
//        else
//            canvas.drawColor(Color.WHITE);
//        view.draw(canvas);
//        return bitmap;
//    }
//
//    public static Bitmap getBitmapFromRecyclerView(RecyclerView view) {
//
//        RecyclerView.Adapter adapter = view.getAdapter();
//        Bitmap bigBitmap = null;
//
//        if (adapter != null) {
//
//            Paint paint = new Paint();
//            int size = adapter.getItemCount();
//            int height = 0;
//            final int maxMemory = (int) (Runtime.getRuntime().maxMemory() / CommonLib.KILOBYTE);
//
//            try {
//                // Use 1/8th of the available memory for this memory cache.
//                final int cacheSize = maxMemory / SCREENSHOT_MAX_MEMORY_SHARE_DIVISOR;
//                LruCache<Integer, Bitmap> bitmapCache = new LruCache<>(cacheSize);
//
//                for (int index = 0; index < size; index++) {
//                    RecyclerView.ViewHolder holder = adapter.createViewHolder(view, adapter.getItemViewType(index));
//                    View recyclerItem = holder.itemView;
//
//                    adapter.onBindViewHolder(holder, index);
//                    recyclerItem.measure(View.MeasureSpec.makeMeasureSpec(view.getWidth(), View.MeasureSpec.EXACTLY),
//                            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
//                    recyclerItem.layout(0, 0, recyclerItem.getMeasuredWidth(), recyclerItem.getMeasuredHeight());
//                    recyclerItem.setDrawingCacheEnabled(true);
//                    recyclerItem.buildDrawingCache();
//                    Bitmap drawingCache = recyclerItem.getDrawingCache();
//                    if (drawingCache != null) {
//                        bitmapCache.put(index, drawingCache);
//                    }
//                    height += recyclerItem.getMeasuredHeight();
//                }
//
//                Canvas bigCanvas = new Canvas();
//                bigBitmap = getBitmapFromView(view, bigCanvas, view.getMeasuredWidth(), height);
//
//                int top = 0;
//                for (int index = 0; index < size; index++) {
//                    Bitmap bitmap = bitmapCache.get(index);
//                    bigCanvas.drawBitmap(bitmap, 0f, top, paint);
//                    top += bitmap.getHeight();
//                    bitmap.recycle();
//                }
//                bitmapCache.evictAll();
//            } catch (OutOfMemoryError outOfMemoryError) {
//                Log.e(LOG_TAG, outOfMemoryError.getMessage(), CommonLib.Priority.HIGH);
//            }
//        }
//
//        return bigBitmap;
//    }
//
//    public static View getVerticalDivider(final Context context) {
//
//        final View view = new View(context);
//        view.post(new Runnable() {
//            @Override
//            public void run() {
//                view.getLayoutParams().width = (int) UIUtils.getDimension(context, R.dimen.divider_view_height);
//                view.getLayoutParams().height = ViewGroup.LayoutParams.MATCH_PARENT;
//                view.setBackgroundColor(UIUtils.getColor(context, R.color.dbdbdb));
//            }
//        });
//        return view;
//    }
//
//    public static View getHorizontalDivider(final Context context) {
//
//        final View view = new View(context);
//        view.post(new Runnable() {
//            @Override
//            public void run() {
//                view.getLayoutParams().width = ViewGroup.LayoutParams.MATCH_PARENT;
//                view.getLayoutParams().height = (int) UIUtils.getDimension(context, R.dimen.divider_view_height);
//                view.setBackgroundColor(UIUtils.getColor(context, R.color.dbdbdb));
//            }
//        });
//        return view;
//    }
//
//    public static boolean isViewVisible(View view, View parentView) {
//
//        int parentLocationArray[] = UIUtils.getViewLocationOnScreen(parentView);
//        int locationArray[] = UIUtils.getViewLocationOnScreen(view);
//
//        return ((locationArray[1] > parentLocationArray[1]) && (locationArray[1] + view.getHeight() < parentLocationArray[1] + parentView.getHeight()));
//    }
//
//    public static GradientDrawable parseGradientDrawable(Gradient gradient, Drawable existingDrawable) {
//        GradientDrawable drawable;
//        if (existingDrawable instanceof GradientDrawable) {
//            drawable = (GradientDrawable) existingDrawable.mutate();
//        } else drawable = new GradientDrawable();
//        if (gradient.getColors() != null)
//            drawable.setColors(gradient.getGradientColors());
//        else if (gradient.getColor() != null)
//            drawable.setColor(UIUtils.getColor(gradient.getColor()));
//        if (gradient.getCornerRadius() != -1)
//            drawable.setCornerRadius((float) gradient.getCornerRadius());
//        switch (gradient.getGradientType()) {
//            case Gradient.LINEAR:
//                drawable.setGradientType(GradientDrawable.LINEAR_GRADIENT);
//                break;
//            case Gradient.RADIAL:
//                drawable.setGradientType(GradientDrawable.RADIAL_GRADIENT);
//                drawable.setGradientRadius((float) gradient.getRadius());
//                drawable.setGradientCenter((float) gradient.getCenterX(), (float) gradient.getCenterY());
//                break;
//        }
//        return drawable;
//    }
//
//    public static Drawable applyColorToDrawable(Drawable drawable, @ColorInt int color) {
//        if (drawable != null) {
//            if (drawable instanceof GradientDrawable) ((GradientDrawable) drawable).setColor(color);
//            return drawable;
//        } else {
//            return new ColorDrawable(color);
//        }
//    }
//
//    public static Drawable getRoundedColorDrawable(Context context, int color, int radius) {
//        GradientDrawable gradientDrawable = new GradientDrawable();
//        gradientDrawable.setColor(color);
//        gradientDrawable.setCornerRadius(CommonLib.convertDpToPixel(radius, context));
//        return gradientDrawable;
//    }
//
//    public static Drawable getRoundedColorDrawable(Context context, @ColorRes int color, int topCornerRadius, int bottomCornerRadius) {
//        GradientDrawable gradientDrawable = new GradientDrawable();
//        gradientDrawable.setColor(getColor(context, color));
//
//        topCornerRadius = (int) CommonLib.convertDpToPixel(topCornerRadius, context);
//        bottomCornerRadius = (int) CommonLib.convertDpToPixel(bottomCornerRadius, context);
//
//        setCornerRadius(gradientDrawable, topCornerRadius, topCornerRadius, bottomCornerRadius, bottomCornerRadius);
//        return gradientDrawable;
//    }
//
//    public static int blendColors(int from, int to, float ratio) {
//        float inverseRatio = 1f - ratio;
//
//        float red = Color.red(to) * ratio + Color.red(from) * inverseRatio;
//        float green = Color.green(to) * ratio + Color.green(from) * inverseRatio;
//        float blue = Color.blue(to) * ratio + Color.blue(from) * inverseRatio;
//
//        return Color.rgb((int) red, (int) green, (int) blue);
//    }
//
//    public static void setTextSize(TextView textView, @DimenRes int fontSize) {
//        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX,
//                textView.getContext().getResources().getDimension(fontSize));
//    }
//
//    public static void toggleImageColor(ImageView imageView, int saturation) {
//        //saturation=0 for gray-scale Image and 1 for identity/coloured Image
//        ColorMatrix matrix = new ColorMatrix();
//        matrix.setSaturation(saturation);
//        ColorMatrixColorFilter filter = new ColorMatrixColorFilter(matrix);
//        imageView.setColorFilter(filter);
//    }
//
//    public static void setBackgroundForOffer(boolean isSbc, Product product, View offer) {
//        if (product.getInventory() == 0)
//            offer.setBackgroundResource(R.drawable.rectangle_grey_curved);
//        else
//            toggleSBCBackgroundForOffer(offer, isSbc);
//    }
//
//    public static void setCornerRadius(GradientDrawable drawable,
//                                       float topLeft,
//                                       float topRight,
//                                       float bottomRight,
//                                       float bottomLeft) {
//        drawable.setCornerRadii(new float[]{topLeft, topLeft, topRight, topRight,
//                bottomRight, bottomRight, bottomLeft, bottomLeft});
//    }
//
//    public static void setCornerRadius(GradientDrawable drawable, float radius) {
//        drawable.setCornerRadius(radius);
//    }
//}
