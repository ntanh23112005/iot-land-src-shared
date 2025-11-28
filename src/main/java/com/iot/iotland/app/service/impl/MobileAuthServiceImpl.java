package com.iot.iotland.app.service.impl;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.iot.iotland.app.service.MobileAuthService;
import com.iot.iotland.auth.dto.request.LoginRequestDto;
import com.iot.iotland.auth.dto.response.AuthResult;
import com.iot.iotland.auth.dto.response.LoginResponseDto;
import com.iot.iotland.auth.dto.response.UserAuthResponseDto;
import com.iot.iotland.auth.security.JwtUtil;
import com.iot.iotland.auth.service.UserAuthService;
import com.iot.iotland.common.enums.ErrorCode;
import com.iot.iotland.common.handlers.ApiResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MobileAuthServiceImpl implements MobileAuthService {
    private final JwtUtil jwtUtil;
    private final UserAuthService userAuthService;

    @Override
    public ResponseEntity<?> login(LoginRequestDto req) {
        String username = req.getUsername();
        String password = req.getPassword();

        // Kiểm tra username và password
        if (!userAuthService.checkLoginByUserNameAndPassword(username, password)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error(
                            "Tên đăng nhập hoặc mật khẩu không chính xác",
                            HttpStatus.UNAUTHORIZED,
                            Map.of("error", "INVALID_CREDENTIALS")
                    ));
        }

        // Lấy roleId
        Integer roleId = userAuthService.getRoleIdByUserName(username);
        if (roleId == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error(
                            "Tài khoản đã bị khóa hoặc vô hiệu hóa",
                            HttpStatus.FORBIDDEN,
                            Map.of("error", "ACCOUNT_LOCKED")
                    ));
        }

        // Tạo tokens
        String accessToken = jwtUtil.generateAccessToken(username, roleId);
        String refreshToken = jwtUtil.generateRefreshToken(username, roleId);
//        UserAuthResponseDto loggedUser = userAuthService.findUserByUserName(username);

        // Response cho mobile
        LoginResponseDto token = new LoginResponseDto();
        token.setAccessToken(accessToken);
        token.setRefreshToken(refreshToken);

//        AuthResult authResult = new AuthResult(token, null);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(token, "Đăng nhập thành công"));
    }

    @Override
    public ResponseEntity<?> refresh(String token) {
        if (token == null || !jwtUtil.isValid(token)) {
            return buildErrorResponse(HttpStatus.UNAUTHORIZED, ErrorCode.INVALID_REFRESH_TOKEN);
        }

        String username = jwtUtil.getUsernameFromToken(token);
        int roleId = jwtUtil.getRoleIdFromToken(token);
        String newAccessToken = jwtUtil.generateAccessToken(username, roleId);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(
                        Map.of("accessToken", newAccessToken),
                        "Làm mới token thành công"
                ));
    }

    @Override
    public ResponseEntity<?> logout() {
        ResponseCookie cookie = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .path("/api/v1/app/auth/refresh")
                .maxAge(0)
                .build();

        return ResponseEntity.status(HttpStatus.OK)
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.success(
                        Map.of("logoutAt", LocalDateTime.now()),
                        "Đăng xuất thành công"
                ));
    }

    @Override
    public ResponseEntity<?> getUserInfo(String token) {
        if (token == null || token.isEmpty()) {
            return buildErrorResponse(HttpStatus.UNAUTHORIZED, ErrorCode.INVALID_TOKEN);
        }

        if (!jwtUtil.isValid(token)) {
            return buildErrorResponse(HttpStatus.UNAUTHORIZED, ErrorCode.INVALID_TOKEN);
        }

        String username = jwtUtil.getUsernameFromToken(token);
        UserAuthResponseDto user = userAuthService.findUserByUserName(username);

        if (user == null) {
            return buildErrorResponse(HttpStatus.NOT_FOUND, ErrorCode.USER_NOT_FOUND);
        }

        // Loại bỏ password trong response (bảo mật)
        user.setPassword(null);

        return ResponseEntity.ok(ApiResponse.success(user, "Lấy thông tin người dùng thành công"));
    }

    @Override
    public ResponseEntity<?> getUserProfile(String token) {
        if (token == null || token.isEmpty()) {
            return buildErrorResponse(HttpStatus.UNAUTHORIZED, ErrorCode.INVALID_TOKEN);
        }

        if (!jwtUtil.isValid(token)) {
            return buildErrorResponse(HttpStatus.UNAUTHORIZED, ErrorCode.INVALID_TOKEN);
        }

        String username = jwtUtil.getUsernameFromToken(token);
        UserAuthResponseDto user = userAuthService.findUserByUserName(username);

        if (user == null) {
            return buildErrorResponse(HttpStatus.NOT_FOUND, ErrorCode.USER_NOT_FOUND);
        }

        // Loại bỏ password trong response
        user.setPassword(null);

        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Get user profile successful")
                .data(user)
                .build());
    }

    @Override
    public String getUsernameFromAccessToken(String token) {
        return jwtUtil.getUsernameFromToken(token);
    }

    private ResponseEntity<?> buildErrorResponse(HttpStatus status, ErrorCode errorCode) {
        return ResponseEntity.status(status)
                .body(ApiResponse.error(
                        errorCode.getMessage(),
                        status,
                        Map.of(
                                "errorCode", errorCode.getCode(),
                                "error", errorCode.name()
                        )
                ));
    }
}

