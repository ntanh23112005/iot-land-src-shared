package com.iot.iotland.auth.service;

import com.iot.iotland.auth.dto.request.LoginRequestDto;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface AuthService {

    /**
     * Login with username and password
     * @param LoginRequestDto (username, password)
     * @return ResponseEntity (token + user)
     * */
    ResponseEntity<?> login(LoginRequestDto loginRequestDto);

    /**
     * Get new accessToken with refreshToken
     * @param String accesstoken
     * @return ResponseEntity (new accessToken)
     * */
    ResponseEntity<?> refresh(String token);

    /**
     * Logout: delete access - refresh token
     * */
    ResponseEntity<?> logout();

    /**
     * Get username from accessToken
     * @param String accessToken
     * @return String username of user
     * */
    String getUsernameFromAccessToken(String token);
}
