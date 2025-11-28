package com.iot.iotland.auth.service.impl;

import java.time.Duration;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.iot.iotland.auth.dto.request.LoginRequestDto;
import com.iot.iotland.auth.dto.response.AuthResult;
import com.iot.iotland.auth.dto.response.LoginResponseDto;
import com.iot.iotland.auth.dto.response.UserAuthResponseDto;
import com.iot.iotland.auth.security.JwtUtil;
import com.iot.iotland.auth.service.AuthService;
import com.iot.iotland.auth.service.UserAuthService;
import com.iot.iotland.common.enums.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final JwtUtil jwtUtil;
    private final UserAuthService userAuthService;

    @Override
    public ResponseEntity<AuthResult> login(LoginRequestDto req) {
        String username = req.getUsername();
        String password = req.getPassword();

        if (!userAuthService.checkLoginByUserNameAndPassword(username, password)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Integer roleId = userAuthService.getRoleIdByUserName(username);
        if (roleId == null) {
            return ResponseEntity.status(HttpStatus.LOCKED).build();
        }

        String accessToken = jwtUtil.generateAccessToken(username, roleId);
        String refreshToken = jwtUtil.generateRefreshToken(username, roleId);
        UserAuthResponseDto loggedUser = userAuthService.findUserByUserName(username);

        LoginResponseDto token = new LoginResponseDto();
        token.setAccessToken(accessToken);
        token.setRefreshToken(refreshToken);

        return ResponseEntity.ok(new AuthResult(token, loggedUser));
    }


    @Override
    public ResponseEntity<?> refresh(String token) {
        if (token == null || !jwtUtil.isValid(token)) {
            return buildErrorResponse(HttpStatus.UNAUTHORIZED, ErrorCode.INVALID_REFRESH_TOKEN);
        }

        String email = jwtUtil.getUsernameFromToken(token);
        int roleId = jwtUtil.getRoleIdFromToken(token);
        String newAccessToken = jwtUtil.generateAccessToken(email, roleId);

        return ResponseEntity.ok(Map.of("accessToken", newAccessToken));
    }

    @Override
    public ResponseEntity<?> logout() {
        ResponseCookie cookie = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .path("/api/auth/refresh")
                .maxAge(0)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(Map.of(
                        "message", ErrorCode.LOGOUT_SUCCESS.getMessage(),
                        "success", true
                ));
    }


    private ResponseEntity<?> buildErrorResponse(HttpStatus status, ErrorCode errorCode) {
        return ResponseEntity.status(status)
                .body(Map.of(
                        "message", errorCode.getMessage(),
                        "code", errorCode.getCode(),
                        "success", false
                ));
    }

    private ResponseCookie createRefreshTokenCookie(String refreshToken) {
        return ResponseCookie.from("refreshToken", refreshToken)
                .httpOnly(true)
                .path("/api/v1/auth/refresh")
                .maxAge(Duration.ofDays(7))
                .build();
    }

    private Map<String, Object> createLoginResponse(String accessToken, UserAuthResponseDto user) {
        return Map.of(
                "accessToken", accessToken,
                "user", user,
                "success", true,
                "message", ErrorCode.LOGIN_SUCCESS.getMessage()
        );
    }

    private Map<String, Object> createAccountResponse(UserAuthResponseDto user) {
        return Map.of(
                "message", ErrorCode.GET_ACCOUNT_SUCCESS.getMessage(),
                "success", true,
                "data", user
        );
    }

    @Override
    public String getUsernameFromAccessToken(String token) {
        return jwtUtil.getUsernameFromToken(token);
    }

}


