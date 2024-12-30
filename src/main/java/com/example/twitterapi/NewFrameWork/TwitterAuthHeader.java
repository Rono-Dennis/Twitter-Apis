package com.example.twitterapi.NewFrameWork;

import com.example.twitterapi.FinalFramework.SearchTweetService;
import com.example.twitterapi.TwitterApiApplication;
import com.example.twitterapi.FinalFramework.model.AccountClass;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class TwitterAuthHeader {
    private  final SearchTweetService searchTweetService;
    static Logger logger=Logger.getLogger(TwitterAuthHeader.class.getName());

    public TwitterAuthHeader(SearchTweetService searchTweetService) {
        this.searchTweetService = searchTweetService;
    }

    public static String buildAuthHeader(String method, String url, String consumerKey, String consumerSecret,
                                         String token, String tokenSecret, Map<String, String> additionalParams) throws Exception {
        // Add required OAuth parameters
        Map<String, String> params = new HashMap<>();
        params.put("oauth_consumer_key", consumerKey);
        params.put("oauth_nonce", String.valueOf(System.currentTimeMillis()));
        params.put("oauth_signature_method", "HMAC-SHA1");
        params.put("oauth_timestamp", String.valueOf(System.currentTimeMillis() / 1000));
        params.put("oauth_token", token);
        params.put("oauth_version", "1.0");

        logger.info("oauth_nonce "+String.valueOf(System.currentTimeMillis()));
        logger.info("oauth_timestamp "+String.valueOf(System.currentTimeMillis() / 1000));
        // Add any additional parameters
        if (additionalParams != null) {
            params.putAll(additionalParams);
        }

        // Generate OAuth signature
        String signature = TwitterAuthUtils.generateSignature(method, url, params, consumerSecret, tokenSecret);
        params.put("oauth_signature", signature);

        // Build the Authorization header
        StringBuilder header = new StringBuilder("OAuth ");
        for (Map.Entry<String, String> entry : params.entrySet()) {
            header.append(entry.getKey())
                    .append("=\"")
                    .append(TwitterAuthUtils.urlEncode(entry.getValue()))
                    .append("\", ");
        }

        // Remove trailing comma and space
        return header.substring(0, header.length() - 2);
    }

    public static void main(String[] args) throws Exception {

    }

    private void getSignature() throws Exception {
        AccountClass accountClass=searchTweetService.MapAccountCredentialsToClass(TwitterApiApplication.AMKENYAN);
        String consumerKey = accountClass.getConsumerKey(); // API Key
        String consumerSecret = accountClass.getConsumerSecret(); // API Key Secret
        String accessToken = accountClass.getAccessToken(); // Access Token
        String accessTokenSecret = accountClass.getAccessTokenSecret(); // Access Token Secret
        String url = "https://api.twitter.com/1.1/statuses/update.json";
        // Add required OAuth parameters
        Map<String, String> params = new HashMap<>();
        params.put("oauth_consumer_key", consumerKey);
        params.put("oauth_nonce", String.valueOf(System.currentTimeMillis()));
        params.put("oauth_signature_method", "HMAC-SHA1");
        params.put("oauth_timestamp", String.valueOf(System.currentTimeMillis() / 1000));
        params.put("oauth_token", accessToken);
        params.put("oauth_version", "1.0");
        String signature = TwitterAuthUtils.generateSignature("POST", url, params, consumerSecret, accessTokenSecret);
        System.out.println("signature "+signature);
        System.out.println("oauth_timestamp "+String.valueOf(System.currentTimeMillis() / 1000));
    }
}

