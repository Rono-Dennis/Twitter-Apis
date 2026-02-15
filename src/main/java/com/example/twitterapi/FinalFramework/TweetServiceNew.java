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
            "Followed! Looking forward to being mutuals.",
            "I'm a fast follow-back account, let's connect.",
            "Love finding new active mutuals on this thread.",
            "Supporting everyone who connects here! 🌱",
            "Let's win together, followed you.",
            "I'm an active engager, let's grow.",
            "Found some great accounts here already.",
            "Let's keep the momentum going, followed!",
            "Always showing love to the community. ✨",
            "Count me in for the growth! 🚀",
            "Building my network, let's be mutuals.",
            "Real active account here, let's connect.",
            "Looking for permanent mutuals only. ✅",
            "Let's help each other reach our goals!",
            "I follow back immediately, let's go.",
            "Great to see so many active accounts here.",
            "Let's boost each other's impressions! 📈",
            "Shared some love, let's be mutuals.",
            "Always active and ready to engage.",
            "Supportive mutual here, let's connect! 🤲",
            "Let's grow our presence together.",
            "I'm always active on the timeline, let's link.",
            "Verified active account, following back now.",
            "Let's make these connections permanent.",
            "Here for the community growth! 💎",
            "Active all day, let's be mutuals.",
            "Showing support to everyone on this thread.",
            "Let's get those numbers up together! 📍",
            "Count on me for engagement. 🤝",
            "Looking for active friends to grow with.",
            "Let's stay connected and grow.",
            "Always ready to support the squad! ☘️",
            "Following back all active users right now.",
            "Let's build a solid network here.",
            "I'm a permanent mutual, let's connect!",
            "Active engager reporting for duty! 👋",
            "Let's make this thread count, followed.",
            "Always happy to find new mutuals.",
            "Let's increase our reach together. 💫",
            "Super active today, let's be mutuals!",
            "I'm here for the long term growth.",
            "Let's support each other's journey.",
            "Always active, let's grow the community.",
            "Love the energy here, let's connect! 🔥",
            "Following back everyone who is active."
    );


    public void executePostOnly(String account) throws Exception {
        logger.info("Executing standalone POST for account: {}", account);

        AccountClass accountClass = searchTweetService.MapAccountCredentialsToClass(account);

        // Maintain your existing token logic
        String token = accountClass.getAccessToken();
        String secret = accountClass.getAccessTokenSecret();

        if (token == null || secret == null) {
            throw new RuntimeException("OAuth tokens missing for account: " + account);
        }

        Random random = new Random();
        String randomText = POSTS.get(random.nextInt(POSTS.size()));
        String body = "{\"text\":\"" + randomText + "\"}";

        logger.info("Sending POST with body {}", body);

        // FIXED URL: Added /2/tweets
        post("https://api.x.com/2/tweets", body,
                accountClass.getConsumerKey(),
                accountClass.getConsumerSecret(),
                token,
                secret);

        logger.info("SUCCESS: Posted to timeline for {}", account);
    }



    public static final List<String> POSTS = Arrays.asList(
                "Drop your handles, let's grow.",
                "Time to connect! Drop your handle.",
                "Small verified accounts Let's connect 🤝",
                "Drop IDs let's rise in together",
                "Drop handle lets keep connecting.",
                "Retweet and chat your X username to gain active followers fast.",
                "Drop your handles for a quick follow back.",
                "Connect, share, and grow!",
                "Drop your x handle Let's follow each other. Gain 1000+ followers",
                "Tag your handles let's follow each other. Reply with your handles let increase yr numbers.",
                "Ready to connect with active mutuals. Let's boost you'all ✅💯",
                "Share your username for instant follow. Let's boost you✅💯",
                "Paste your X handles let's follow you. Let's boost you'all ✅💯",
                "Let’s grow together 🌱 Drop your handle we follow back. Gain 1000+ followers",
                "All accounts matters. Drop 𝕏handles and gain 300+ followeears 🌱🌱",
                "Let's gain new and active mutuals. Let's boost you'all ✅💯",
                "Drop your 𝕏handles we follow you immediately. Gain 100+ followers",
                "Connect with the fastest follow actives mutuals💯 Let's boost you'all ✅",
                "Massive gain. Drop username & connect. Drop 𝕏handles ASAP✨️",
                "let’s connect and grow together. Let's boost you✅",
                "Lets Support each other. Let's boost you'all ✅💯",
                "Register your handles let's follow you.",
                "I am currently following back💯 share handle. Drop 𝕏handles ASAP☘️🌹☘️",
                "More connections, more fun drop your username let’s grow! Drop 𝕏handles ASAP☘️☘️",
                "We keep growing. Drop your handle i follow you. Drop 𝕏handles ASAP🌹🌹",
                "Paste you username lets follow each other. Gain 300+ followers now",
                "Drop your handle am currently following active accounts. Drop 𝕏handles ASAP☘️☘️",
                "let's be permanent mutuals. Drop 𝕏handles ASAP",
                "Gain traffic in your account by drop X handle. Let's boost you'all ✅",
                "Networking is good for everyone. Retweet, repost and gain more followers. Drop 𝕏handles ASAP🌹🌹",
                "Lets increase our impressions. Share handle and repost.",
                "Lets increase traffic in our accounts.",
                "Release your handles, like and repost. Gain 200+ followers now",
                "Drop your @ here so we help you grow 🌱🌱🌱. Let's boost you'all ✅",
                "Share your username for instant follow☘️☘️☘️. Drop 𝕏handles ASAP✨️",
                "Time to gain!! Drop your handles for a quick follow💯. Let's boost you'all ✅✨️☘️",
                "Gain permanent followers only🎯🎯. Drop 𝕏handles ASAP☘️☘️",
                "Active engagers let connect. Repost and follow. Drop 𝕏handles ASAP☘️☘️",
                "Active engagers lets follow one another 🌱🌱🌱. Lets connect",
                "Drop your X handle now📌 I follow back ASAP",
                "Accounts under 100k lets gather and grow together 💫. Drop your X handle now",
                "Drop 𝕏handles, Like & Repost, lets goo. Lets gain permanent followers",
                "Let's be mutually connected. I follow back immediately 💯🌹🌹☘️☘️",
                "All active small and big accounts. lets follow one another 📍📍📌📌🌴🌴",
                "Don't get tired, lets keep the momentum🎯✌️",
                "Like, repost to connect here☘️☘️. Let's boost you'all ✅✨️☘️",
                "Quick engagement for activer users💫. Gain 200+ followers",
                "comment, repost and drop your handles☘️☘️☘️. Gain 300+ new followers",
                "Share your handle. Lets look for more engagements ✌️✌️📍📍",
                "Am active and ready to connect ☘️☘️☘️. Drop 𝕏handles ASAP☘️☘️",
                "Comment your handle. lets link up🌹",
                "I follow back ASAP. drop your handle now",
                "support small accounts grow 🪴🪴. Drop 𝕏handles ASAP💐💐",
                "Lets be mutuals we win together 🤲",
                "Repost and comment to gain now🌹. Say HI, we follow you massively🫵",
                "Share your ID we grow together 🌱🌱🌱. Let's connect ✨️",
                "Every time we gain fellow tweeps. Drop handle now.",
                "Increase your impressions interacting here. Drop your X handle now",
                "No time to snooze. Keep boosting yourself here🌹🌹🌹",
                "Paste your handle. let's follow you✨️✨️",
                "Drop your handles for a quick follow back. Lets increase our followers",
                "Accounts under 200k lets gain together. Drop your X handle now",
                "Comment your handle we grow together. I follow back ASAP",
                "Am active, lets grow. Let's connect ✨️",
                "Grow with me here.",
                "Active all the way. Lets Gather here and grow.",
                "No time to snooze. Gain massively every minute.",
                "Never give up, grow with u me.",
                "Lets boost each other.",
                "Every minute massive gains. Lets gain.",
                "Lets keep gaining.",
                "Get more followers quickly and faster.",
                "Drop handle and gain active mutuals.",
                "Repost and Tag your handles to grow ✨.",
                "Tag your handles let's gain ✨",
                "Just constant growth here. Lets do it together.",
                "Small 𝕏 accounts let's be mutuals.",
                "drop your 𝕏 username! Let’s gain active followers.",
                "Small accounts let’s grow RT & share your 𝕏 username.",
                "Who’s active? Let’s connect",
                "Just comment your X handle and you grow.",
                "Gain followers now.",
                "Network here with tweeps for guaranteed growth.",
                "Small verified accounts Let's connect and gain together.",
                "Drop handle lets keep connecting. No time to snooze.",
                "Increase your impressions interacting here. Drop handle, like and repost.",
                "Dont Snooze Keep Following and retweeting.",
                "I'm supporting everyone who follows me.",
                "I'm promoting everybody who follows back.",
                "share ur handle for a quick connection.",
                "Immediate follow back to those following me & reposting in seconds.",
                "Drop your handle and follow.",
                "Show up on the repost and in the comment section for a follow.",
                "Share your username let's follow you.",
                "Follow me, we follow you.",
                "Let's connect, engage and repost.",
                "Repost and comment your ID here. Let's grow together.",
                "Comment handles to connect with plenty followers💫💫.",
                "Anyone who wants 300+ organic foll0wers just Say Hi.",
                "Post your handle & watch 400 organic followers grow. Ensure you follow back!!",
                "Real permanent followers only. Get 50+ followers. Drop 𝕏handles ASAP✔️",
                "Time to grow your page. Get 100+ followers. Drop 𝕏handles ASAP✨️",
                "Get noticed quick fast. Gain 200+ followers. Drop 𝕏handles ASAP✅️",
                "Quick follow back. Gain 300+ followers. Drop 𝕏handles ASAP✅️",
                "Boost yourself. Gain 1000+ followers. Drop 𝕏handles ASAP✨️"
        );

}
