package com.example.twitterapi.FinalFramework;

import com.example.twitterapi.TwitterApiApplication;
import com.example.twitterapi.FinalFramework.model.AccountClass;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.logging.Logger;

@Service
public class TwitterOAuthRequest {

    private  final SearchTweetService searchTweetService;
    static Logger logger = Logger.getLogger(TwitterOAuthRequest.class.getName());

    public TwitterOAuthRequest(SearchTweetService searchTweetService) {
        this.searchTweetService = searchTweetService;
    }

    public static void main(String[] args) {

    }

    private void OauthRetweet(){
        AccountClass accountClass=searchTweetService.MapAccountCredentialsToClass(TwitterApiApplication.AMKENYAN);
        Map<String, String> credentials = searchTweetService.getAccountCredentials(TwitterApiApplication.AMKENYAN);
        Map<String, String> variables = searchTweetService.getAccountCredentials(TwitterApiApplication.VARIABLES);
        try {
            // API endpoint
            String httpMethod = "POST";
            String baseUrl = "https://api.twitter.com/2/tweets"; // Replace with your endpoint

            // Parameters for the request
            Map<String, String> params = new TreeMap<>();
            params.put("status", "Hello Ladies + Gentlemen, a signed OAuth request!");

            // Add OAuth parameters
            params.put("oauth_consumer_key", accountClass.getConsumerKey());
            params.put("oauth_nonce", UUID.randomUUID().toString().replaceAll("-", ""));
            params.put("oauth_signature_method", "HMAC-SHA1");
            params.put("oauth_timestamp", String.valueOf(System.currentTimeMillis() / 1000));
            params.put("oauth_token", accountClass.getAccessToken());
            params.put("oauth_version", "1.0");

            // Generate the OAuth signature
            String signatureBaseString = generateSignatureBaseString(httpMethod, baseUrl, params);
            String signingKey = URLEncoder.encode(accountClass.getConsumerSecret(), StandardCharsets.UTF_8) + "&" +
            URLEncoder.encode(accountClass.getAccessTokenSecret(), StandardCharsets.UTF_8);
            String oauthSignature = calculateHMACSHA1(signatureBaseString, signingKey);

            logger.info("oauth_signature "+ oauthSignature);
            // Add the signature to the parameters
            params.put("oauth_signature", oauthSignature);

            // Build the Authorization header
            String authorizationHeader = buildAuthorizationHeader(params);

            // Send the request (use your HTTP client, e.g., HttpClient, OkHttp, etc.)
            System.out.println("Authorization Header: " + authorizationHeader);

            // Example using Java's HttpURLConnection (for simplicity)
            sendPostRequest(baseUrl, authorizationHeader, "status=Hello Ladies + Gentlemen, a signed OAuth request!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String generateSignatureBaseString(String httpMethod, String baseUrl, Map<String, String> params) throws Exception {
        StringBuilder paramString = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            paramString.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                    .append("=")
                    .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8))
                    .append("&");
        }
        // Remove the trailing '&'
        paramString.deleteCharAt(paramString.length() - 1);

        return httpMethod.toUpperCase() + "&" +
                URLEncoder.encode(baseUrl, StandardCharsets.UTF_8) + "&" +
                URLEncoder.encode(paramString.toString(), StandardCharsets.UTF_8);
    }

    private static String calculateHMACSHA1(String data, String key) throws Exception {
        SecretKeySpec signingKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA1");
        Mac mac = Mac.getInstance("HmacSHA1");
        mac.init(signingKey);
        byte[] rawHmac = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(rawHmac);
    }

    private static String buildAuthorizationHeader(Map<String, String> params) {
        StringBuilder header = new StringBuilder("OAuth ");
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getKey().startsWith("oauth_")) {
                header.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                        .append("=\"")
                        .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8))
                        .append("\", ");
            }
        }
        // Remove the trailing ', '
        header.delete(header.length() - 2, header.length());
        return header.toString();
    }

    private static void sendPostRequest(String url, String authorizationHeader, String body) {
        try {
            java.net.URL endpoint = new java.net.URL(url);
            java.net.HttpURLConnection connection = (java.net.HttpURLConnection) endpoint.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Authorization", authorizationHeader);
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            connection.setDoOutput(true);

            try (java.io.OutputStream os = connection.getOutputStream()) {
                byte[] input = body.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = connection.getResponseCode();
            System.out.println("Response Code: " + responseCode);

            try (java.io.BufferedReader br = new java.io.BufferedReader(
                    new java.io.InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
                System.out.println("Response: " + response.toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

