package com.grofers.customerapp.common.views;

//import android.app.Activity;
//import android.app.AlertDialog;
//import android.app.Dialog;
//import android.content.Context;
//import android.content.DialogInterface;
//import android.graphics.Color;
//import android.graphics.drawable.ColorDrawable;
//import android.os.Bundle;
//import android.text.Html;
//import android.text.TextUtils;
//import android.text.method.ScrollingMovementMethod;
//import android.view.Gravity;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.view.Window;
//import android.widget.ImageView;
//import android.widget.LinearLayout;
//import android.widget.RelativeLayout;
//import android.widget.ScrollView;
//import android.widget.TextView;
//
//import androidx.annotation.NonNull;
//import androidx.annotation.Nullable;
//import androidx.fragment.app.DialogFragment;
//import androidx.fragment.app.Fragment;
//
//import com.grofers.customerapp.R;
//import com.grofers.customerapp.customviews.IconTextView;
//import com.grofers.customerapp.interfaces.NoticeDialogListener;
//import com.grofers.customerapp.log.Log;
//import com.grofers.customerapp.payment.utils.PaymentsConfig;
//import com.grofers.customerapp.utils.CommonLib;
//import com.grofers.customerapp.webview.GrofersWebView;
//
//import java.util.ArrayList;
//
//public class CustomDialogBox extends DialogFragment {
//    private static final String LOG_TAG = CustomDialogBox.class.getSimpleName();
//
//    public static final int DEFAULT_ID = 0;
//
//    public static final String MESSAGE = "message";
//
//    public static final String WEB_MESSAGE = "web_message";
//
//    public static final String MESSAGE_2 = "message_2";
//
//    public static final String MESSAGE_LIST = "message_list";
//
//    public static final String ICON = "icon";
//
//    public static final String IMAGE = "image";
//
//    public static final String TOP_IMAGE = "top_image";
//
//    public static final String TITLE = "title";
//
//    public static final String TITLE_TEXT_SIZE = "title_text_size";
//
//    public static final String BUTTON_POSITIVE = "positive";
//
//    public static final String BUTTON_POSITIVE_GRAVITY = "positive_btn_gravity";
//
//    public static final String TITLE_GRAVITY = "title_gravity";
//
//    public static final String BUTTON_NEGATIVE = "negative";
//
//    public static final String BUTTON_NEUTRAL = "neutral";
//
//    public static final String BUTTON_CANCEL = "cancel";
//
//    public static final String ID = "id";
//
//    public static final String IMAGE_WIDTH = "image_width";
//    public static final String IMAGE_HEIGHT = "image_height";
//
//    private String message;
//    private String webMessage;
//    private String message_part2;
//    private ArrayList<String> messageList;
//    private String title;
//    private String icon;
//    private int image = View.NO_ID;
//    private int topImageId = View.NO_ID;
//    private String positive;
//    private String negative;
//    private String cancel;
//    private LinearLayout bulletListView;
//    private int imageWidth;
//    private int imageHeight;
//    private int id;
//
//    private NoticeDialogListener mListener;
//
//    private Context mContext;
//
//    private Bundle bundle;
//
//
//    public CustomDialogBox() {}
//
//    @Override
//    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
//        if (getDialog() != null) {
//            getDialog().getWindow().requestFeature(Window.FEATURE_NO_TITLE);
//            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
//            if (id == PaymentsConfig.ID_DIALOG_COD) getDialog().setCanceledOnTouchOutside(false);
//        }
//        return super.onCreateView(inflater, container, savedInstanceState);
//    }
//
//    @Override
//    public void onAttach(@NonNull Activity activity) {
//        super.onAttach(activity);
//        if (mContext == null) {
//            mContext = activity;
//        }
//        if (mListener == null) {
//            if (getTargetFragment() != null && getTargetFragment() instanceof NoticeDialogListener)
//                mListener = (NoticeDialogListener) getTargetFragment();
//            else if (activity instanceof NoticeDialogListener)
//                mListener = (NoticeDialogListener) activity;
//            else
//                throw new ClassCastException("Must implement NoticeDialogListener CustomDialogBox");
//        }
//    }
//
//    public void setNoticeDialogListener(NoticeDialogListener noticeDialogListener) {
//        mListener = noticeDialogListener;
//    }
//
//    public void setDialogListener(Fragment mListener) throws ClassCastException {
//        try {
//            this.mListener = (NoticeDialogListener) mListener;
//            this.mContext = mListener.getContext();
//        } catch (ClassCastException ex) {
//            throw new ClassCastException("Must implement NoticeDialogListener");
//        }
//    }
//
//    @Override
//    public void onSaveInstanceState(@NonNull Bundle outState) {
//        super.onSaveInstanceState(outState);
//        outState.putString(MESSAGE, message);
//        outState.putString(MESSAGE_2, message_part2);
//        outState.putStringArrayList(MESSAGE_LIST, messageList);
//        outState.putString(TITLE, title);
//        outState.putString(ICON, icon);
//        outState.putInt(IMAGE, image);
//        outState.putString(BUTTON_POSITIVE, positive);
//        outState.putString(BUTTON_NEGATIVE, negative);
//        outState.putString(BUTTON_CANCEL, cancel);
//        outState.putInt(ID, id);
//        outState.putInt(IMAGE_WIDTH, imageWidth);
//        outState.putInt(IMAGE_HEIGHT, imageHeight);
//        outState.putAll(bundle);
//        outState.putInt(TOP_IMAGE, topImageId);
//        outState.putString(WEB_MESSAGE, webMessage);
//    }
//
//    @NonNull
//    @Override
//    public Dialog onCreateDialog(Bundle savedInstanceState) {
//        //AlertDialog alertDialog;
//        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
//        imageWidth = 0;
//        imageHeight = 0;
//
//        if (savedInstanceState == null)
//            bundle = getArguments();
//        else
//            bundle = savedInstanceState;
//
//        assert bundle != null;
//        message_part2 = bundle.getString(CustomDialogBox.MESSAGE_2);
//        message = bundle.getString(CustomDialogBox.MESSAGE);
//        messageList = bundle.getStringArrayList(CustomDialogBox.MESSAGE_LIST);
//        title = bundle.getString(CustomDialogBox.TITLE);
//        icon = bundle.getString(CustomDialogBox.ICON);
//        image = bundle.getInt(CustomDialogBox.IMAGE, View.NO_ID);
//        positive = bundle.getString(CustomDialogBox.BUTTON_POSITIVE);
//        negative = bundle.getString(CustomDialogBox.BUTTON_NEGATIVE);
//        cancel = bundle.getString(CustomDialogBox.BUTTON_CANCEL);
//        id = bundle.getInt(CustomDialogBox.ID, DEFAULT_ID);
//        imageWidth = bundle.getInt(CustomDialogBox.IMAGE_WIDTH);
//        imageHeight = bundle.getInt(CustomDialogBox.IMAGE_HEIGHT);
//        topImageId = bundle.getInt(TOP_IMAGE, View.NO_ID);
//        webMessage = bundle.getString(WEB_MESSAGE);
//
//        View view;
//        if (getActivity() != null) {
//            LayoutInflater inflater = LayoutInflater.from(getActivity());
//            view = inflater.inflate(R.layout.custom_dialog_box, null);
//            builder.setView(view);
//
//            TextView btn_negative = (TextView) view.findViewById(R.id.btn_negative);
//            TextView btn_positive = (TextView) view.findViewById(R.id.btn_positive);
//            TextView btn_cancel = (TextView) view.findViewById(R.id.btn_cancel);
//            View cancel_separator = (View) view.findViewById(R.id.cancel_separator);
//            TextView dialog_desc_2 = (TextView) view.findViewById(R.id.desc_part2);
//            TextView dialog_desc = (TextView) view.findViewById(R.id.dialog_delivery_desc);
//            TextView dialog_title = (TextView) view.findViewById(R.id.dialog_delivery_title);
//            IconTextView dialog_icon = (IconTextView) view.findViewById(R.id.ic_dialog_pic);
//            final GrofersWebView webView = (GrofersWebView) view.findViewById(R.id.web_message);
//            ImageView dialog_image = (ImageView) view.findViewById(R.id.dialog_image);
//            ScrollView dialogBulletListParent = (ScrollView) view.findViewById(R.id.dialog_bullet_list_parent);
//            bulletListView = (LinearLayout) view.findViewById(R.id.dialog_bullet_list);
//            ImageView dialogImageOnTop = (ImageView) view.findViewById(R.id.dialog_image_top);
//
//            if (negative != null) {
//                btn_negative.setText(negative);
//                btn_negative.setOnClickListener(v -> {
//                    try {
//                        mListener.onDialogNegativeClick(CustomDialogBox.this, bundle, id);
//                    } catch (NullPointerException exception) {
//                        Log.e(LOG_TAG, "You need to implement interface NoticeDialogListener CustomDialogBox", CommonLib.Priority.MEDIUM);
//                    }
//                });
//            } else {
//                btn_negative.setVisibility(View.GONE);
//            }
//
//            if (positive != null) {
//                btn_positive.setText(positive);
//                btn_positive.setOnClickListener(v -> {
//                    try {
//                        mListener.onDialogPositiveClick(CustomDialogBox.this, bundle, id);
//                    } catch (NullPointerException exception) {
//                        Log.e(LOG_TAG, "You need to implement interface NoticeDialogListener CustomDialogBox", CommonLib.Priority.MEDIUM);
//                    }
//                });
//            } else {
//                btn_positive.setVisibility(View.GONE);
//            }
//
//            if (cancel != null) {
//                btn_cancel.setText(cancel);
//                btn_cancel.setOnClickListener(v -> {
//                    try {
//                        mListener.onDialogNegativeClick(CustomDialogBox.this, bundle, id);
//                    } catch (NullPointerException exception) {
//                        Log.e(LOG_TAG, "You need to implement interface NoticeDialogListener CustomDialogBox", CommonLib.Priority.MEDIUM);
//                    }
//                });
//            } else {
//                cancel_separator.setVisibility(View.GONE);
//                btn_cancel.setVisibility(View.GONE);
//            }
//
//            if (message != null) {
//                dialog_desc.setText(Html.fromHtml(message));
//                dialog_desc.setMovementMethod(new ScrollingMovementMethod());
//            } else
//                dialog_desc.setVisibility(View.GONE);
//
//            if (message_part2 != null) {
//                dialog_desc_2.setText(Html.fromHtml(message_part2));
//                dialog_desc_2.setMovementMethod(new ScrollingMovementMethod());
//            } else
//                dialog_desc_2.setVisibility(View.GONE);
//
//            if (messageList != null && messageList.size() != 0) {
//                dialogBulletListParent.setVisibility(View.VISIBLE);
//                showMessageList(messageList);
//            } else {
//                dialogBulletListParent.setVisibility(View.GONE);
//            }
//
//            if (title != null) {
//                dialog_title.setText(title);
//            } else
//                dialog_title.setVisibility(View.GONE);
//
//            if (image != View.NO_ID) {
//                dialog_image.setVisibility(View.VISIBLE);
//                dialog_image.setImageResource(image);
//                if (imageWidth != 0 && imageHeight != 0) {
//                    if (btn_positive.getVisibility() == View.VISIBLE) {
//                        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) btn_positive.getLayoutParams();
//                        btn_positive.setLayoutParams(layoutParams);
//                        btn_positive.setPadding(btn_positive.getPaddingLeft(), btn_positive.getPaddingTop(), btn_positive.getPaddingRight(), CommonLib.getDensityPixels(mContext, 12));
//                    }
//                    LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) dialog_image.getLayoutParams();
//                    params.leftMargin = CommonLib.getDensityPixels(mContext, 40);
//                    params.rightMargin = CommonLib.getDensityPixels(mContext, 20);
//                }
//            } else
//                dialog_image.setVisibility(View.GONE);
//
//            if (icon != null)
//                dialog_icon.setText(icon);
//            else {
//                dialog_icon.setVisibility(View.GONE);
//                dialog_desc.setGravity(Gravity.LEFT);
//                dialog_title.setGravity(Gravity.LEFT);
//            }
//
//            if (topImageId != View.NO_ID) {
//                dialogImageOnTop.setImageResource(topImageId);
//                dialogImageOnTop.setVisibility(View.VISIBLE);
//            } else {
//                dialogImageOnTop.setVisibility(View.GONE);
//            }
//
//            if (TextUtils.isEmpty(webMessage)) {
//                webView.setVisibility(View.GONE);
//            } else {
//                webView.setVisibility(View.VISIBLE);
//                webView.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
//                webView.loadDataWithCustomFont(webMessage, "text/html", "UTF-8");
//            }
//        }
//        return builder.create();
//    }
//
//    private void showMessageList(ArrayList<String> listItems) {
//        for (String item : listItems) {
//            if (TextUtils.isEmpty(item))
//                continue;
//            View v = LayoutInflater.from(mContext).inflate(R.layout.single_row_bullet_item, null);
//            ((TextView) v.findViewById(R.id.text)).setText(Html.fromHtml(item));
//            bulletListView.addView(v);
//        }
//    }
//
//    @Override
//    public void onDismiss(@NonNull DialogInterface dialog) {
//        mListener.onDialogDismiss(this, bundle, id);
//        bundle.remove(CustomDialogBox.MESSAGE);
//        bundle.remove(CustomDialogBox.TITLE);
//        bundle.remove(CustomDialogBox.ICON);
//        bundle.remove(CustomDialogBox.IMAGE);
//        bundle.remove(CustomDialogBox.BUTTON_POSITIVE);
//        bundle.remove(CustomDialogBox.BUTTON_NEGATIVE);
//        bundle.remove(CustomDialogBox.BUTTON_CANCEL);
//        bundle.remove(CustomDialogBox.ID);
//        bundle.remove(CustomDialogBox.IMAGE_WIDTH);
//        bundle.remove(CustomDialogBox.IMAGE_HEIGHT);
//        bundle.remove(TOP_IMAGE);
//        bundle.remove(WEB_MESSAGE);
//        super.onDismiss(dialog);
//    }
//}
