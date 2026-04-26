package com.bank.authservice.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/customer/dashboard")
    public String dashboard(Authentication authentication) {
        return "Welcome customer: " + authentication.getName();
    }
}