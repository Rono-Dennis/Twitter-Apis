package com.example.twitterapi.FinalFramework;

import com.example.twitterapi.TwitterApiApplication;
import com.example.twitterapi.FinalFramework.model.AccountClass;
import com.example.twitterapi.FinalFramework.model.Variables;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class TwitterLikeTweetOauth1a {
    private  final SearchTweetService searchTweetService;

    public TwitterLikeTweetOauth1a(SearchTweetService searchTweetService) {
        this.searchTweetService = searchTweetService;
    }

    public static void main(String[] args) {
        //TweetOauth1();
    }

    private void TweetOauth1(){
        AccountClass accountClass=searchTweetService.MapAccountCredentialsToClass(TwitterApiApplication.AMKENYAN);
        Variables variables=searchTweetService.mapVariablesToClass(TwitterApiApplication.VARIABLES);
        try {
            String accessToken = accountClass.getAccessToken();
            String userId = variables.getUserId();
            String tweetId = variables.getTwitterId();
            String url = "https://api.twitter.com/2/users/" + userId + "/likes";

            String payload = "{\"tweet_id\": \"" + tweetId + "\"}";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Bearer " + accessToken)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                System.out.println("Tweet liked successfully!");
                System.out.println(response.body());
            } else {
                System.err.println("Error: " + response.statusCode());
                System.err.println(response.body());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
