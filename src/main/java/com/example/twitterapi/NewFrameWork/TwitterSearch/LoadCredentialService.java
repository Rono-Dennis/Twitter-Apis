package com.example.twitterapi.NewFrameWork.TwitterSearch;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class LoadCredentialService {

    private final TwitterConfig twitterConfig;
    private final CredentialService credentialService;

    public LoadCredentialService(TwitterConfig twitterConfig, CredentialService credentialService) {
        this.twitterConfig = twitterConfig;
        this.credentialService = credentialService;
    }

    public Map<String, String> loadCredentials(boolean envOverwrite) {
        //Map<String, String> yamlVars = twitterConfig.toMap();
        //Map<String, String> envVars = CredentialUtils.loadEnvCredentials();
        //Map<String, String> mergedVars = CredentialUtils.mergeCredentials(yamlVars, envVars, envOverwrite);
        //return credentialService.parseCredentials(mergedVars);
        return null;
    }
}
