package com.grofers.customerapp.common;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.grofers.customerapp.R;

public class GrofersToast {

    private Context context;


    public GrofersToast(Context context) {
        this.context = context;
    }

    public void showToastMessage(String toastMessage) {
        showToastMessage(toastMessage, Toast.LENGTH_SHORT);
    }

    public void showToastMessage(String toastMessage, int duration) {
        showToastMessage(toastMessage, -1, duration);
    }

    public void showToastMessage(String toastMessage, int gravity, int duration) {
        showToastMessage(toastMessage, gravity, -1, -1, duration);
    }

    public void showToastMessage(String toastMessage, int gravity, int xoffset, int yoffset) {
        showToastMessage(toastMessage, gravity, xoffset, yoffset, Toast.LENGTH_SHORT);
    }

    public void showToastMessage(String toastMessage, int gravity, int xoffset, int yoffset, int duration) {
        try {
            if (!TextUtils.isEmpty(toastMessage)) {
                Toast toast = new Toast(context);

                if (gravity == -1)
                    gravity = toast.getGravity();
                if (xoffset == -1)
                    xoffset = toast.getXOffset();
                if (yoffset == -1)
                    yoffset = toast.getYOffset();

                toast.setGravity(gravity, xoffset, yoffset);

                View layout = View.inflate(context, R.layout.custom_toast_view, null);
                TextView txtToastMessage = layout.findViewById(R.id.txt_toast_message);
                toast.setView(layout);
                txtToastMessage.setText(toastMessage);

                toast.setDuration(duration);
                toast.show();
            }
        } catch (Exception e) {

        }
    }
}
