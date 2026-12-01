package com.leansofx.qaserviceuser.model;

public record PatientUserDto(
        String id,
        String username,
        String displayName,
        String birthday,
        String phone) {
}
