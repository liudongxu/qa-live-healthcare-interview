package com.leansofx.qaserviceuser.model;

public record RegisterRequest(
        String username,
        String password,
        String displayName,
        String birthday,
        String phone) {
}
