package com.example.twitterapi.FinalFramework;

import com.example.twitterapi.TwitterApiApplication;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.logging.Logger;

import static com.example.twitterapi.TwitterApiApplication.*;

@Configuration
@EnableScheduling
public class scheduler {
    Logger logger = Logger.getLogger(scheduler.class.getName());
    private final ScheduledExecutorService executorService = Executors.newScheduledThreadPool(10);
    private final SearchTweetService searchTweetService;

    public scheduler(SearchTweetService searchTweetService) {
        this.searchTweetService = searchTweetService;
    }

    @PostConstruct
    public void init() {
        logger.info("scheduling...");
        scheduleMultiThreadedTasks();
    }

    private void scheduleMultiThreadedTasks() {
        // Schedule the multi-threaded tasks at fixed delays
        executorService.scheduleAtFixedRate(this::runTasksMultiThreaded, 0, 15, TimeUnit.MINUTES);
    }

    private void runTasksMultiThreaded() {
        List<Callable<Void>> tasks = new ArrayList<>();
        tasks.add(() -> {
            String query = encodeQuery(QUERY + " " + ADDITIONAL_TEXT); // Properly encode query
            logger.info("Searching for " + TUJI_MAN);
            searchTweetService.searchTweets(TUJI_MAN, query);
            return null;
        });
        tasks.add(() -> {
            String query = encodeQuery(QUERY + " " + ADDITIONAL_TEXT); // Properly encode query
            logger.info("Searching for " + DEFAULT_ACCOUNT);
            searchTweetService.searchTweets(DEFAULT_ACCOUNT, query);
            return null;
        });
        executeMultiThreadedTasks(tasks);
    }

    private String encodeQuery(String query) {
        return URLEncoder.encode(query, StandardCharsets.UTF_8);
    }

    /*private void runTasksMultiThreaded() {
        List<Callable<Void>> tasks = new ArrayList<>();
        tasks.add(() -> {
            logger.info("searching for "+TwitterApiApplication.tuji_man);
            searchTweetService.searchTweets(TwitterApiApplication.tuji_man, query+additionalText);
            return null;
        });
        tasks.add(() -> {
            logger.info("searching for "+TwitterApiApplication.default_account);
            searchTweetService.searchTweets(TwitterApiApplication.default_account, query+additionalText);
            return null;
        });
        executeMultiThreadedTasks(tasks);
    }*/

    private void executeMultiThreadedTasks(List<Callable<Void>> tasks) {
        try {
            // Submit all tasks to the executor and wait for them to complete
            List<Future<Void>> futures = executorService.invokeAll(tasks);

            // Optionally check for exceptions or results from each task
            for (Future<Void> future : futures) {
                try {
                    future.get(); // This will throw any exceptions encountered during task execution
                } catch (ExecutionException | InterruptedException e) {
                    logger.severe("Task execution failed: " + e.getMessage());
                }
            }
        } catch (InterruptedException e) {
            logger.severe("Task execution interrupted: " + e.getMessage());
            Thread.currentThread().interrupt(); // Restore interrupted status
        }
    }
}
