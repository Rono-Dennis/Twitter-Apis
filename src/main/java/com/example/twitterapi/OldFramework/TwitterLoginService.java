package com.example.twitterapi.OldFramework;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

@Service
@NoArgsConstructor
@RequiredArgsConstructor
public class TwitterLoginService {

    Logger logger =Logger.getLogger(TwitterLoginService.class.getName());
    @Value("${twitter.api.base-url}")
    private String baseUrl;
    @Value("${twitter.api.bearer-token}")
    private String bearerToken;

    @Value("${twitter.username}")
    private String username;

    @Value("${twitter.password}")
    private String password;
    RestTemplate restTemplate =new RestTemplate();

    public void login(String username, String password) {
        try {
            String url = "https://api.twitter.com/1.1/onboarding/task.json"; // Example URL

            // Headers setup
            HttpHeaders headers = new HttpHeaders();
            headers.set("authorization", "Bearer YOUR_BEARER_TOKEN");
            headers.setContentType(MediaType.APPLICATION_JSON);

            // JSON body
            JSONObject body = new JSONObject();
            body.put("flow_name", "login");
            body.put("input_flow_data", new JSONObject().put("flow_context", new JSONObject()
                    .put("debug_overrides", new JSONObject())
                    .put("start_location", new JSONObject().put("location", "splash_screen"))));
            body.put("subtask_versions", new JSONObject());

            HttpEntity<String> requestEntity = new HttpEntity<>(body.toString(), headers);

            // Make POST request
            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);

            // Handle response
            if (response.getStatusCode().is2xxSuccessful()) {
                logger.info("Login successful for user: " + username);
            } else {
                logger.info("Failed to login for user: " + username);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public String login(String email, String username, String password) throws URISyntaxException, JsonProcessingException {
        // Step 1: Initialize Guest Token
        //String guestToken = initGuestToken();

        //submitCurlRequest();

        // Step 2: Perform Login Flow Steps
        //String flowToken = startLoginFlow(guestToken);

        // Step 3: Submit Username
        //flowToken = submitUsername(flowToken, username);

        // Step 4: Submit Password
        //flowToken = submitPassword(flowToken, password);

        // Step 5: Handle Optional Challenges (email/duplication checks)
        return "Login flow completed. Token: "; //+ flowToken;
    }

    public String initGuestToken() {
        HttpURLConnection connection = null;
        try {
            // URL for the API endpoint
            URL url = new URL("https://api.twitter.com/1.1/guest/activate.json");

            // Setup the connection
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Authorization", "Bearer "+bearerToken);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Cookie", "guest_id=v1%3A173428634841156007; guest_id_ads=v1%3A173428634841156007; guest_id_marketing=v1%3A173428634841156007; personalization_id=\"v1_6uo7cFOw8ee0IzeGCZENCg==\"");
            connection.setDoOutput(true);

            // Execute the request
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line).append("\n");
                }
                reader.close();

                // Convert the response to a valid JSON object
                String responseString = response.toString().trim();
                JSONObject jsonResponse = new JSONObject(responseString);
                String guest_token=jsonResponse.getString("guest_token");
                logger.info("guest_token "+guest_token);

                // Return the guest token from the JSON object
                return guest_token;
            } else {
                throw new IOException("Failed to get a valid response: " + responseCode);
            }

        } catch (IOException | JSONException e) {
            e.printStackTrace();
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }


    public String startLoginFlowNew(String guestToken) {
        HttpURLConnection connection = null;
        try {
            // URL for the API endpoint
            URL url = new URL("https://api.twitter.com" + "/1.1/onboarding/task.json?flow_name=login");

            // Setup the connection
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Authorization", "Bearer " + bearerToken);
            connection.setRequestProperty("x-guest-token", guestToken);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);

            // Prepare the JSON payload
            Map<String, Object> payload = new HashMap<>();
            payload.put("input_flow_data", Map.of(
                    "flow_context", Map.of(
                            "debug_overrides", new HashMap<>(),
                            "start_location", Map.of("location", "splash_screen")
                    )
            ));
            payload.put("subtask_versions", new HashMap<>());

            // Convert payload to JSON string
            String jsonInputString = new JSONObject(payload).toString();

            // Write the request payload
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            // Execute the request
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line).append("\n");
                }
                reader.close();

                // Convert the response to a valid JSON object
                String responseString = response.toString().trim();
                JSONObject jsonResponse = new JSONObject(responseString);
                String flow_token =jsonResponse.getString("flow_token");
                logger.info("flow_token "+flow_token);

                // Return the flow token from the JSON object
                return flow_token;
            } else {
                throw new IOException("Failed to get a valid response: " + responseCode);
            }

        } catch (IOException | JSONException e) {
            e.printStackTrace();
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }


    private String startLoginFlow(String guestToken) {
        String url = "https://api.twitter.com"  + "/1.1/onboarding/task.json?flow_name=login";
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(bearerToken);
        headers.set("x-guest-token", guestToken);
        headers.set("Content-Type", "application/json");

        Map<String, Object> payload = new HashMap<>();
        payload.put("input_flow_data", Map.of(
                "flow_context", Map.of(
                        "debug_overrides", new HashMap<>(),
                        "start_location", Map.of("location", "splash_screen")
                )
        ));
        payload.put("subtask_versions", new HashMap<>());

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
        logger.info("headers "+headers);
        logger.info("url "+url);
        logger.info("request "+request);
        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
        logger.info("flow_token "+response.getBody().get("flow_token"));

        return (String) response.getBody().get("flow_token");
    }

    private String submitUsername(String flowToken, String username) {
        String url = "https://api.twitter.com"  + "/1.1/onboarding/task.json";
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(bearerToken);
        headers.set("Content-Type", "application/json");

        Map<String, Object> payload = new HashMap<>();
        payload.put("flow_token", flowToken);
        payload.put("subtask_inputs", new Map[]{
                Map.of(
                        "subtask_id", "LoginEnterUserIdentifierSSO",
                        "settings_list", Map.of(
                                "setting_responses", new Map[]{
                                        Map.of(
                                                "key", "user_identifier",
                                                "response_data", Map.of("text_data", Map.of("result", username))
                                        )
                                },
                                "link", "next_link"
                        )
                )
        });

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
        logger.info("headers "+headers);
        logger.info("url "+url);
        logger.info("request "+request);
        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
        logger.info("flow_token "+response.getBody().get("flow_token"));

        return (String) response.getBody().get("flow_token");
    }

    private String submitPassword(String flowToken, String password) {
        String url = baseUrl + "/1.1/onboarding/task.json";
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(bearerToken);
        headers.set("Content-Type", "application/json");

        Map<String, Object> payload = new HashMap<>();
        payload.put("flow_token", flowToken);
        payload.put("subtask_inputs", new Map[]{
                Map.of(
                        "subtask_id", "LoginEnterPassword",
                        "enter_password", Map.of(
                                "password", password,
                                "link", "next_link"
                        )
                )
        });

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

        return (String) response.getBody().get("flow_token");
    }
}

