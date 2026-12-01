package com.leansofx.qaserviceuser.controller;

import com.leansofx.qaserviceuser.model.DoctorDto;
import com.leansofx.qaserviceuser.model.DoctorLoginResponse;
import com.leansofx.qaserviceuser.model.LoginRequest;
import com.leansofx.qaserviceuser.service.DoctorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public List<DoctorDto> listDoctors() {
        return doctorService.listDoctors();
    }

    @GetMapping("/active")
    public List<DoctorDto> listActiveDoctors() {
        return doctorService.listActiveDoctors();
    }

    @PostMapping("/login")
    public DoctorLoginResponse login(@RequestBody LoginRequest request) {
        return doctorService.login(request);
    }
}
