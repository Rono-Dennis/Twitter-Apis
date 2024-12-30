package com.example.twitterapi.FinalFramework;

import com.example.twitterapi.TwitterApiApplication;
import com.example.twitterapi.FinalFramework.model.AccountClass;
import com.example.twitterapi.FinalFramework.model.Variables;
import com.github.scribejava.apis.TwitterApi;
import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.model.OAuth1AccessToken;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.core.oauth.OAuth10aService;

public class TwitterLikeTweet {
    private  final SearchTweetService searchTweetService;

    public TwitterLikeTweet(SearchTweetService searchTweetService) {
        this.searchTweetService = searchTweetService;
    }

    public static void main(String[] args) {
        //LikeTweet();
    }
    private void LikeTweet(){
        AccountClass accountClass=searchTweetService.MapAccountCredentialsToClass(TwitterApiApplication.AMKENYAN);
        Variables variables=searchTweetService.mapVariablesToClass(TwitterApiApplication.VARIABLES);
        try {
            OAuth10aService service = new ServiceBuilder(accountClass.getConsumerKey())
                    .apiSecret(accountClass.getConsumerSecret())
                    .build(TwitterApi.instance());

            OAuth1AccessToken accessToken = new OAuth1AccessToken(accountClass.getAccessToken(), accountClass.getAccessTokenSecret());

            String userId = variables.getUserId();
            String tweetId = variables.getTwitterId();
            String url = "https://api.twitter.com/2/users/" + userId + "/likes";


            OAuthRequest request = new OAuthRequest(Verb.POST, url);
            request.addHeader("Content-Type", "application/json");
            request.setPayload("{\"tweet_id\": \"" + tweetId + "\"}");

            service.signRequest(accessToken, request);

            try (Response response = service.execute(request)) {
                if (response.getCode() == 200) {
                    System.out.println("Tweet liked successfully!");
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
}

