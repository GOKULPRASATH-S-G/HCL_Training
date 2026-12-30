package com.hcl.day38.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class SecureController {
    @GetMapping("/secure")
    public Map<String, String> secure(Authentication authentication) {
        return Map.of("message", "You accessed a protected endpoint",
                "username", authentication.getName());
    }
}
