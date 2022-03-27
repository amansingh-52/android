package com.grofers.customerapp.ui.screens.login.models;

/**
 * Created by Amandeep Anguralla on 4/14/15.
 */

public class LogoutResponse {
    private String message;
    private boolean success;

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
}
