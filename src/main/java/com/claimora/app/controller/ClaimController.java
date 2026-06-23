package com.claimora.app.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/app")
public class HomeController {
    @Value("${spring.application.name:defaultApp}")
    private String appName;

    @Value("${info.app.version}")
    private String appVersion;

    @GetMapping("/name")
    public String getAppName() {
        return "Current application name: " + appName;
    }

    @GetMapping("/version")
    public String getAppVersion() {
        return "Current application name: " + appVersion;
    }
}
