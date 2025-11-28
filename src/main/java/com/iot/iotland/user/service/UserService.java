package com.iot.iotland.user.service;

import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.user.dto.request.UserRequestDto;
import com.iot.iotland.user.dto.response.UserResponseDto;

public interface UserService {

    PageResponse<UserResponseDto> findAllPaged(
            Integer userId
            , String username
            , String hoVaTen
            , String email
            , String phoneNumber
            , Integer roleId
            , Boolean status
            , Boolean isActive
            , Boolean isDeleted
            , String codeIotUser
            , int page
            , int size
    );

    UserResponseDto createUser(UserRequestDto request);

    UserResponseDto updateUser(Integer id, UserRequestDto request);

    int deleteUser(Integer id);

    UserResponseDto findById(Integer id);

    UserResponseDto findByPhone(Integer id);

    UserResponseDto findByUserName(String username);
}
