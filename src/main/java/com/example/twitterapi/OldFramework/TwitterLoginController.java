package com.example.twitterapi.OldFramework;

import com.example.twitterapi.NewFrameWork.TwitterService;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.net.URISyntaxException;

/*
@RestController
@RequestMapping("/twitterOld")
public class TwitterLoginController {

    private final TwitterLoginService loginService;
    @Autowired TwitterService twitterService;

    public TwitterLoginController(TwitterLoginService loginService) {
        this.loginService = loginService;
    }

    @GetMapping("/rules")
    public String manageRules() {
        var rules = twitterService.getRules();
        twitterService.deleteRules(rules);
        twitterService.setRules();
        return "Rules updated!";
    }

    @GetMapping("/stream")
    public String streamTweets() {
        twitterService.streamTweets();
        return "Stream started!";
    }
    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String username, @RequestParam String password) throws URISyntaxException, JsonProcessingException {
        return loginService.login(email, username, password);
    }
}
*/
