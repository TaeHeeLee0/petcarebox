package com.ssafy.petcarebox.dto;

public class FcmTokenUpsertRequest {
    private String userId;
    private String fcmToken;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getFcmToken() { return fcmToken; }
    public void setFcmToken(String fcmToken) { this.fcmToken = fcmToken; }
}
