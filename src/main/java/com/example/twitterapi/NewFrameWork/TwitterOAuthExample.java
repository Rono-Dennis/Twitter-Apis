package com.example.twitterapi.NewFrameWork;

import com.example.twitterapi.FinalFramework.SearchTweetService;
import com.example.twitterapi.TwitterApiApplication;
import com.example.twitterapi.model.AccountClass;

import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Base64;
import java.util.UUID;

public class TwitterOAuthExample {
    private  final SearchTweetService searchTweetService;

    public TwitterOAuthExample(SearchTweetService searchTweetService) {
        this.searchTweetService = searchTweetService;
    }

    public static void main(String[] args) throws Exception {

    }

    private void getOauthToken() throws Exception {
        AccountClass accountClass=searchTweetService.MapAccountCredentialsToClass(TwitterApiApplication.AMKENYAN);
        //String consumerKey = "your_consumer_key";
        //String consumerSecret = "your_consumer_secret";
        //String accessToken = "your_access_token";
        //String accessTokenSecret = "your_access_token_secret";

        String consumerKey = accountClass.getConsumerKey(); // API Key
        String consumerSecret = accountClass.getConsumerSecret(); // API Key Secret
        String accessToken = accountClass.getAccessToken(); // Access Token
        String accessTokenSecret = accountClass.getAccessTokenSecret(); // Access Token Secret
        String tweet = "Hello, Twitter API using HttpURLConnection!";
        //String url = "https://api.twitter.com/1.1/statuses/update.json";

        //String tweet = "Hello Ladies + Gentlemen, a signed OAuth request!";
        String endpoint = "https://api.twitter.com/1.1/statuses/update.json";

        // Generate OAuth parameters
        String oauthNonce = UUID.randomUUID().toString();
        String oauthTimestamp = String.valueOf(System.currentTimeMillis() / 1000);

        // Collect request parameters
        String parameterString =
                "include_entities=true&" +
                        "oauth_consumer_key=" + URLEncoder.encode(consumerKey, "UTF-8") + "&" +
                        "oauth_nonce=" + URLEncoder.encode(oauthNonce, "UTF-8") + "&" +
                        "oauth_signature_method=HMAC-SHA1&" +
                        "oauth_timestamp=" + URLEncoder.encode(oauthTimestamp, "UTF-8") + "&" +
                        "oauth_token=" + URLEncoder.encode(accessToken, "UTF-8") + "&" +
                        "oauth_version=1.0&" +
                        "status=" + URLEncoder.encode(tweet, "UTF-8");

        // Create signature base string
        String baseString = "POST&" + URLEncoder.encode(endpoint, "UTF-8") + "&" +
                URLEncoder.encode(parameterString, "UTF-8");

        // Generate the signing key
        String signingKey = URLEncoder.encode(consumerSecret, "UTF-8") + "&" +
                URLEncoder.encode(accessTokenSecret, "UTF-8");

        // Compute signature
        String oauthSignature = Base64.getEncoder().encodeToString(
                HmacSHA1(baseString, signingKey)
        );

        // Build Authorization header
        String authHeader = "OAuth " +
                "oauth_consumer_key=\"" + URLEncoder.encode(consumerKey, "UTF-8") + "\", " +
                "oauth_nonce=\"" + URLEncoder.encode(oauthNonce, "UTF-8") + "\", " +
                "oauth_signature=\"" + URLEncoder.encode(oauthSignature, "UTF-8") + "\", " +
                "oauth_signature_method=\"HMAC-SHA1\", " +
                "oauth_timestamp=\"" + URLEncoder.encode(oauthTimestamp, "UTF-8") + "\", " +
                "oauth_token=\"" + URLEncoder.encode(accessToken, "UTF-8") + "\", " +
                "oauth_version=\"1.0\"";

        // Set up HttpURLConnection
        URL url = new URL(endpoint + "?status=" + URLEncoder.encode(tweet, "UTF-8"));
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Authorization", authHeader);
        connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        connection.setDoOutput(true);

        // Send request and check response
        int responseCode = connection.getResponseCode();
        System.out.println("Response Code: " + responseCode);

        if (responseCode == 200) {
            System.out.println("Tweet posted successfully!");
        } else {
            System.out.println("Failed to post tweet. Response: " + connection.getResponseMessage());
        }
    }

    public static byte[] HmacSHA1(String data, String key) throws Exception {
        javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA1");
        javax.crypto.spec.SecretKeySpec secret = new javax.crypto.spec.SecretKeySpec(key.getBytes("UTF-8"), "HmacSHA1");
        mac.init(secret);
        return mac.doFinal(data.getBytes("UTF-8"));
    }
}

