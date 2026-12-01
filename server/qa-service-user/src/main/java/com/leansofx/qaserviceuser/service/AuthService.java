package com.leansofx.qaserviceuser.service;

import com.leansofx.qaserviceuser.model.AuthResponse;
import com.leansofx.qaserviceuser.model.AuthToken;
import com.leansofx.qaserviceuser.model.LoginRequest;
import com.leansofx.qaserviceuser.model.PatientUser;
import com.leansofx.qaserviceuser.model.PatientUserDto;
import com.leansofx.qaserviceuser.model.RegisterRequest;
import com.leansofx.qaserviceuser.store.TokenStore;
import com.leansofx.qaserviceuser.store.UserStore;
import com.leansofx.qaserviceuser.util.PasswordHasher;
import com.leansofx.qaserviceuser.util.Tokens;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class AuthService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]{3,30}$");

    private final UserStore userStore;
    private final TokenStore tokenStore;

    @Value("${qa.auth.token-ttl-hours:24}")
    private long tokenTtlHours;

    public AuthService(UserStore userStore, TokenStore tokenStore) {
        this.userStore = userStore;
        this.tokenStore = tokenStore;
    }

    public AuthResponse register(RegisterRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请求体不能为空");
        }
        String username = trim(request.username());
        String password = request.password();
        String displayName = trim(request.displayName());
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "用户名需为 3-30 位字母、数字或下划线");
        }
        if (password == null || password.length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "密码长度不能少于 6 位");
        }
        if (displayName.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "姓名不能为空");
        }
        if (userStore.findByUsername(username).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "用户名已被注册");
        }
        PatientUser user = new PatientUser(
                "patient-" + UUID.randomUUID().toString().replace("-", ""),
                username,
                PasswordHasher.hash(password),
                displayName,
                trim(request.birthday()),
                trim(request.phone()),
                null);
        userStore.save(user);
        return issueToken(user);
    }

    public AuthResponse login(LoginRequest request) {
        if (request == null || isBlank(request.username()) || isBlank(request.password())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "用户名和密码不能为空");
        }
        PatientUser user = userStore.findByUsername(request.username().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户名或密码错误"));
        if (!PasswordHasher.verify(request.password(), user.passwordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        return issueToken(user);
    }

    public PatientUserDto currentUser(String authorization) {
        AuthToken token = tokenStore.find(extractToken(authorization))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "登录已过期，请重新登录"));
        return userStore.findById(token.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户不存在"))
                .toDto();
    }

    public void logout(String authorization) {
        tokenStore.delete(extractToken(authorization));
    }

    private AuthResponse issueToken(PatientUser user) {
        String token = Tokens.generate();
        tokenStore.save(new AuthToken(
                token, user.id(), user.username(),
                Instant.now().plus(tokenTtlHours, ChronoUnit.HOURS)));
        return new AuthResponse(token, user.toDto());
    }

    private String extractToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "缺少 Bearer Token");
        }
        String token = authorization.substring("Bearer ".length()).trim();
        if (token.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "缺少 Bearer Token");
        }
        return token;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
