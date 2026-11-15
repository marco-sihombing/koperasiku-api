package com.example.koperasiku_api.auth.dto;

import java.util.List;

public record LoginResponse(
        String message,
        String accessToken,
        String tokenType,
        long expiresIn,
        String username,
        List<String> roles
) {}