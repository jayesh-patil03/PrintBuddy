package com.printbuddy.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Protected endpoint for demonstrating shopkeeper-only authorization. */
@RestController
@RequestMapping("/api/shop")
public class ShopHealthController {

    @GetMapping("/health")
    public Map<String, String> health() {
        // SecurityConfig allows this endpoint only for ROLE_SHOPKEEPER.
        return Map.of("status", "UP", "message", "Shopkeeper access granted");
    }
}