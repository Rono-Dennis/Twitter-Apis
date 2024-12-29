package com.example.twitterapi.FinalFramework;

import com.example.twitterapi.TwitterApiApplication;
import com.example.twitterapi.model.AccountClass;
import com.example.twitterapi.model.Variables;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.logging.Logger;

@Service
public class OAuthSignatureGenerator {
    Logger logger=Logger.getLogger(OAuthSignatureGenerator.class.getName());
    private  final SearchTweetService searchTweetService;

    public OAuthSignatureGenerator(SearchTweetService searchTweetService) {
        this.searchTweetService = searchTweetService;
    }

    public static void main(String[] args) throws Exception {
        //signatureGenerator();
    }
    private void signatureGenerator() throws Exception {
        AccountClass accountClass=searchTweetService.MapAccountCredentialsToClass(TwitterApiApplication.AMKENYAN);
        logger.info("accountClass "+accountClass.getConsumerKey());
        Variables variables=searchTweetService.mapVariablesToClass(TwitterApiApplication.VARIABLES);
        String httpMethod = "POST";
        String baseUrl = "https://api.twitter.com/1.1/statuses/update.json";
        Map<String, String> params = new TreeMap<>();

        // Add body and query parameters
        params.put("status", "Hello Ladies + Gentlemen, a signed OAuth request!");
        params.put("include_entities", "true");

        // Add OAuth parameters
        params.put("oauth_consumer_key", accountClass.getConsumerKey());
        params.put("oauth_nonce", UUID.randomUUID().toString().replaceAll("-", ""));
        params.put("oauth_signature_method", "HMAC-SHA1");
        params.put("oauth_timestamp", String.valueOf(System.currentTimeMillis() / 1000));
        params.put("oauth_token", accountClass.getAccessToken());
        params.put("oauth_version", "1.0");

        // 1. Create the parameter string
        String parameterString = createParameterString(params);

        // 2. Create the signature base string
        String signatureBaseString = createSignatureBaseString(httpMethod, baseUrl, parameterString);

        // 3. Generate the signing key
        String consumerSecret = accountClass.getConsumerSecret();
        String tokenSecret = accountClass.getAccessTokenSecret();
        String signingKey = URLEncoder.encode(consumerSecret, StandardCharsets.UTF_8) + "&" +
                URLEncoder.encode(tokenSecret, StandardCharsets.UTF_8);

        // 4. Calculate the signature
        String oauthSignature = calculateSignature(signatureBaseString, signingKey);

        // Add signature to parameters
        params.put("oauth_signature", oauthSignature);

        // Print final parameters
        System.out.println("OAuth Signature: " + oauthSignature);
        System.out.println("Authorization Header: " + createAuthorizationHeader(params));
    }

    private static String createParameterString(Map<String, String> params) throws Exception {
        List<String> encodedParams = new ArrayList<>();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            encodedParams.add(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8) + "=" +
                    URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
        }
        return String.join("&", encodedParams);
    }

    private static String createSignatureBaseString(String httpMethod, String baseUrl, String parameterString) throws Exception {
        return httpMethod.toUpperCase() + "&" +
                URLEncoder.encode(baseUrl, StandardCharsets.UTF_8) + "&" +
                URLEncoder.encode(parameterString, StandardCharsets.UTF_8);
    }

    private static String calculateSignature(String baseString, String key) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA1");
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA1");
        mac.init(secretKey);
        byte[] rawHmac = mac.doFinal(baseString.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(rawHmac);
    }

    private static String createAuthorizationHeader(Map<String, String> params) {
        StringBuilder header = new StringBuilder("OAuth ");
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getKey().startsWith("oauth_")) {
                header.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                        .append("=\"")
                        .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8))
                        .append("\", ");
            }
        }
        return header.substring(0, header.length() - 2); // Remove trailing comma and space
    }
}
