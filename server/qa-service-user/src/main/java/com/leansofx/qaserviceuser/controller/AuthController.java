package com.leansofx.qaserviceuser.controller;

import com.leansofx.qaserviceuser.model.AuthResponse;
import com.leansofx.qaserviceuser.model.LoginRequest;
import com.leansofx.qaserviceuser.model.MessageResponse;
import com.leansofx.qaserviceuser.model.PatientUserDto;
import com.leansofx.qaserviceuser.model.RegisterRequest;
import com.leansofx.qaserviceuser.service.AuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public PatientUserDto me(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return authService.currentUser(authorization);
    }

    @PostMapping("/logout")
    public MessageResponse logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        authService.logout(authorization);
        return new MessageResponse("已退出登录");
    }
}
