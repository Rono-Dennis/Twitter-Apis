package com.example.twitterapi.FinalFramework;

import com.example.twitterapi.NewFrameWork.TwitterService;
import io.github.bucket4j.Bucket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import static com.example.twitterapi.TwitterApiApplication.*;

@Component
public class TwitterAutomationScheduler {

    private static final Logger logger = LoggerFactory.getLogger(TwitterAutomationScheduler.class);

    @Autowired
    private XRateLimitService rateLimitService;

    @Autowired
    private TweetServiceNew tweetServiceNew;

    // List of accounts to rotate through
    private final String[] accounts = {RONO755, TUJI_MAN, AMKENYAN, INSPRING};
    private int currentAccountIndex = 0;

    // Store the last fetched tweet ID and the time it was fetched
    private String cachedTweetId = null;
    private long lastFetchTime = 0;
    private static final long FIFTEEN_MINUTES_MS = 15 * 60 * 1000;

    private int totalReplySuccessCount = 0; // Tracks successful posts

    // 31 Minutes in Milliseconds
    private static final long REFRESH_INTERVAL_MS = 31 * 60 * 1000;

    // Each account posts twice (4 accounts * 2 = 8 posts total)
    private static final int POST_LIMIT_BEFORE_REFRESH = 8;

    private long lastDirectPostTime = 0;
    private static final long THIRTY_MINUTES_MS = 30 * 60 * 1000;

    @Scheduled(fixedDelay = 60000)
    void testPost() throws Exception {
        String account = accounts[currentAccountIndex];
        tweetServiceNew.executePostOnly(account);
    }
    public void executeRotation() {
        String account = accounts[currentAccountIndex];
        String targetUserId = "1718094385378643968";

        Bucket bucket = rateLimitService.resolveBucket(account);

        if (bucket.tryConsume(1)) {
            try {
                // === NEW 30-MINUTE DIRECT POST LOGIC ===
                // This runs inside the same 1-minute loop but only executes every 30 mins
                if ((System.currentTimeMillis() - lastDirectPostTime) > THIRTY_MINUTES_MS) {
                    logger.info(">>> [30-MIN TRIGGER] Executing direct timeline post for {}", account);
                    tweetServiceNew.executePostOnly(account);
                    lastDirectPostTime = System.currentTimeMillis();

                    // Optional: return or skip the reply for this specific minute
                    // to save quota, or continue to the reply logic below.
                }

                // === EXISTING REPLY CACHE LOGIC ===
                if (cachedTweetId == null || (System.currentTimeMillis() - lastFetchTime) > REFRESH_INTERVAL_MS
                        || totalReplySuccessCount >= POST_LIMIT_BEFORE_REFRESH) {

                    logger.info("Fetching fresh Tweet ID...");
                    cachedTweetId = tweetServiceNew.extractTweetId(targetUserId, account);
                    lastFetchTime = System.currentTimeMillis();
                    totalReplySuccessCount = 0;
                }

                // Execute the Reply
                //tweetServiceNew.executeReplyOnly(cachedTweetId, account);
                totalReplySuccessCount++;

            } catch (Exception e) {
                logger.error("!!! [ERROR] Failed for {}: {}", account, e.getMessage());
                if (e.getMessage().contains("429")) { cachedTweetId = null; }
            }
        }

        currentAccountIndex = (currentAccountIndex + 1) % accounts.length;
    }

    //@Scheduled(fixedDelay = 60000)
    public void executeRotationOldNewEnhanced() {
        String account = accounts[currentAccountIndex];
        String targetUserId = "1718094385378643968";

        Bucket bucket = rateLimitService.resolveBucket(account);

        if (bucket.tryConsume(1)) {
            try {
                // 1. REFRESH LOGIC: Check time (31 mins) OR count (2 replies per account)
                boolean timeExpired = (System.currentTimeMillis() - lastFetchTime) > REFRESH_INTERVAL_MS;
                boolean countReached = totalReplySuccessCount >= POST_LIMIT_BEFORE_REFRESH;

                if (cachedTweetId == null || timeExpired || countReached) {
                    logger.info("Cache Refresh Triggered (Time: {} | Count: {}). Fetching new ID...", timeExpired, countReached);
                    cachedTweetId = tweetServiceNew.extractTweetId(targetUserId, account);
                    lastFetchTime = System.currentTimeMillis();
                    totalReplySuccessCount = 0; // Reset counter after fetching new ID
                } else {
                    logger.info("Using cached Tweet ID: {}. (Successes since last fetch: {})",
                            cachedTweetId, totalReplySuccessCount);
                }

                // 2. Execute the Reply
                tweetServiceNew.executeReplyOnly(cachedTweetId, account);

                // 3. Increment success counter
                totalReplySuccessCount++;

            } catch (Exception e) {
                logger.error("!!! [ERROR] Failed for {}: {}", account, e.getMessage());
                if (e.getMessage().contains("429")) {
                    cachedTweetId = null; // Force refresh on next run if blocked
                }
            }
        } else {
            logger.info("--- [SKIPPED] {} is in 15-min cooldown.", account);
        }

        currentAccountIndex = (currentAccountIndex + 1) % accounts.length;
    }

