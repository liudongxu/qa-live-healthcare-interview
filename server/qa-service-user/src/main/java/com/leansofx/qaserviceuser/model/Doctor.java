package com.leansofx.qaserviceuser.model;

import java.util.List;

public record Doctor(
        String id,
        String username,
        String passwordHash,
        String name,
        String nameEn,
        String title,
        String titleEn,
        String department,
        String departmentEn,
        String avatar,
        String experience,
        String experienceEn,
        List<String> specialties,
        List<String> specialtiesEn,
        boolean isActive) {

    public DoctorDto toDto() {
        return new DoctorDto(
                id, username, name, nameEn, title, titleEn, department, departmentEn,
                avatar, experience, experienceEn, specialties, specialtiesEn, isActive);
    }
}
