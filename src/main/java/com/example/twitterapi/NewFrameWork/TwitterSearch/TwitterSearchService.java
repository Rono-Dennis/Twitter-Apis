package com.example.twitterapi.NewFrameWork.TwitterSearch;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class TwitterSearchService {

    private final LoadCredentialService loadCredentialService;
    private final RestTemplate restTemplate;

    public TwitterSearchService(LoadCredentialService loadCredentialService, RestTemplate restTemplate) {
        this.loadCredentialService = loadCredentialService;
        this.restTemplate = restTemplate;
    }

    public String searchTweets(String query) {
        // Load credentials
        Map<String, String> credentials = loadCredentialService.loadCredentials(true);

        String bearerToken = credentials.get("bearerToken");
        if (bearerToken == null) {
            throw new IllegalStateException("Bearer token not available.");
        }

        // Twitter API endpoint
        String searchUrl = "https://api.twitter.com/2/tweets/search/recent?query=" + query;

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
}

