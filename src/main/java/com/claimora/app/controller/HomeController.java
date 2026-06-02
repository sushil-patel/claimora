package com.claimora.app.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    @Value("${spring.application.name:defaultApp}")
    private String appName;

    @GetMapping("/name")
    public String getAppName() {
        return "Current application name: " + appName;
    }
}
