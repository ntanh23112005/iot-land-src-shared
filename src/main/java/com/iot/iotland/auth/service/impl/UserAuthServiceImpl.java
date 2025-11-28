package com.iot.iotland.auth.service.impl;

import com.iot.iotland.auth.converter.UserAuthConverter;
import com.iot.iotland.auth.dto.response.UserAuthResponseDto;
import com.iot.iotland.auth.mapper.UserAuthMapper;
import com.iot.iotland.auth.service.UserAuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserAuthServiceImpl implements UserAuthService {

    private final UserAuthMapper userAuthMapper;
    private final PasswordEncoder passwordEncoder;

    public UserAuthServiceImpl(UserAuthMapper userAuthMapper, PasswordEncoder passwordEncoder) {
        this.userAuthMapper = userAuthMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserAuthResponseDto findUserByUserName(String userName) {
        UserAuthResponseDto userAuthResponseDto = UserAuthConverter.toDto(userAuthMapper.findUserByUsername(userName));
        return userAuthResponseDto;
    }

    @Override
    public boolean checkLoginByUserNameAndPassword(String userName, String password) {
        UserAuthResponseDto userAuthResponseDto = UserAuthConverter.toDto(userAuthMapper.findUserByUsername(userName));
        if (userAuthResponseDto == null) {
            return false;
        }
        return passwordEncoder.matches(password, userAuthResponseDto.getPassword());
    }

    @Override
    public Integer getRoleIdByUserName(String userName) {
        Integer roleId = userAuthMapper.getRoleIdByUsername(userName);
        if (roleId == null) {
            return null;
        }
        return userAuthMapper.getRoleIdByUsername(userName);
    }
}
