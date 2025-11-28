package com.iot.iotland.app.service;

import com.iot.iotland.auth.dto.request.LoginRequestDto;
import org.springframework.http.ResponseEntity;

public interface MobileAuthService {

    /**
     * Mobile Login with username and password
     * @param LoginRequestDto (username, password)
     * @return ResponseEntity (token + user)
     */
    ResponseEntity<?> login(LoginRequestDto loginRequestDto);

    /**
     * Get new accessToken with refreshToken
     * @param String token
     * @return ResponseEntity (new accessToken)
     */
    ResponseEntity<?> refresh(String token);

    /**
     * Logout: delete access - refresh token
     * @return ResponseEntity (success message)
     */
    ResponseEntity<?> logout();

    /**
     * Get user info from access token
     * @param String token
     * @return ResponseEntity (user info)
     */
    ResponseEntity<?> getUserInfo(String token);

    /**
     * Get user profile from access token
     * @param String token
     * @return ResponseEntity (user profile)
     */
    ResponseEntity<?> getUserProfile(String token);

    /**
     * Get username from accessToken
     * @param String accessToken
     * @return String username of user
     */
    String getUsernameFromAccessToken(String token);
}

