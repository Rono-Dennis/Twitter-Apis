package com.example.twitterapi;

import com.example.twitterapi.FinalFramework.OAuthSignatureGenerator;
import com.example.twitterapi.NewFrameWork.TwitterSearch.TwitterConfig;
import com.example.twitterapi.OldFramework.TwitterLoginService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(TwitterConfig.class)
public class TwitterApiApplication implements CommandLineRunner {

    private final OAuthSignatureGenerator oAuthSignatureGenerator;
    @Value("${twitter.email}")
    private String email;
    @Value("${twitter.username}")
    private String username;
    @Value("${twitter.password}")
    private String password;

    public static final String TUJI_MAN="tuji_man";
    public static final String AMKENYAN="amkenyann";
    public static final String INSPRING="inSpring";
    public static final String RONENNI="ronenni";
    public static final String UP_UP_CHELSEA="up_up_chelsea";
    public static final String BRITTANYTOLMAN="brittanyTolman47";
    public static final String VARIABLES="variables";
    public static final String DEFAULT_ACCOUNT="default";
    public static final String QUERY="from:man_tuji8006";
    public static final String ADDITIONAL_TEXT="What is going on here";

    public TwitterApiApplication(OAuthSignatureGenerator oAuthSignatureGenerator) {
        this.oAuthSignatureGenerator = oAuthSignatureGenerator;
    }

    public static void main(String[] args) {
        SpringApplication.run(TwitterApiApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        Runnable loginRunnable = getLoginRunnable();
        new Thread(loginRunnable).start();
    }

    private Runnable getLoginRunnable() {
        return () -> {
            try {
                TwitterLoginService loginService = new TwitterLoginService();
                //loginService.login(username, password);
                //loginService.login(email,username, password);
                //oAuthSignatureGenerator.signatureGenerator();
                System.out.println("Login successful for user: " + username);
            } catch (Exception e) {
                e.printStackTrace();
            }
        };
    }
}

