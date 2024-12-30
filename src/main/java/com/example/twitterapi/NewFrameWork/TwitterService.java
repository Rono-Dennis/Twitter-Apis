package com.example.twitterapi.NewFrameWork;

import com.example.twitterapi.FinalFramework.SearchTweetService;
import com.example.twitterapi.TwitterApiApplication;
import com.example.twitterapi.FinalFramework.model.AccountClass;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@Service
public class TwitterService {
    private  final SearchTweetService searchTweetService;
    Logger logger=Logger.getLogger(TwitterService.class.getName());
    private final RestTemplate restTemplate = new RestTemplate();

    public TwitterService(SearchTweetService searchTweetService) {
        this.searchTweetService = searchTweetService;
    }

    // Fetch current rules
    public Map<String, Object> getRules() {
        String url = "https://api.twitter.com/2/tweets/search/stream/rules";
        HttpHeaders headers = createHeaders();
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            return response.getBody();
        } else {
            throw new RuntimeException("Failed to fetch rules: " + response.getStatusCode());
        }
    }

    // Delete existing rules
    public void deleteRules(Map<String, Object> rules) {
        if (rules == null || !rules.containsKey("data")) {
            return;
        }

        String url = "https://api.twitter.com/2/tweets/search/stream/rules";
        HttpHeaders headers = createHeaders();

        var ids = ((List<Map<String, Object>>) rules.get("data")).stream()
                .map(rule -> rule.get("id").toString())
                .toList();

        Map<String, Object> payload = Map.of("delete", Map.of("ids", ids));
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);

        if (response.getStatusCode() != HttpStatus.OK) {
            throw new RuntimeException("Failed to delete rules: " + response.getStatusCode());
        }
    }

    // Set new rules
    public void setRules() {
        String url = "https://api.twitter.com/2/tweets/search/stream/rules";
        HttpHeaders headers = createHeaders();

        var rules = List.of(
                Map.of("value", "dog has:images", "tag", "dog pictures"),
                Map.of("value", "cat has:images -grumpy", "tag", "cat pictures")
        );

        Map<String, Object> payload = Map.of("add", rules);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);

        if (response.getStatusCode() != HttpStatus.CREATED) {
            throw new RuntimeException("Failed to set rules: " + response.getStatusCode());
        }
    }

    // Stream data
    public void streamTweets() {

        logger.info("in stream");
        String url = "https://api.twitter.com/2/tweets/search/stream";
        HttpHeaders headers = createHeaders();
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            System.out.println(response.getBody());
        } else {
            throw new RuntimeException("Failed to stream tweets: " + response.getStatusCode());
        }
    }

    // Helper to create headers
    private HttpHeaders createHeaders() {
        AccountClass accountClass=searchTweetService.MapAccountCredentialsToClass(TwitterApiApplication.AMKENYAN);
        HttpHeaders headers = new HttpHeaders();
        //@Value("${twitter.bearer.token}")
        String bearerToken = accountClass.getBearerToken();
        headers.set("Authorization", "Bearer " + bearerToken);
        headers.set("User-Agent", "v2FilteredStreamJava");
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }
}

