package com.leansofx.qaserviceuser.model;

import java.util.List;

public record DoctorDto(
        String id,
        String username,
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
}
