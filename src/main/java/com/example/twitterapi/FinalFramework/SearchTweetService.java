package com.example.twitterapi.FinalFramework;

import com.example.twitterapi.NewFrameWork.TwitterSearch.TwitterConfig;
import com.example.twitterapi.FinalFramework.model.AccountClass;
import com.example.twitterapi.FinalFramework.model.Variables;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Data;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;
import java.util.logging.Logger;

@Service
public class SearchTweetService {
    Logger logger = Logger.getLogger(SearchTweetService.class.getName());
    private final RestTemplate restTemplate;
    private final TwitterConfig twitterConfig;

    public SearchTweetService(RestTemplate restTemplate, TwitterConfig twitterConfig) {
        this.restTemplate = restTemplate;
        this.twitterConfig = twitterConfig;
    }

    public String searchTweets(String account, String query) {

        // Load credentials
        //Map<String, String> credentials = loadCredentialService.loadCredentials(true);
        //Map<String, String> yamlVars = twitterConfig.toMap();
        //String bearerToken = yamlVars.get("bearerToken");

        Map<String, String> credentials = getAccountCredentials(account);
        String bearerToken = credentials.get("bearer-token");

        if (bearerToken == null) {
            throw new IllegalStateException("Bearer token not available.");
        }

        // Example: Use bearerToken in a curl-like request
        String endpoint = credentials.get("endpoint");
        String searchUrl = String.format("%s/recent?query=%s", endpoint, query);
        logger.info("url "+searchUrl);
        logger.info("bearerToken "+bearerToken);

        // Set up headers
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.set("Authorization", "Bearer " + bearerToken);

        org.springframework.http.HttpEntity<Void> requestEntity = new org.springframework.http.HttpEntity<>(headers);

        // Make the API call
        org.springframework.http.ResponseEntity<String> response = restTemplate.exchange(
                searchUrl,
                org.springframework.http.HttpMethod.GET,
                requestEntity,
                String.class
        );

        return response.getBody();
    }

    public Map<String, String> getAccountCredentials(String accountName) {
        return twitterConfig.getAccountConfig(accountName);
    }

    public AccountClass MapAccountCredentialsToClass(String accountName) {
        Map<String, String> stringStringMap= twitterConfig.getAccountConfig(accountName);
        AccountClass accountClass=new AccountClass();
        accountClass.setAccountType(stringStringMap.get("account-type"));
        accountClass.setBearerToken(stringStringMap.get("bearer-token"));
        accountClass.setConsumerKey(stringStringMap.get("consumer-key"));
        accountClass.setConsumerSecret(stringStringMap.get("consumer-secret"));
        accountClass.setAccessToken(stringStringMap.get("access_token"));
        accountClass.setAccessTokenSecret(stringStringMap.get("Access_Token_Secret"));
        return accountClass;
    }

    public static void main(String[] args) {
        Account account =new Account();
        account.setName("my name");
        System.out.println("name is "+account.getName());
    }

    /*@Data
    private static class Account {
        private String name;
    }*/

    public static class Account {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    public Variables mapVariablesToClass(String accountName) {
        Map<String, String> stringStringMap= twitterConfig.getAccountConfig(accountName);
        Variables variables=new Variables();
        variables.setUserId(stringStringMap.get("user_id"));
        variables.setTwitterId(stringStringMap.get("twitter_id"));
        return variables;
    }

    /*      variables:
        user_id: "1871635296359440385"
        twitter_id: "1871284409481269597"*/

    private void sendErrorResponse(HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        out.flush();
    }
}
