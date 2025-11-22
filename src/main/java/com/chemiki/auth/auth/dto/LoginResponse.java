package com.chemiki.auth.auth.dto;

public record LoginResponse(
        String message,
        String accessToken,   // we also send in cookie, but frontend can read it too if needed
        long expiresIn        // in milliseconds
) {}