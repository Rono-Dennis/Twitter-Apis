package com.example.twitterapi.FinalFramework;

//public class TwitterLikeTweetOauth2 {
//}

import com.example.twitterapi.TwitterApiApplication;
import com.example.twitterapi.FinalFramework.model.AccountClass;
import com.example.twitterapi.FinalFramework.model.Variables;
import org.springframework.stereotype.Service;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;

@Service
public class TwitterLikeTweetOauth2 {
    private  final SearchTweetService searchTweetService;

    public TwitterLikeTweetOauth2(SearchTweetService searchTweetService) {
        this.searchTweetService = searchTweetService;
    }

    public static void main(String[] args) {
        //TwitterLikeOauth2();
    }

    private void TwitterLikeOauth2(){
        AccountClass accountClass=searchTweetService.MapAccountCredentialsToClass(TwitterApiApplication.AMKENYAN);
        Variables variables=searchTweetService.mapVariablesToClass(TwitterApiApplication.VARIABLES);
        try {
            String userId = variables.getUserId();
            String tweetId = variables.getTwitterId();
            String url = "https://api.twitter.com/2/users/" + userId + "/likes";

            // Prepare the payload
            String payload = "{\"tweet_id\": \"" + tweetId + "\"}";

            // Build the HTTP request
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Bearer " + accountClass.getBearerToken())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            // Send the request
            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // Handle the response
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
