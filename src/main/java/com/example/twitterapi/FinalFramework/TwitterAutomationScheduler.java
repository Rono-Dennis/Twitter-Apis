package com.example.twitterapi.FinalFramework;

import com.example.twitterapi.NewFrameWork.TwitterService;
import io.github.bucket4j.Bucket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

import static com.example.twitterapi.TwitterApiApplication.*;

@Component
public class TwitterAutomationScheduler {

    private static final Logger logger = LoggerFactory.getLogger(TwitterAutomationScheduler.class);

    @Autowired
    private XRateLimitService rateLimitService;

    @Autowired
    private TweetServiceNew tweetServiceNew;

    // List of accounts to rotate through
    private final String[] accounts = {RONENNI, TUJI_MAN, AMKENYAN, INSPRING};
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

    @Scheduled(fixedDelay = 900000) // 15 minutes = 900,000ms
    public void executeRotation() {

        // Check if current time is between 12am and 7am
        if (isQuietHours()) {
            logger.info("😴 Quiet hours (12am-7am). Scheduler skipped.");
            return;
        }

        String account = accounts[currentAccountIndex];
        String targetUserId = "1718094385378643968";

        Bucket bucket = rateLimitService.resolveBucket(account);

        if (bucket.tryConsume(1)) {
            try {
                // 1. REFRESH LOGIC
                boolean timeExpired = shouldRefreshAtMinute50();
                //boolean timeExpired = (System.currentTimeMillis() - lastFetchTime) > REFRESH_INTERVAL_MS;
                boolean countReached = totalReplySuccessCount >= POST_LIMIT_BEFORE_REFRESH;

                if (cachedTweetId == null || timeExpired || countReached) {
                    logger.info("✨ Cache Refresh Triggered (Time: {} | Count: {}). Fetching new ID...",
                            timeExpired, countReached);
                    cachedTweetId = tweetServiceNew.extractTweetId(targetUserId, account);
                    lastFetchTime = System.currentTimeMillis();
                    totalReplySuccessCount = 0;
                } else {
                    logger.info("♻️ Using cached Tweet ID: {}. (Total successes: {})",
                            cachedTweetId, totalReplySuccessCount);
                }

                // 2. Execute the Reply
                logger.info("📤 Sending reply from account: {}", account);
                tweetServiceNew.executeReplyOnly(cachedTweetId, account);

                // 3. Increment success counter
                totalReplySuccessCount++;
                logger.info("✅ Reply sent successfully! Total count: {}", totalReplySuccessCount);

            } catch (Exception e) {
                logger.error("❌ Failed for {}: {}", account, e.getMessage());
                if (e.getMessage().contains("429")) {
                    cachedTweetId = null;
                }
            }
        } else {
            logger.warn("⏸️ [SKIPPED] {} is in 15-min cooldown.", account);
        }

        // Rotate to next account
        currentAccountIndex = (currentAccountIndex + 1) % accounts.length;
    }
    //@Scheduled(fixedDelay = 60000)
    public void executeRotationOldVeryNew() {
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

            }
            catch (Exception e) {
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


    /**
     * Checks if we should refresh based on the 50th minute of every hour.
     * Refreshes if:
     * - Current minute is >= 50 AND we haven't refreshed in this hour's 50-59 window
     */
    private boolean shouldRefreshAtMinute50() {
        if (lastFetchTime == 0) {
            return true; // First run ever
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastFetch = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(lastFetchTime),
                ZoneId.systemDefault()
        );

        int currentMinute = now.getMinute();
        int currentHour = now.getHour();
        int lastFetchHour = lastFetch.getHour();
        int lastFetchMinute = lastFetch.getMinute();

        // If current time is at or past the 50th minute
        if (currentMinute >= 50) {
            // Check if we already refreshed in this hour's 50-minute window
            if (currentHour == lastFetchHour && lastFetchMinute >= 50) {
                return false; // Already refreshed this hour
            }
            return true; // Time to refresh!
        }

        // If we're in a new hour and haven't refreshed since last hour's 50th minute
        if (currentHour != lastFetchHour && lastFetchMinute < 50) {
            return false; // Wait until this hour's 50th minute
        }

        return false; // Not time yet
    }

    private boolean isQuietHours() {
        LocalTime now = LocalTime.now();
        LocalTime midnight = LocalTime.MIDNIGHT;
        LocalTime sevenAM = LocalTime.of(7, 0);

        // Check if current time is between 00:00 and 07:00
        return now.isAfter(midnight) && now.isBefore(sevenAM) || now.equals(midnight);
    }
}

