package com.example.twitterapi.NewFrameWork;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.HmacUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;

public class TwitterAuthUtils {

    public static String generateSignature(String method, String url, Map<String, String> params, String consumerSecret, String tokenSecret) throws Exception {
        // Sort and encode parameters
        String paramString = params.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    try {
                        return urlEncode(entry.getKey()) + "=" + urlEncode(entry.getValue());
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                })
                .collect(Collectors.joining("&"));

        // Create the signature base string
        String baseString = method.toUpperCase() + "&" + urlEncode(url) + "&" + urlEncode(paramString);

        // Create the signing key
        String signingKey = urlEncode(consumerSecret) + "&" + (tokenSecret != null ? urlEncode(tokenSecret) : "");

        // Generate HMAC-SHA1 signature
        return Base64.encodeBase64String(HmacUtils.hmacSha1(signingKey, baseString));
    }

    static String urlEncode(String value) throws Exception {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20").replace("*", "%2A").replace("%7E", "~");
    }
}

