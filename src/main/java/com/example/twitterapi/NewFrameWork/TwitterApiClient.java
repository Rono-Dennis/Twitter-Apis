package com.example.twitterapi.NewFrameWork;

import com.example.twitterapi.FinalFramework.SearchTweetService;
import com.example.twitterapi.TwitterApiApplication;
import com.example.twitterapi.FinalFramework.model.AccountClass;
import com.example.twitterapi.FinalFramework.model.Variables;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TwitterApiClient {
    private  final SearchTweetService searchTweetService;
    public TwitterApiClient(SearchTweetService searchTweetService) {
        this.searchTweetService = searchTweetService;
    }

    AccountClass accountClass=new AccountClass();
    Variables variables=new Variables();
    Logger logger=Logger.getLogger(TwitterApiClient.class.getName());

    public  void mainn(String[] args) throws Exception {
        accountClass=searchTweetService.MapAccountCredentialsToClass(TwitterApiApplication.AMKENYAN);
        String consumerKey = accountClass.getConsumerKey(); // API Key
        String consumerSecret = accountClass.getConsumerSecret(); // API Key Secret
        String accessToken = accountClass.getAccessToken(); // Access Token
        String accessTokenSecret = accountClass.getAccessTokenSecret(); // Access Token Secret
        String url = "https://api.twitter.com/1.1/statuses/update.json";

        // Build the authorization header
        String authHeader = TwitterAuthHeader.buildAuthHeader(
                "POST", url, consumerKey, consumerSecret, accessToken, accessTokenSecret, new HashMap<>()
        );

        // Add headers
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        headers.set("Content-Type", "application/x-www-form-urlencoded");

        // Send request
        RestTemplate restTemplate = new RestTemplate();
        String body = "status=Hello%20Ladies%20%2b%20Gentlemen%2c%20a%20signed%20OAuth%20request%21";
        RequestEntity<String> request = new RequestEntity<>(body, headers, HttpMethod.POST, URI.create(url));

        ResponseEntity<String> response = restTemplate.exchange(request, String.class);
        System.out.println("Response: " + response.getBody());
    }


    public static class TwitterApiExample {
        private  final SearchTweetService searchTweetService;

        public TwitterApiExample(SearchTweetService searchTweetService) {
            this.searchTweetService = searchTweetService;
        }

        public static void main(String[] args) {
            //getTweets()
    }
    private void getTweets(){
        AccountClass accountClass=searchTweetService.MapAccountCredentialsToClass(TwitterApiApplication.AMKENYAN);
        Variables variables1=searchTweetService.mapVariablesToClass(TwitterApiApplication.VARIABLES);
        // Set headers
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer "+accountClass.getBearerToken());
        headers.set("Content-Type", "application/json");

        // Twitter API URL with 'ids' query parameter
        String url = "https://api.twitter.com/2/tweets?ids="+variables1.getTwitterId();

        // Create the RestTemplate
        RestTemplate restTemplate = new RestTemplate();

        // Build the request
        RequestEntity<Void> request = new RequestEntity<>(headers, HttpMethod.GET, URI.create(url));

        // Send the request and print the response
        try {
            ResponseEntity<String> response = restTemplate.exchange(request, String.class);
            System.out.println("Response: " + response.getBody());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    }

    public static class TwitterApiWithHttpURLConnection {
        private  final SearchTweetService searchTweetService;
        static Logger logger = Logger.getLogger(TwitterApiWithHttpURLConnection.class.getName());

        public TwitterApiWithHttpURLConnection(SearchTweetService searchTweetService) {
            this.searchTweetService = searchTweetService;
        }

        public static void main(String[] args) {

        }

        private void loginX(){
            AccountClass accountClass=searchTweetService.MapAccountCredentialsToClass(TwitterApiApplication.AMKENYAN);
            String consumerKey = accountClass.getConsumerKey(); // API Key
            String consumerSecret = accountClass.getConsumerSecret(); // API Key Secret
            String accessToken = accountClass.getAccessToken(); // Access Token
            String accessTokenSecret = accountClass.getAccessTokenSecret(); // Access Token Secret
            String tweet = "Hello, Twitter API using HttpURLConnection!";
            String url = "https://api.twitter.com/1.1/statuses/update.json";

            try {
                // Build the OAuth authorization header
                String authHeader = TwitterAuthHeader.buildAuthHeader(
                        "POST", url, consumerKey, consumerSecret, accessToken, accessTokenSecret, new HashMap<>()
                );
                logger.info("authHeader "+authHeader);

                // Open HTTP connection
                URL endpoint = new URL(url);
                HttpURLConnection connection = (HttpURLConnection) endpoint.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Authorization", authHeader);
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                connection.setDoOutput(true);

                // Write the request body
                String body = "status=" + java.net.URLEncoder.encode(tweet, "UTF-8");
                try (OutputStream os = connection.getOutputStream()) {
                    os.write(body.getBytes(StandardCharsets.UTF_8));
                }

                // Get response
                int responseCode = connection.getResponseCode();
                if (responseCode == 200) {
                    System.out.println("Tweet posted successfully!");
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                        StringBuilder response = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) {
                            response.append(line);
                        }
                        System.out.println("Response Body: " + response.toString());
                    }
                } else {
                    System.err.println("Failed to post tweet. Response Code: " + responseCode);
                    System.err.println("Response Message: " + connection.getResponseMessage());
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(connection.getErrorStream()))) {
                        StringBuilder errorResponse = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) {
                            errorResponse.append(line);
                        }
                        System.err.println("Error Response Body: " + errorResponse.toString());
                    }
                }
                connection.disconnect();
            } catch (Exception e) {
                logger.log(Level.SEVERE, "An error occurred while making the API request", e);
            }
        }
    }

}

