package com.example.twitterapi.FinalFramework;

import com.example.twitterapi.NewFrameWork.TwitterService;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/x")
public class XController {

    @Autowired
    private XRateLimitService rateLimitService;

    @Autowired
    private TweetServiceNew tweetServiceNew;

    @GetMapping("/reply/{account}")
    public ResponseEntity<?> triggerReply(@PathVariable String account) {
        // Use the account name as the unique ID for rate limiting
        Bucket bucket = rateLimitService.resolveBucket(account);
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);

        if (probe.isConsumed()) {
            try {
                // Execute your existing logic
                tweetServiceNew.replyToTeenairobian("1718094385378643968", account);
                return ResponseEntity.ok("Successfully replied to teenairobian using account: " + account);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
            }
        } else {
            // Block the request and tell them how long to wait
            long waitForRefillSeconds = probe.getNanosToWaitForRefill() / 1_000_000_000;
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header("Retry-After", String.valueOf(waitForRefillSeconds))
                    .body("Wait " + (waitForRefillSeconds / 60) + " minutes before replying again.");
        }
    }
}