    //@Scheduled(fixedDelay = 60000)
    public void executeRotationOldWorking() {
        String account = accounts[currentAccountIndex];
        String targetUserId = "1718094385378643968";

        // 1. Check Rate Limit for this ACCOUNT (for the POST action)
        Bucket bucket = rateLimitService.resolveBucket(account);

        if (bucket.tryConsume(1)) {
            try {
                // 2. Global Cache Check for the TWEET ID (the GET action)
                if (cachedTweetId == null || (System.currentTimeMillis() - lastFetchTime) > FIFTEEN_MINUTES_MS) {
                    logger.info("Quota available. Fetching fresh Tweet ID for user {}", targetUserId);
                    cachedTweetId = tweetServiceNew.extractTweetId(targetUserId, account);
                    lastFetchTime = System.currentTimeMillis();
                } else {
                    logger.info("Using cached Tweet ID: {}", cachedTweetId);
                }

                // 3. Execute the Reply using the ID (only performs a POST)
                tweetServiceNew.executeReplyOnly(cachedTweetId, account);

            } catch (Exception e) {
                logger.error("!!! [ERROR] Failed for {}: {}", account, e.getMessage());
                // If it was a 429, you might want to clear the cache to try fresh next time
                if (e.getMessage().contains("429")) { cachedTweetId = null; }
            }
        } else {
            logger.info("--- [SKIPPED] {} is in 15-min cooldown.", account);
        }

        currentAccountIndex = (currentAccountIndex + 1) % accounts.length;
    }

    //@Scheduled(fixedDelay = 60000) // Check every 1 minute
    public void executeRotationOldNew() {
        // 1. Pick the current account
        String account = accounts[currentAccountIndex];
        String targetUserId = "1718094385378643968";

        // 2. Check Redis-backed bucket for this specific account
        Bucket bucket = rateLimitService.resolveBucket(account);

        if (bucket.tryConsume(1)) {
            try {
                logger.info(">>> [PASSED] Rate limit for {}. Executing reply...", account);
                tweetServiceNew.replyToTeenairobian(targetUserId, account);
            } catch (Exception e) {
                logger.error("!!! [ERROR] Failed for {}: {}", account, e.getMessage());
            }
        } else {
            logger.info("--- [SKIPPED] {} is in 15-min cooldown.", account);
        }

        // 3. MOVE TO NEXT ACCOUNT (CRITICAL: Keep this outside the IF block)
        currentAccountIndex = (currentAccountIndex + 1) % accounts.length;
        logger.info("Next account in queue: {}", accounts[currentAccountIndex]);
    }

    // Check every 1 minute
    //@Scheduled(fixedDelay = 60000)
    public void executeRotationOld() {
        String account = accounts[currentAccountIndex];
        String targetUserId = "1718094385378643968";

        // Check Redis-backed Bucket4j for this specific account
        Bucket bucket = rateLimitService.resolveBucket(account);

        if (bucket.tryConsume(1)) {
            try {
                logger.info("Rate limit passed for {}. Executing reply...", account);
                tweetServiceNew.replyToTeenairobian(targetUserId, account);

                // Move to next account for the next 15-min window
                currentAccountIndex = (currentAccountIndex + 1) % accounts.length;
            } catch (Exception e) {
                logger.error("Error replying with account {}: {}", account, e.getMessage());
            }
        } else {
            logger.info("Account {} is still cooling down. Waiting for next window.", account);
        }
    }
}

