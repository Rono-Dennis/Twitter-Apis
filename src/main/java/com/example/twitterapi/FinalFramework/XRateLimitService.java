package com.example.twitterapi.FinalFramework;

// Java Standard Library imports
import java.time.Duration;
import java.util.function.Supplier;

// Spring Framework imports
import io.github.bucket4j.redis.redisson.cas.RedissonBasedProxyManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

// Redisson imports
import org.redisson.api.RedissonClient;
import org.redisson.command.CommandAsyncExecutor;
import org.redisson.Redisson;

// Bucket4j Core imports
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.Refill;

// Bucket4j Distributed/Redis extension imports
import io.github.bucket4j.distributed.proxy.ProxyManager;
//import io.github.bucket4j.grid.redisson.cas.RedissonBasedProxyManager;


@Service
public class XRateLimitService {

    @Autowired
    private RedissonClient redissonClient;

    private ProxyManager<String> proxyManager;

    @PostConstruct
    public void init() {
        // Correct way to get the CommandAsyncExecutor in 2026
        CommandAsyncExecutor commandExecutor = ((Redisson) redissonClient).getCommandExecutor();

        // Initialize the ProxyManager correctly
        this.proxyManager = RedissonBasedProxyManager.builderFor(commandExecutor)
                .build();
    }

    public Bucket resolveBucket(String accountId) {
        // Define the limit: 1 request per 15 minutes
        Supplier<BucketConfiguration> configSupplier = () -> BucketConfiguration.builder()
                .addLimit(Bandwidth.classic(1, Refill.intervally(1, Duration.ofMinutes(15))))
                .build();

        // This ensures the bucket state is stored and retrieved from YOUR Redis server
        return proxyManager.builder().build("x_limit:" + accountId, configSupplier);
    }
}


/*
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.Refill;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import io.github.bucket4j.redis.redisson.cas.RedissonBasedProxyManager;
import org.redisson.Redisson; // Required for the cast
import org.redisson.api.RedissonClient;
import org.redisson.command.CommandAsyncExecutor; // The actual parameter needed
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class XRateLimitService {

    @Autowired
    private RedissonClient redissonClient;

    public Bucket resolveBucket(String userId) {
        String redisKey = "x_limit:" + userId;

        // 1 request per 15 minutes
        BucketConfiguration config = BucketConfiguration.builder()
                .addLimit(Bandwidth.classic(1, Refill.intervally(1, Duration.ofMinutes(15))))
                .build();

        // FIX: Cast RedissonClient to Redisson to access the internal CommandExecutor
        CommandAsyncExecutor commandExecutor = ((Redisson) redissonClient).getCommandExecutor();

        // Build the ProxyManager using the executor
        ProxyManager<String> proxyManager = RedissonBasedProxyManager.builderFor(commandExecutor)
                .build();

        return proxyManager.builder().build(redisKey, () -> config);
    }
}
*/
