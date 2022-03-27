package com.grofers.customerapp.ui.screens.login.models;

import com.google.gson.annotations.SerializedName;

public class NumberVerification {
    private String action;
    private boolean login;
    private String message;
    private boolean success;
    @SerializedName("sms_sent")
    private boolean smsSent;
    @SerializedName("is_new_otp_format")
    private boolean isNewOtpFormat;

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public boolean isLogin() {
        return login;
    }

    public void setLogin(boolean login) {
        this.login = login;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public boolean isSmsSent() {
        return smsSent;
    }

    public void setSmsSent(boolean smsSent) {
        this.smsSent = smsSent;
    }

    public boolean isNewOtpFormat() {
        return isNewOtpFormat;
    }

    public void setNewOtpFormat(boolean newOtpFormat) {
        isNewOtpFormat = newOtpFormat;
    }
}
