package com.example.twitterapi.NewFrameWork.TwitterSearch;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class TwitterControllerSearch {

    private final LoadCredentialService loadCredentialService;
    private final TwitterSearchService twitterSearchService;

    public TwitterControllerSearch(LoadCredentialService loadCredentialService, TwitterSearchService twitterSearchService) {
        this.loadCredentialService = loadCredentialService;
        this.twitterSearchService = twitterSearchService;
    }

    @GetMapping(" /twitter/search")
    public String searchTweets(@RequestParam String query) {
        return twitterSearchService.searchTweets(query);
    }

    @GetMapping("/api/twitter/token")
    public Map<String, String> getBearerToken() {
        Map<String, String> credentials = loadCredentialService.loadCredentials(true);
        return Map.of("bearerToken", credentials.get("bearerToken"));
    }
}

