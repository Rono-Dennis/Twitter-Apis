package com.example.twitterapi.FinalFramework;

import com.example.twitterapi.FinalFramework.model.AccountClass;
import com.example.twitterapi.TwitterApiApplication;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.model.OAuth1AccessToken;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.apis.TwitterApi;
import com.github.scribejava.core.oauth.OAuth10aService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Random;
@Service
public class TweetService {
    private static final Logger log = LoggerFactory.getLogger(TweetService.class);
    private final RestTemplate rest = new RestTemplate();
    private final Random rnd = new Random();

    private  final SearchTweetService searchTweetService;

    public TweetService(SearchTweetService searchTweetService) {
        this.searchTweetService = searchTweetService;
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
            ResponseEntity<String> resp = rest.exchange(url, HttpMethod.GET,
                    new HttpEntity<>(h), String.class);
            return resp.getBody();
        } catch (HttpClientErrorException e) {
            log.error("Search failed: {}", e.getResponseBodyAsString());
            throw e;
        }
    }

    // 2. REPLY + LIKE (FREE)
    private String post(String endpoint, String jsonBody,
                        String ck, String cs, String at, String ats) {
        OAuth10aService service = new ServiceBuilder(ck).apiSecret(cs)
                .build(TwitterApi.instance());
        OAuth1AccessToken token = new OAuth1AccessToken(at, ats);

        OAuthRequest req = new OAuthRequest(Verb.POST, endpoint);
        req.setPayload(jsonBody);
        service.signRequest(token, req);

        HttpHeaders h = new HttpHeaders();
        req.getHeaders().forEach(h::add);
        h.setContentType(MediaType.APPLICATION_JSON);

        try {
            ResponseEntity<String> r = rest.exchange(endpoint, HttpMethod.POST,
                    new HttpEntity<>(jsonBody, h), String.class);
            return r.getBody();
        } catch (HttpClientErrorException e) {
            log.error("POST failed: {}", e.getResponseBodyAsString());
            throw e;
        }
    }

    // 3. MAIN METHOD – ONE CALL
    public void replyTo(String username, String niceWord, String replier) throws JsonProcessingException {
        com.example.twitterapi.FinalFramework.model.AccountClass accountClass = creds(replier);

        // Step 1: Find latest original tweet
        String json = search(accountClass.getBearerToken(), "from:" + username + " -is:retweet -is:reply");
        JsonNode tweet = new ObjectMapper().readTree(json)
                .path("data").get(0);

        if (tweet == null) {
            log.warn("No tweet found for @{}", username);
            return;
        }

        String id   = tweet.get("id").asText();
        String text = tweet.get("text").asText();
        String url  = "https://x.com/" + username + "/status/" + id;

        log.info("Found → {} {}", id, url);

        // Step 2: Human delay (5–12 sec)
        try { Thread.sleep(5000 + rnd.nextInt(7000)); }
        catch (InterruptedException ignored) {}

        // Step 3: Like first (50% chance)
        if (rnd.nextBoolean()) {
            String likeBody = "{\"tweet_id\":\"" + id + "\"}";
            post("https://api.x.com/2/users/" + "1871284409481269597" + "/likes",
                    likeBody, accountClass.getConsumerKey(), accountClass.getConsumerSecret(), accountClass.getAccessToken(), accountClass.getAccessTokenSecret());
            log.info("Liked {}", id);
        }

        // Step 4: Smart reply
        String[] replies = {
                "@" + username + " " + niceWord + "! Love this.",
                "@" + username + " " + niceWord + " — totally agree!",
                "@" + username + " " + niceWord + ". Spot on!",
                "@" + username + " " + niceWord + " → \"" + text.substring(0,
                        Math.min(40, text.length())) + "...\""
        };
        String reply = replies[rnd.nextInt(replies.length)];

        String body = "{\"text\":\"" + reply.replace("\"", "\\\"") +
                "\",\"reply\":{\"in_reply_to_tweet_id\":\"" + id + "\"}}";

        String resp = post("https://api.x.com/2/tweets", body,
                accountClass.getConsumerKey(), accountClass.getConsumerSecret(), accountClass.getAccessToken(), accountClass.getAccessTokenSecret());

        log.info("Replied → {}", reply);
        log.info("Tweet URL → {}", url);
        log.info("Tweet Response → {}", resp);
    }

    // 5. ONE PLACE FOR ALL SECRETS
    private AccountClass creds(String replier) {
        return searchTweetService.MapAccountCredentialsToClass(replier);
    }

    // 6. RUN IT
    /*public static void main(String[] args) throws JsonProcessingException {
        replyTo("teenairobian", "Brilliant",TwitterApiApplication.TUJI_MAN);
    }*/
}
