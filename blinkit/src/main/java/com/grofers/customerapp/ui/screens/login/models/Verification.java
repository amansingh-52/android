package com.grofers.customerapp.ui.screens.login.models;
import com.google.gson.annotations.SerializedName;
import com.grofers.customerapp.common.User;
import com.grofers.customerapp.referralscratchcarddialog.ScratchCardData;

public class Verification {

    @SerializedName("access_token")
    private String accessToken;

    @SerializedName("message")
    private String message;

    @SerializedName("success")
    private boolean success;

    @SerializedName("user")
    private User user;

    @SerializedName("verified")
    private boolean verified;

    @SerializedName("referral_valid")
    private boolean referralValid;

    @SerializedName("referee_benefit")
    private String refereeBenefit;

    @SerializedName("referral_code")
    private String referralCode;

    @SerializedName("user_profile_data")
    private UserAttributes userAttributes;

    @SerializedName("scratch_card_data")
    private ScratchCardData scratchCardData;

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public boolean isReferralValid() {
        return referralValid;
    }

    public void setReferralValid(boolean referralValid) {
        this.referralValid = referralValid;
    }

    public String getReferralCode() {
        return referralCode;
    }

    public void setReferralCode(String referralCode) {
        this.referralCode = referralCode;
    }

    public String getRefereeBenefit() {
        return refereeBenefit;
    }

    public void setRefereeBenefit(String refereeBenefit) {
        this.refereeBenefit = refereeBenefit;
    }

    public UserAttributes getUserAttributes() {
        return userAttributes;
    }

    public void setUserAttributes(UserAttributes userAttributes) {
        this.userAttributes = userAttributes;
    }

    public ScratchCardData getScratchCardData() {
        return scratchCardData;
    }

    public void setScratchCardData(ScratchCardData scratchCardData) {
        this.scratchCardData = scratchCardData;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Verification)) return false;

        Verification that = (Verification) o;

        if (success != that.success) return false;
        if (verified != that.verified) return false;
        if (referralValid != that.referralValid) return false;
        if (accessToken != null ? !accessToken.equals(that.accessToken) : that.accessToken != null)
        return false;
        if (message != null ? !message.equals(that.message) : that.message != null) return false;
        if (user != null ? !user.equals(that.user) : that.user != null) return false;
        if (referralCode != null ? !referralCode.equals(that.referralCode) : that.referralCode != null)
        return false;
        if (refereeBenefit != null ? !refereeBenefit.equals(that.refereeBenefit) : that.refereeBenefit != null)
        return false;
        if (userAttributes != null ? !userAttributes.equals(that.userAttributes) : that.userAttributes != null)
        return false;
        return scratchCardData != null ? scratchCardData.equals(that.scratchCardData) : that.scratchCardData == null;
    }

    @Override
    public int hashCode() {
        int result = accessToken != null ? accessToken.hashCode() : 0;
        result = 31 * result + (message != null ? message.hashCode() : 0);
        result = 31 * result + (success ? 1 : 0);
        result = 31 * result + (user != null ? user.hashCode() : 0);
        result = 31 * result + (verified ? 1 : 0);
        result = 31 * result + (referralValid ? 1 : 0);
        result = 31 * result + (referralCode != null ? referralCode.hashCode() : 0);
        result = 31 * result + (refereeBenefit != null ? refereeBenefit.hashCode() : 0);
        result = 31 * result + (userAttributes != null ? userAttributes.hashCode() : 0);
        result = 31 * result + (scratchCardData != null ? scratchCardData.hashCode() : 0);
        return result;
    }
}
