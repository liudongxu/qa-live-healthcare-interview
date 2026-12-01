package com.leansofx.qaserviceuser.model;

import java.time.Instant;

public record AuthToken(
        String token,
        String userId,
        String username,
        Instant expiresAt) {

    public boolean isExpired() {
        return expiresAt == null || expiresAt.isBefore(Instant.now());
    }
}
