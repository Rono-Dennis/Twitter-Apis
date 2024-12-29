package com.example.twitterapi.model;

import lombok.Data;

@Data
public class AccountClass {
    private String endpoint;
    private String account;
    private String username;
    private String password;
    private String bearerToken;
    private String accountType;
    private String consumerKey;
    private String consumerSecret;
    private String accessToken;
    private String accessTokenSecret;

}
