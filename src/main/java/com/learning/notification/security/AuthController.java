package com.learning.notification.security;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @PostMapping("/token")
    public Map<String, String> generateToken(@RequestParam Long userId) {
        String token = JwtUtil.generateToken(userId);
        return Map.of("token", token);
    }
}
