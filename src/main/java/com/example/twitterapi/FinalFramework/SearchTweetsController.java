package com.example.twitterapi.FinalFramework;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api")
public class SearchTweetsController {
    private final SearchTweetService searchTweetService;

    public SearchTweetsController(SearchTweetService searchTweetService) {
        this.searchTweetService = searchTweetService;
    }

    @GetMapping("/twitter/search")
    public String searchTweets(
            @RequestParam String account,
            @RequestParam String query) {
        return searchTweetService.searchTweets(account, query);
    }

}
