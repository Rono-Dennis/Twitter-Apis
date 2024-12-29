package com.example.twitterapi.NewFrameWork;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
//@RequestMapping("/twitter")
public class TwitterController {

    private final TwitterService twitterService;

    public TwitterController(TwitterService twitterService) {
        this.twitterService = twitterService;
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
}

