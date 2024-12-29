package com.example.twitterapi.FinalFramework;

import com.example.twitterapi.TwitterApiApplication;
import com.example.twitterapi.model.AccountClass;
import com.example.twitterapi.model.Variables;
import com.github.scribejava.apis.TwitterApi;
import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.core.oauth.OAuth10aService;
import com.github.scribejava.core.model.OAuth1AccessToken;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class TwitterRetweet {
    private  final SearchTweetService searchTweetService;
    public TwitterRetweet(SearchTweetService searchTweetService) {
        this.searchTweetService = searchTweetService;
    }

    public static void main(String[] args) {
        //RetweetMethod();
    }

    public void RetweetMethod(){
        AccountClass accountClass=searchTweetService.MapAccountCredentialsToClass(TwitterApiApplication.AMKENYAN);
        Variables variables=searchTweetService.mapVariablesToClass(TwitterApiApplication.VARIABLES);
        try {
            // Build the OAuth service
            OAuth10aService service = new ServiceBuilder(accountClass.getConsumerKey())
                    .apiSecret(accountClass.getConsumerSecret())
                    .build(TwitterApi.instance());

            // Create the access token
            OAuth1AccessToken accessToken = new OAuth1AccessToken(accountClass.getAccessToken(), accountClass.getAccessTokenSecret());

            // Twitter API endpoint for retweet
            String userId = variables.getUserId();
            String tweetId = variables.getTwitterId();
            String retweetUrl = "https://api.twitter.com/2/users/" + userId + "/retweets";

            // Prepare the request
            OAuthRequest request = new OAuthRequest(Verb.POST, retweetUrl);
            request.addHeader("Content-Type", "application/json");
            String payload = "{\"tweet_id\": \"" + tweetId + "\"}";
            request.setPayload(payload);

            // Sign the request
            service.signRequest(accessToken, request);

            // Execute the request
            try (Response response = service.execute(request)) {
                if (response.getCode() == 200) {
                    System.out.println("Successfully retweeted!");
                    System.out.println(response.getBody());
                } else {
                    System.err.println("Error: " + response.getCode());
                    System.err.println(response.getBody());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /*@Component
    public class CommandLineAppRunner implements CommandLineRunner {

        private final TwitterRetweetService twitterRetweetService;

        public CommandLineAppRunner(TwitterRetweetService twitterRetweetService) {
            this.twitterRetweetService = twitterRetweetService;
        }

        @Override
        public void run(String... args) {
            String accountName = "default"; // Replace with actual account name
            String tweetId = ""; // Replace with the tweet ID
            twitterRetweetService.retweet(accountName, tweetId);
        }*/

}

