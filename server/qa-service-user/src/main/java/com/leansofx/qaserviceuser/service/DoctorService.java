package com.leansofx.qaserviceuser.service;

import com.leansofx.qaserviceuser.model.Doctor;
import com.leansofx.qaserviceuser.model.DoctorDto;
import com.leansofx.qaserviceuser.model.DoctorLoginResponse;
import com.leansofx.qaserviceuser.model.LoginRequest;
import com.leansofx.qaserviceuser.model.AuthToken;
import com.leansofx.qaserviceuser.store.DoctorStore;
import com.leansofx.qaserviceuser.store.TokenStore;
import com.leansofx.qaserviceuser.util.PasswordHasher;
import com.leansofx.qaserviceuser.util.Tokens;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class DoctorService {

    private final DoctorStore doctorStore;
    private final TokenStore tokenStore;

    @Value("${qa.auth.token-ttl-hours:24}")
    private long tokenTtlHours;

    public DoctorService(DoctorStore doctorStore, TokenStore tokenStore) {
        this.doctorStore = doctorStore;
        this.tokenStore = tokenStore;
    }

    public List<DoctorDto> listDoctors() {
        return doctorStore.findAll().stream().map(Doctor::toDto).toList();
    }

    public List<DoctorDto> listActiveDoctors() {
        return doctorStore.findAll().stream()
                .filter(Doctor::isActive)
                .map(Doctor::toDto)
                .toList();
    }

    public DoctorLoginResponse login(LoginRequest request) {
        if (request == null || isBlank(request.username()) || isBlank(request.password())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "用户名和密码不能为空");
        }
        Doctor doctor = doctorStore.findByUsername(request.username().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户名或密码错误"));
        if (!PasswordHasher.verify(request.password(), doctor.passwordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        String token = Tokens.generate();
        tokenStore.save(new AuthToken(
                token, doctor.id(), doctor.username(),
                Instant.now().plus(tokenTtlHours, ChronoUnit.HOURS)));
        return new DoctorLoginResponse(token, doctor.toDto());
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
