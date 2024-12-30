package com.example.twitterapi.FinalFramework.model;

import lombok.Data;


public class Variables {
    private String userId;
    private String twitterId;

    public Variables() {
    }

    public Variables(String userId, String twitterId) {
        this.userId = userId;
        this.twitterId = twitterId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getTwitterId() {
        return twitterId;
    }

    public void setTwitterId(String twitterId) {
        this.twitterId = twitterId;
    }
}
