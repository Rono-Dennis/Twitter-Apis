package com.example.twitterapi.NewFrameWork.TwitterSearch;

import java.util.HashMap;
import java.util.Map;

public class CredentialUtils {

    public static Map<String, String> mergeCredentials(Map<String, String> yamlVars, Map<String, String> envVars, boolean envOverwrite) {
        if (envOverwrite) {
            yamlVars.putAll(envVars); // Environment vars overwrite YAML vars
        } else {
            envVars.putAll(yamlVars); // YAML vars overwrite environment vars
        }
        return yamlVars;
    }

    public static Map<String, String> loadEnvCredentials() {
        String[] vars = {
                "SEARCHTWEETS_ENDPOINT", "SEARCHTWEETS_ACCOUNT", "SEARCHTWEETS_USERNAME",
                "SEARCHTWEETS_PASSWORD", "SEARCHTWEETS_BEARER_TOKEN", "SEARCHTWEETS_ACCOUNT_TYPE",
                "SEARCHTWEETS_CONSUMER_KEY", "SEARCHTWEETS_CONSUMER_SECRET"
        };
        Map<String, String> envVars = new HashMap<>();
        for (String var : vars) {
            String value = System.getenv(var);
            if (value != null) {
                envVars.put(var.replace("SEARCHTWEETS_", "").toLowerCase(), value);
            }
        }
        return envVars;
    }
}

