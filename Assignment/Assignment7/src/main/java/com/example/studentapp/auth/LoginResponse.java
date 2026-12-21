package com.example.studentapp.auth;

public record LoginResponse(String token, String type, long expiresInMs) {}
