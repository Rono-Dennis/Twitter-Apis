package com.example.twitterapi.FinalFramework;

import com.example.twitterapi.NewFrameWork.TwitterSearch.TwitterConfig;
import com.example.twitterapi.FinalFramework.model.AccountClass;
import com.example.twitterapi.FinalFramework.model.Variables;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.scribejava.apis.TwitterApi;
import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.model.OAuth1AccessToken;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.core.oauth.OAuth10aService;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

@Service
public class SearchTweetService {
    //Logger logger = Logger.getLogger(SearchTweetService.class.getName());
    private static final Logger logger = LoggerFactory.getLogger(SearchTweetService.class);
    private final RestTemplate restTemplate;
    private final TwitterConfig twitterConfig;

    public SearchTweetService(RestTemplate restTemplate, TwitterConfig twitterConfig) {
        this.restTemplate = restTemplate;
        this.twitterConfig = twitterConfig;
    }

    // 1. SEARCH: Find latest tweet (FREE)
    private String search(String bearer, String query) {
        String url = "https://api.x.com/2/tweets/search/recent" +
                "?query=" + query +
                "&tweet.fields=created_at&max_results=10";

        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(bearer);
        h.set("User-Agent", "v2RecentSearchJava");

        try {
            ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.GET,
                    new HttpEntity<>(h), String.class);
            return resp.getBody();
        } catch (HttpClientErrorException e) {
            logger.error("Search failed: {}", e.getResponseBodyAsString());
            throw e;
        }
    }

    public String searchTweets(String account, String query) {

        Map<String, String> credentials = getAccountCredentials(account);
        String bearerToken = credentials.get("bearer-token");

        if (bearerToken == null) {
            throw new IllegalStateException("Bearer token not available.");
        }

        // Example: Use bearerToken in a curl-like request
        String endpoint = credentials.get("endpoint");
        String searchUrl = String.format("%s/recent?query=%s", endpoint, query);
        logger.info("url "+searchUrl);
        logger.info("bearerToken "+bearerToken);

        // Set up headers
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.set("Authorization", "Bearer " + bearerToken);

        org.springframework.http.HttpEntity<Void> requestEntity = new org.springframework.http.HttpEntity<>(headers);

        // Make the API call
        org.springframework.http.ResponseEntity<String> response = restTemplate.exchange(
                searchUrl,
                org.springframework.http.HttpMethod.GET,
                requestEntity,
                String.class
        );

        return response.getBody();
    }

    public Map<String, String> getAccountCredentials(String accountName) {
        return twitterConfig.getAccountConfig(accountName);
    }

    public AccountClass MapAccountCredentialsToClass(String accountName) {
        Map<String, String> stringStringMap= twitterConfig.getAccountConfig(accountName);
        AccountClass accountClass=new AccountClass();
        accountClass.setAccountType(stringStringMap.get("account-type"));
        accountClass.setBearerToken(stringStringMap.get("bearer-token"));
        accountClass.setConsumerKey(stringStringMap.get("consumer-key"));
        accountClass.setConsumerSecret(stringStringMap.get("consumer-secret"));
        accountClass.setAccessToken(stringStringMap.get("access_token"));
        accountClass.setAccessTokenSecret(stringStringMap.get("Access_Token_Secret"));
        return accountClass;
    }

    public static void main(String[] args) {
        Account account =new Account();
        account.setName("my name");
        System.out.println("name is "+account.getName());
    }

    public void commentLastTweet(String account) {
        String username = "teenairobian";
        String replyText = "Instant Follow back";
        replyToLatestTweet(account, username, replyText);
    }

    // Comment on tweet using OAuth 1.0a
    public String commentOnTweet(String account, String tweetId, String commentText) {
        logger.info("we are here:");
        logger.info("tweetId:"+tweetId);
        Map<String, String> credentials = getAccountCredentials(account);
        String consumerKey = credentials.get("consumer-key");
        logger.info("consumerKey: "+consumerKey);
        String consumerSecret = credentials.get("consumer-secret");
        logger.info("consumerSecret: "+consumerSecret);
        String accessToken = credentials.get("access-token");
        logger.info("accessToken: "+accessToken);
        String accessTokenSecret = credentials.get("access-token-secret");
        logger.info("accessTokenSecret: "+accessTokenSecret);

        if (consumerKey == null || consumerSecret == null || accessToken == null || accessTokenSecret == null) {
            logger.error("OAuth 1.0a credentials missing for account: {}", account);
            throw new IllegalStateException("OAuth 1.0a credentials missing.");
        }

        String endpoint = "https://api.x.com/2/tweets";
        String requestBody = String.format(
                "{\"text\": \"%s\", \"reply\": {\"in_reply_to_tweet_id\": \"%s\"}}",
                commentText.replace("\"", "\\\""), tweetId
        );
        logger.info("Comment request body: {}", requestBody);

        try {
            // Set up OAuth 1.0a service
            OAuth10aService service = new ServiceBuilder(consumerKey)
                    .apiSecret(consumerSecret)
                    .build(TwitterApi.instance());
            OAuth1AccessToken oAuthAccessToken = new OAuth1AccessToken(accessToken, accessTokenSecret);

            // Create and sign OAuth request
            OAuthRequest request = new OAuthRequest(Verb.POST, endpoint);
            request.setPayload(requestBody);
            request.addHeader("Content-Type", "application/json");
            service.signRequest(oAuthAccessToken, request);

            // Execute request using RestTemplate
            //HttpHeaders headers = new HttpHeaders();
            //headers.addAll(request.getHeaders()); // Add OAuth headers
            //headers.setContentType(MediaType.APPLICATION_JSON);

            // Create HttpHeaders and add OAuth headers manually
            HttpHeaders headers = new HttpHeaders();
            for (Map.Entry<String, String> header : request.getHeaders().entrySet()) {
                headers.add(header.getKey(), header.getValue());
            }
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.exchange(
                    endpoint,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            logger.info("Successfully posted comment to tweet {}: {}", tweetId, response.getBody());
            return response.getBody();
        } catch (HttpClientErrorException e) {
            logger.error("Error posting comment to tweet {}: {}", tweetId, e.getResponseBodyAsString());
            throw new RuntimeException("Failed to post comment: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Error signing OAuth request for tweet {}: {}", tweetId, e.getMessage(), e);
            throw new RuntimeException("Failed to post comment", e);
        }
    }

    public String commentOnTweetOauth20ApplicationOnly(String account, String tweetId, String commentText) {
        // Load credentials (same as your search method)
        Map<String, String> credentials = getAccountCredentials(account);
        String bearerToken = credentials.get("bearer-token");

        if (bearerToken == null) {
            throw new IllegalStateException("Bearer token not available.");
        }

        // API endpoint for posting tweets
        String endpoint = "https://api.x.com/2/tweets"; // Adjust if your credentials provide a different endpoint

        // Set up headers
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.set("Authorization", "Bearer " + bearerToken);
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);

        // Create request body for the comment (reply)
        String requestBody = String.format(
                "{\"text\": \"%s\", \"reply\": {\"in_reply_to_tweet_id\": \"%s\"}}",
                commentText.replace("\"", "\\\""), // Escape quotes in comment text
                tweetId
        );

        logger.info("Comment request body: " + requestBody);
        logger.info("Endpoint: " + endpoint);

        // Set up the request entity
        org.springframework.http.HttpEntity<String> requestEntity =
                new org.springframework.http.HttpEntity<>(requestBody, headers);

        try {
            // Make the API call
            org.springframework.http.ResponseEntity<String> response = restTemplate.exchange(
                    endpoint,
                    org.springframework.http.HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            return response.getBody();
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            logger.error("Error posting comment: " + e.getMessage());
            throw new RuntimeException("Failed to post comment: " + e.getResponseBodyAsString(), e);
        }
    }

    public String getUserIdByUsername(String account, String username) {
        Map<String, String> credentials = getAccountCredentials(account);
        String bearerToken = credentials.get("bearer-token");

        if (bearerToken == null) {
            logger.error("Bearer token not available for account: {}", account);
            throw new IllegalStateException("Bearer token not available.");
        }

        String endpoint = "https://api.x.com/2/users/by/username/" + username;
        logger.info("Fetching user ID for username: {}, URL: {}", username, endpoint);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + bearerToken);

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    endpoint,
                    HttpMethod.GET,
                    requestEntity,
                    String.class
            );
            logger.debug("User ID response: {}", response.getBody());

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.getBody());
            JsonNode data = root.path("data");

            if (data.has("id")) {
                String userId = data.path("id").asText();
                logger.info("User ID for @{}: {}", username, userId);
                return userId;
            } else {
                logger.warn("No user ID found for username: {}", username);
                throw new IllegalStateException("User not found: " + username);
            }
        } catch (HttpClientErrorException e) {
            logger.error("Error fetching user ID for {}: {}", username, e.getResponseBodyAsString());
            throw new RuntimeException("Failed to fetch user ID: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Error parsing user ID response for {}: {}", username, e.getMessage(), e);
            throw new RuntimeException("Failed to parse user ID", e);
        }
    }

    public String getLatestTweetId(String account, String username) {
        // Step 1: Get user ID
        String userId =getUserIdByUsername(account, username);

        // Step 2: Fetch user's recent tweets
        Map<String, String> credentials = getAccountCredentials(account);
        String bearerToken = credentials.get("bearer-token");

        if (bearerToken == null) {
            logger.error("Bearer token not available for account: {}", account);
            throw new IllegalStateException("Bearer token not available.");
        }

        String timelineUrl = String.format("https://api.x.com/2/users/%s/tweets?max_results=5&tweet.fields=created_at", userId);
        logger.info("Fetching latest tweet for user ID: {}, URL: {}", userId, timelineUrl);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + bearerToken);

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    timelineUrl,
                    HttpMethod.GET,
                    requestEntity,
                    String.class
            );
            logger.debug("Timeline response: {}", response.getBody());

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.getBody());
            JsonNode data = root.path("data");

            if (data.isArray() && data.size() > 0) {
                JsonNode latestTweet = data.get(0);
                String tweetId = latestTweet.path("id").asText();
                // Construct tweet URL
                String tweetUrl = String.format("https://x.com/%s/status/%s", username, tweetId);
                logger.info("Latest tweet ID for @{}: {}", username, tweetId);
                logger.info("Latest tweet URL for @{}: {}", username, tweetUrl);
                return tweetId; // Return tweetId for commenting
            }
            else {
                logger.warn("No recent tweets found for user: {}", username);
                throw new IllegalStateException("No recent tweets found for user: " + username);
            }
        } catch (HttpClientErrorException e) {
            logger.error("Error fetching tweets for user {}: {}", username, e.getResponseBodyAsString());
            throw new RuntimeException("Failed to fetch tweets: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Error parsing tweet response for user {}: {}", username, e.getMessage(), e);
            throw new RuntimeException("Failed to parse tweet ID", e);
        }
    }

    // Add this method to your class
    public String getLatestTweetIdOld(String account, String username) {
        // Reuse your search logic
        String query = String.format("from:%s", username);
        String searchResponse = searchTweets(account, query);

        if (searchResponse == null || searchResponse.isEmpty()) {
            throw new IllegalStateException("No search response received.");
        }

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(searchResponse);
            JsonNode data = root.path("data");

            if (data.isArray() && data.size() > 0) {
                // Get the first (most recent) tweet's ID
                JsonNode latestTweet = data.get(0);
                String tweetId = latestTweet.path("id").asText();
                logger.info("Latest tweet ID for @{}: {}", username, tweetId);
                return tweetId;
            } else {
                throw new IllegalStateException("No recent tweets found for user: " + username);
            }
        } catch (Exception e) {
            logger.error("Error parsing search response: " + e.getMessage());
            throw new RuntimeException("Failed to parse tweet ID: " + e.getMessage(), e);
        }
    }

    // Example usage in your main method or service
    public void replyToLatestTweet(String account, String username, String replyText) {
        try {
            // Step 1: Get the latest tweet ID
            String latestTweetId = getLatestTweetId(account, username);

            // Step 2: Post the reply
            String response = commentOnTweet(account, latestTweetId, replyText);
            logger.info("Successfully replied to tweet {}: {}", latestTweetId, response);
        } catch (Exception e) {
            logger.error("Failed to reply to latest tweet: " + e.getMessage());
            throw new RuntimeException("Reply failed", e);
        }
    }

    public static class Account {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    public Variables mapVariablesToClass(String accountName) {
        Map<String, String> stringStringMap= twitterConfig.getAccountConfig(accountName);
        Variables variables=new Variables();
        variables.setUserId(stringStringMap.get("user_id"));
        variables.setTwitterId(stringStringMap.get("twitter_id"));
        return variables;
    }

    /*      variables:
        user_id: "1871635296359440385"
        twitter_id: "1871284409481269597"*/

    private void sendErrorResponse(HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        out.flush();
    }
}
