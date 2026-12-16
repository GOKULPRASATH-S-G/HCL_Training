package com.hcl.shelter.controller;

import com.hcl.shelter.config.AppProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class ShelterController {

    private final AppProperties appProperties;

    public ShelterController(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @GetMapping("/api/shelter")
    public String getShelterMessage() {
        return "Welcome to Shelter Service!- DevTools test";
    }

    @GetMapping("/api/shelter/config")
    public Map<String, Object> getShelterConfig() {
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("name", appProperties.getName());
        config.put("version", appProperties.getVersion());
        config.put("maxPets", appProperties.getMaxPets());
        return config;
    }

    @GetMapping("/api/shelter/environment")
    public Map<String, String> getShelterEnvironment() {
        Map<String, String> envDetails = new LinkedHashMap<>();
        envDetails.put("environment", appProperties.getEnvironment());
        envDetails.put("message", appProperties.getMessage());
        return envDetails;
    }
}
