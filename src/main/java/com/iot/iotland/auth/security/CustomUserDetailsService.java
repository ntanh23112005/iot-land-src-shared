package com.iot.iotland.auth.security;

import com.iot.iotland.auth.dto.response.UserAuthResponseDto;
import com.iot.iotland.auth.service.UserAuthService;


import com.iot.iotland.common.enums.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserAuthService userAuthService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAuthResponseDto userAuthResponseDto = userAuthService.findUserByUserName(username);
        if (userAuthResponseDto == null) {
            throw new UsernameNotFoundException(ErrorCode.NOT_FOUND_USER + username);
        }

        // ROLE_ADMIN, ROLE_USER
        String roleName = userAuthResponseDto.getRoleName().toUpperCase();

        // Return UserDetails
        return org.springframework.security.core.userdetails.User
                .withUsername(userAuthResponseDto.getUsername())
                .password(userAuthResponseDto.getPassword())
                .authorities(roleName)
                .accountLocked(!userAuthResponseDto.getIsActive()) // block account if isActive = false
                .disabled(!userAuthResponseDto.getIsDeleted()) // disable if deleted
                .build();
    }
}
