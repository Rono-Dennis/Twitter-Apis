package com.example.twitterapi.NewFrameWork.TwitterSearch;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "twitter.search")
public class TwitterConfig {

    private Map<String, Map<String, String>> accounts;

    public Map<String, Map<String, String>> getAccounts() {
        return accounts;
    }

    public void setAccounts(Map<String, Map<String, String>> accounts) {
        this.accounts = accounts;
    }

    public Map<String, String> getAccountConfig(String accountName) {
        if (accounts == null) {
            return accounts.get(accounts.get("default"));//.getOrDefault(accountName, accounts.get("default"));
            //throw new IllegalStateException("Accounts configuration is null.");
        }
        return accounts.getOrDefault(accountName, accounts.get("default"));
    }

    @PostConstruct
    public void logAccounts() {
        System.out.println("Loaded Twitter accounts: " + accounts);
    }
}


