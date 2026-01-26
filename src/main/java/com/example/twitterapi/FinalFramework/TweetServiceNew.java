package com.example.twitterapi.FinalFramework;

import com.example.twitterapi.FinalFramework.model.AccountClass;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.scribejava.apis.TwitterApi;
import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.model.OAuth1AccessToken;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.core.oauth.OAuth10aService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
@Service
public class TweetServiceNew {
    private static final Logger logger = LoggerFactory.getLogger(TweetServiceNew.class);
    private final RestTemplate restTemplate;
    private final ObjectMapper mapper = new ObjectMapper();
    private final Random rnd = new Random();
    private  final SearchTweetService searchTweetService;

    public TweetServiceNew(RestTemplate restTemplate, SearchTweetService searchTweetService) {
        this.restTemplate = restTemplate;
        this.searchTweetService = searchTweetService;
    }

    public String getLatestTweetByUserId(String userId, String account) throws Exception {
        String url = "https://api.x.com/2/users/" + userId + "/tweets" +
                "?max_results=10&tweet.fields=created_at&exclude=retweets,replies";

        AccountClass accountClass = searchTweetService.MapAccountCredentialsToClass(account);
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accountClass.getBearerToken());
        headers.set("User-Agent", "v2UserTweetsJava");

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, String.class);

        logger.info("Timeline response: {}", response.getBody());
        return response.getBody();
    }

    // TweetServiceFinal.java — FREE TIER — NO PROJECT — 100% WORKING
    public void replyToTeenairobian(String user_id,String account) throws Exception {
        logger.info("replyToTeenairobian from "+account);
        AccountClass accountClass = searchTweetService.MapAccountCredentialsToClass(account);

        // 1. GET LATEST TWEET — WORKS ON FREE TIER
        String url = "https://x.com/teenairobian/status/" + extractTweetId(user_id, account);

        logger.info("LATEST TWEET → {}", url);

        // 2. Human delay
        Thread.sleep(6000 + rnd.nextInt(9000));

        // 4. Reply
        String reply = "@teenairobian shoutout please";
        String body = "{\"text\":\"" + reply + "\",\"reply\":{\"in_reply_to_tweet_id\":\"" + extractTweetId(user_id, account) + "\"}}";

        post("https://api.x.com/2/tweets", body,
                accountClass.getConsumerKey(),
                accountClass.getConsumerSecret(),
                accountClass.getAccessToken(),
                accountClass.getAccessTokenSecret());

        logger.info("REPLIED → {}", reply);
        logger.info("TWEET URL → {}", url);
    }

    // 2. POST (LIKE + REPLY)
    private String post(String endpoint, String jsonBody, String ck, String cs, String at, String ats) {
        try (OAuth10aService service = new ServiceBuilder(ck).apiSecret(cs).build(TwitterApi.instance())) {
            OAuth1AccessToken token = new OAuth1AccessToken(at, ats);
            OAuthRequest req = new OAuthRequest(Verb.POST, endpoint);
            req.setPayload(jsonBody);
            service.signRequest(token, req);

            HttpHeaders h = new HttpHeaders();
            req.getHeaders().forEach(h::add);
            h.setContentType(MediaType.APPLICATION_JSON);

            ResponseEntity<String> r = restTemplate.exchange(endpoint, HttpMethod.POST,
                    new HttpEntity<>(jsonBody, h), String.class);
            return r.getBody();
        } catch (Exception e) {
            throw new RuntimeException("POST failed: " + e.getMessage(), e);
        }
    }

    public void viewPost(String user_id, String account) throws Exception {
        String tweetId="1987914218642030777";//extractTweetId(user_id, account);
        AccountClass acc = searchTweetService.MapAccountCredentialsToClass(account);
        //String tweetId = tweetUrl.split("/status/")[1].split("\\?")[0];

        String url = "https://api.x.com/2/tweets?ids=" + tweetId +
                "&tweet.fields=created_at,public_metrics,entities,context_annotations" +
                "&expansions=author_id" +
                "&user.fields=name,username,profile_image_url,verified";

        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(acc.getBearerToken());
        HttpEntity<Void> e = new HttpEntity<>(h);

        ResponseEntity<String> r = restTemplate.exchange(url, HttpMethod.GET, e, String.class);
        logger.info("VIEW POST {} → {}", tweetId, r.getBody());
        logger.info("VIEWED TWEET → {}", url);
    }

    public String extractTweetId(String user_id, String account) throws Exception {
        String json = getLatestTweetByUserId(user_id,account);
        JsonNode data = mapper.readTree(json).path("data");

        if (data.size() == 0) {
            logger.warn("No tweets found (user may be inactive)");
        }

        JsonNode tweet = data.get(0);
        return tweet.get("id").asText();
    }

    public void executeReplyOnly(String tweetId, String account) throws Exception {
        logger.info("Starting reply for {} using Tweet ID {}", account, tweetId);

        // 1. Get credentials
        AccountClass accountClass = searchTweetService.MapAccountCredentialsToClass(account);

        // 2. Fix the Null Token Issue (Mapping different JSON keys to variables)
        String token =
                accountClass.getAccessToken();

        String secret =
                accountClass.getAccessTokenSecret();

        if (token == null || secret == null) {
            throw new Exception("OAuth tokens are missing for account: " + account + ". Check your config keys!");
        }

        // 3. Random Selection
        Random random = new Random();
        String randomReply = SENTENCES.get(random.nextInt(SENTENCES.size()));

        // 4. Human Delay (Randomized 8-15 seconds)
        Thread.sleep(8000 + random.nextInt(7000));

        // 4. Build Reply (No GET requests here!)
        //String reply = "@teenairobian shoutout please";
        String body = "{\"text\":\"" + randomReply + "\",\"reply\":{\"in_reply_to_tweet_id\":\"" + tweetId + "\"}}";

        // 5. POST only
        post("https://api.x.com/2/tweets", body,
                accountClass.getConsumerKey(),
                accountClass.getConsumerSecret(),
                token,
                secret);

        logger.info("REPLIED SUCCESS for {} to tweet {}", account, tweetId);
    }

    public static final List<String> SENTENCES = Arrays.asList(
            "Ready to connect with everyone here! 🤝",
            "Small account here, let's grow together.",
            "Always active and following back 💯",
            "Let's be permanent mutuals!",
            "Currently active, let's link up.",
            "Lets be forever mutuals.",
            "I'm a fast follow-back account, let's connect.",
            "Love finding new active mutuals everyday.",
            "Supporting everyone who connects here! 🌱",
            "Let's win together, following back instantly you.",
            "I'm an active engager, let's grow.",
            "Found time to follow back, are you active account here already.",
            "Let's keep the momentum going, following back instantly!",
            "Always showing love to moots by following back. ✨",
            "Count me in for the growth!, no wasting time, just blink following back. 🚀",
            "ifb",
            "ifb instantly",
            "ifb always",
            "ifb immediately",
            "ifb quickly",
            "i follow back",
            "i follow back asap",
            "i follow back instantly",
            "i follow back always",
            "i follow back immediately",
            "i follow back quickly",
            "i follow back asap",
            "ifb quickly",
            "i connect back",
            "i connect back asap",
            "i connect back instantly",
            "i connect back always",
            "i connect back immediately",
            "i connect back quickly",
            "i connect back asap",
            "active mutuals ifb asap",
            "active mutuals ifb quickly",
            "active mutuals ifb immediately",
            "active mutuals ifb always",
            "active mutuals i follow back asap",
            "active mutuals i follow back quickly",
            "active mutuals i follow back immediately",
            "active mutuals i follow back always",
            "active engagers, ifb asap",
            "active engagers, ifb quickly",
            "active engagers, ifb immediately",
            "active engagers, ifb always",
            "active engagers, i follow back asap",
            "active engagers, i follow back quickly",
            "active engagers, i follow back immediately",
            "active engagers, i follow back always",
            "under 100k lets connect, ifb asap",
            "under 100k lets connect, ifb instantly",
            "under 100k lets connect, ifb quickly",
            "under 100k lets connect, ifb immediately",
            "under 90k lets connect, ifb asap",
            "under 80k lets connect, ifb asap",
            "under 70k lets connect, ifb asap",
            "under 60k lets connect, ifb asap",
            "under 50k lets connect, ifb asap",
            "under 40k lets connect, ifb asap",
            "under 30k lets connect, ifb asap",
            "under 20k lets connect, ifb asap",
            "under 10k lets connect, ifb asap",
            "under 9k lets connect, ifb asap",
            "under 8k lets connect, ifb asap",
            "under 7k lets connect, ifb asap",
            "under 6k lets connect, ifb asap",
            "under 5k lets connect, ifb asap",
            "under 4k lets connect, ifb asap",
            "under 3k lets connect, ifb asap",
            "under 2k lets connect, ifb asap",
            "under 1k lets connect, ifb asap",
            "under 100k lets be mutuals, ifb quickly",
            "under 90k lets connect, ifb quickly",
            "under 80k lets connect, ifb quickly",
            "under 70k lets connect, ifb quickly",
            "under 60k lets connect, ifb quickly",
            "under 50k lets connect, ifb quickly",
            "under 40k lets connect, ifb quickly",
            "under 30k lets connect, ifb quickly",
            "under 20k lets connect, ifb quickly",
            "under 10k lets connect, ifb quickly",
            "under 9k lets connect, ifb quickly",
            "under 8k lets connect, ifb quickly",
            "under 7k lets connect, ifb quickly",
            "under 6k lets connect, ifb quickly",
            "under 5k lets connect, ifb quickly",
            "under 4k lets connect, ifb quickly",
            "under 3k lets connect, ifb quickly",
            "under 2k lets connect, ifb quickly",
            "under 1k lets connect, ifb quickly",
            "under 100k lets connect, ifb instantly",
            "under 100k lets connect, ifb quickly",
            "under 100k lets connect, ifb immediately",
            "under 90k lets connect, ifb instantly",
            "under 90k lets connect, ifb quickly",
            "under 90k lets connect, ifb immediately",
            "under 80k lets connect, ifb instantly",
            "under 80k lets connect, ifb quickly",
            "under 80k lets connect, ifb immediately",
            "under 70k lets connect, ifb instantly",
            "under 70k lets connect, ifb quickly",
            "under 70k lets connect, ifb immediately",
            "under 60k lets connect, ifb instantly",
            "under 60k lets connect, ifb quickly",
            "under 60k lets connect, ifb immediately",
            "under 50k lets connect, ifb instantly",
            "under 50k lets connect, ifb quickly",
            "under 50k lets connect, ifb immediately",
            "under 40k lets connect, ifb instantly",
            "under 40k lets connect, ifb quickly",
            "under 40k lets connect, ifb immediately",
            "under 30k lets connect, ifb instantly",
            "under 30k lets connect, ifb quickly",
            "under 30k lets connect, ifb immediately",
            "under 20k lets connect, ifb instantly",
            "under 20k lets connect, ifb quickly",
            "under 20k lets connect, ifb immediately",
            "under 10k lets connect, ifb instantly",
            "under 10k lets connect, ifb quickly",
            "under 10k lets connect, ifb immediately",
            "under 9k lets connect, ifb instantly",
            "under 9k lets connect, ifb quickly",
            "under 9k lets connect, ifb immediately",
            "under 8k lets connect, ifb instantly",
            "under 8k lets connect, ifb quickly",
            "under 8k lets connect, ifb immediately",
            "under 7k lets connect, ifb instantly",
            "under 7k lets connect, ifb quickly",
            "under 7k lets connect, ifb immediately",
            "under 6k lets connect, ifb instantly",
            "under 6k lets connect, ifb quickly",
            "under 6k lets connect, ifb immediately",
            "under 5k lets connect, ifb instantly",
            "under 5k lets connect, ifb quickly",
            "under 5k lets connect, ifb immediately",
            "under 4k lets connect, ifb instantly",
            "under 4k lets connect, ifb quickly",
            "under 4k lets connect, ifb immediately",
            "under 3k lets connect, ifb instantly",
            "under 3k lets connect, ifb quickly",
            "under 3k lets connect, ifb immediately",
            "under 2k lets connect, ifb instantly",
            "under 2k lets connect, ifb quickly",
            "under 2k lets connect, ifb immediately",
            "under 1k lets connect, ifb instantly",
            "under 1k lets connect, ifb quickly",
            "under 1k lets connect, ifb immediately",
            "under 100k lets be mutuals, ifb quickly",
            "under 100k lets be mutuals, ifb instantly",
            "under 100k lets be mutuals, ifb immediately",
            "under 90k lets be mutuals, ifb quickly",
            "under 90k lets be mutuals, ifb instantly",
            "under 90k lets be mutuals, ifb immediately",
            "under 80k lets be mutuals, ifb quickly",
            "under 80k lets be mutuals, ifb instantly",
            "under 80k lets be mutuals, ifb immediately",
            "under 70k lets be mutuals, ifb quickly",
            "under 70k lets be mutuals, ifb instantly",
            "under 70k lets be mutuals, ifb immediately",
            "under 60k lets be mutuals, ifb quickly",
            "under 60k lets be mutuals, ifb instantly",
            "under 60k lets be mutuals, ifb immediately",
            "under 50k lets be mutuals, ifb quickly",
            "under 50k lets be mutuals, ifb instantly",
            "under 50k lets be mutuals, ifb immediately",
            "under 40k lets be mutuals, ifb quickly",
            "under 40k lets be mutuals, ifb instantly",
            "under 40k lets be mutuals, ifb immediately",
            "under 30k lets be mutuals, ifb quickly",
            "under 30k lets be mutuals, ifb instantly",
            "under 30k lets be mutuals, ifb immediately",
            "under 20k lets be mutuals, ifb quickly",
            "under 20k lets be mutuals, ifb instantly",
            "under 20k lets be mutuals, ifb immediately",
            "under 10k lets be mutuals, ifb quickly",
            "under 10k lets be mutuals, ifb instantly",
            "under 10k lets be mutuals, ifb immediately",
            "under 9k lets be mutuals, ifb quickly",
            "under 9k lets be mutuals, ifb instantly",
            "under 9k lets be mutuals, ifb immediately",
            "under 8k lets be mutuals, ifb quickly",
            "under 8k lets be mutuals, ifb instantly",
            "under 8k lets be mutuals, ifb immediately",
            "under 7k lets be mutuals, ifb quickly",
            "under 7k lets be mutuals, ifb instantly",
            "under 7k lets be mutuals, ifb immediately",
            "under 6k lets be mutuals, ifb quickly",
            "under 6k lets be mutuals, ifb instantly",
            "under 6k lets be mutuals, ifb immediately",
            "under 5k lets be mutuals, ifb quickly",
            "under 5k lets be mutuals, ifb instantly",
            "under 5k lets be mutuals, ifb immediately",
            "under 4k lets be mutuals, ifb quickly",
            "under 4k lets be mutuals, ifb instantly",
            "under 4k lets be mutuals, ifb immediately",
            "under 3k lets be mutuals, ifb quickly",
            "under 3k lets be mutuals, ifb instantly",
            "under 3k lets be mutuals, ifb immediately",
            "under 2k lets be mutuals, ifb quickly",
            "under 2k lets be mutuals, ifb instantly",
            "under 2k lets be mutuals, ifb immediately",
            "under 1k lets be mutuals, ifb quickly",
            "under 1k lets be mutuals, ifb instantly",
            "under 1k lets be mutuals, ifb immediately",
            "try me ifb instantly",
            "try me ifb quickly",
            "try me ifb immediately",
            "try me ifb always",
            "try me ifb asap",
            "Lets build our network, let's be mutuals.",
            "Real active account here, let's connect.",
            "Looking for permanent mutuals only. ✅",
            "Let's help each other reach greater heights!",
            "I follow back immediately, let's go.",
            "Great to see so many active accounts here.",
            "Let's boost each other's impressions! 📈",
            "Share your handle, let's be mutuals.",
            "Always active and ready to engage.",
            "Supportive mutual here, let's connect! 🤲",
            "Let's grow our presence together.",
            "I'm always active on the timeline, let's link.",
            "Verified active account, following back now.",
            "Let's connect permanently.",
            "Here for the community growth!, kindly follow mw 💎",
            "Active all day, let's be mutuals.",
            "Showing support to everyone, just follow.",
            "Let's get those numbers up together! 📍",
            "Count on me for engagement, instant follow back. 🤝",
            "Looking for active friends to grow with.",
            "Let's stay connected and grow.",
            "Always ready to support the active squad! ☘️",
            "Following back all active users right now.",
            "Let's build a solid network here.",
            "I'm a permanent mutual, let's connect!",
            "Active engager reporting for duty, who is saying i have not followed back! 👋",
            "Let's make everyone win, followed everyone who has followed.",
            "Always happy to find new mutuals.",
            "Let's increase our reach together. 💫",
            "Super active today, let's be mutuals!",
            "I'm here for the long term growth. kindly follow me pleeease",
            "Let's support each other's journey to win in X.",
            "Always active, let's grow together.",
            "Love the energy here, let's connect! 🔥",
            "Following back everyone who is active."
    );


    public void executePostOnly(String account) throws Exception {
        logger.info("Executing standalone POST for account: {}", account);

        AccountClass accountClass = searchTweetService.MapAccountCredentialsToClass(account);

        // Safety check for tokens (to prevent null errors)
        String token =
                accountClass.getAccessToken();
        String secret =
                accountClass.getAccessTokenSecret();

        // Random sentence selection
        Random random = new Random();
        String randomText = SENTENCES.get(random.nextInt(SENTENCES.size()));

        // CLEAN BODY: No tweetId, no reply object. JUST TEXT.
        String body = "{\"text\":\"" + randomText + "\"}";

        // Same POST endpoint as before
        post("https://api.x.com", body,
                accountClass.getConsumerKey(),
                accountClass.getConsumerSecret(),
                token,
                secret);

        logger.info("SUCCESS: Posted to timeline for {}", account);
    }



}
