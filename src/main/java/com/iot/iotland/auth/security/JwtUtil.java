package com.iot.iotland.auth.security;

import io.jsonwebtoken.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String jwtSecret;

    private final long ACCESS_EXP =  7 * 24 * 60 * 60 * 1000; // 7 Days
    private final long REFRESH_EXP = 7 * 24 * 60 * 60 * 1000; // 7 Days


    /**
     * Generate token (access, refresh) with jwts
     * @param String userName
     * @param int roleId
     * @param long expiration: time of exits
     * @return String key of jwt
     * */
    public String generateToken(String userName, int roleId, long expiration) {
        return Jwts.builder()
                .setSubject(userName)
                .claim("roleId", String.valueOf(roleId))
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(SignatureAlgorithm.HS256, jwtSecret)
                .compact();
    }

    /**
     * Generate access token with jwts
     * @param String userName
     * @param int roleId
     * @return String key of jwts
     * */
    public String generateAccessToken(String userName, int roleId) {
        return generateToken(userName, roleId, ACCESS_EXP);
    }

    /**
     * Generate refresh token with jwts
     * @param String userName
     * @param int roleId
     * @return String key of jwts
     * */
    public String generateRefreshToken(String userName, int roleId) {
        return generateToken(userName, roleId, REFRESH_EXP);
    }

    /**
     * Validate token was valid
     * @param String token: token (access-refresh)
     * @return boolean (true if valid)
     * */
    public boolean isValid(String token) {
        try {
            Jwts.parser().setSigningKey(jwtSecret).build().parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }

    /**
     * Get username of user from token
     * @param String token: token (access-refresh)
     * @return String username of user
     * */
    public String getUsernameFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(jwtSecret)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    /**
     * Get roleId of user from token
     * @param String token: token (access-refresh)
     * @return String roleId
     * */
    public int getRoleIdFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(jwtSecret)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .get("roleId", Integer.class);
    }
}