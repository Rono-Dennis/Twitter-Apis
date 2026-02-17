package com.example.twitterapi.NewFrameWork.TwitterSearch;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.Map;

@Service
public class CredentialService {

    private static final String OAUTH_ENDPOINT = "https://api.twitter.com/oauth2/token";

    @Autowired
    private RestTemplate restTemplate;

    public Map<String, String> parseCredentials(Map<String, String> credentials) {
        String accountType = credentials.getOrDefault("accountType", null);

        if (accountType == null) {
            if (credentials.containsKey("bearerToken")) {
                accountType = "premium";
            } else if (credentials.containsKey("password")) {
                accountType = "enterprise";
            } else {
                throw new IllegalArgumentException("Cannot infer account type. Please specify 'premium' or 'enterprise'.");
            }
        }

        if (!"premium".equals(accountType) && !"enterprise".equals(accountType)) {
            throw new IllegalArgumentException("Invalid account type: " + accountType);
        }

        if ("premium".equals(accountType) && !credentials.containsKey("bearerToken")) {
            if (credentials.containsKey("consumerKey") && credentials.containsKey("consumerSecret")) {
                credentials.put("bearerToken", generateBearerToken(
                        credentials.get("consumerKey"), credentials.get("consumerSecret")
                ));
            } else {
                throw new IllegalArgumentException("Missing consumer key/secret for premium account.");
            }
        }

        return credentials;
    }

    private String generateBearerToken(String consumerKey, String consumerSecret) {
        String authHeader = "Basic " + Base64.getEncoder().encodeToString((consumerKey + ":" + consumerSecret).getBytes());
        String body = "grant_type=client_credentials";

        ResponseEntity<Map> response = restTemplate.postForEntity(
                OAUTH_ENDPOINT, body, Map.class, Map.of("Authorization", authHeader)
        );

        if (response.getStatusCode().isError()) {
            throw new RuntimeException("Error generating bearer token: " + response.getBody());
        }

        return response.getBody().get("access_token").toString();
    }

}

