package com.leansofx.qaserviceuser.model;

public record PatientUser(
        String id,
        String username,
        String passwordHash,
        String displayName,
        String birthday,
        String phone,
        String createdAt) {

    public PatientUserDto toDto() {
        return new PatientUserDto(id, username, displayName, birthday, phone);
    }
}
