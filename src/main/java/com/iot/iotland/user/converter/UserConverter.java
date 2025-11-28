package com.iot.iotland.user.converter;

import com.iot.iotland.user.dto.request.UserRequestDto;
import com.iot.iotland.user.dto.response.UserResponseDto;
import com.iot.iotland.user.entity.User;

import java.util.List;
import java.util.stream.Collectors;

public class UserConverter {

    /*** RequestDto -> Entity ***/
    public static User toEntity(UserRequestDto dto) {
        if (dto == null) return null;
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setHoVaTen(dto.getHoVaTen());
        user.setEmail(dto.getEmail());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setStatus(dto.getStatus());
        user.setIsActive(dto.getIsActive());
        user.setIsDeleted(dto.getIsDeleted());
        user.setRoleId(dto.getRoleId());
        user.setCreatedAt(dto.getCreatedAt());
        user.setCreatedBy(dto.getCreatedBy());
        user.setUpdatedAt(dto.getUpdatedAt());
        user.setUpdatedBy(dto.getUpdatedBy());
        return user;
    }

    /*** ResponseDto -> Entity ***/
    public static User toEntity(UserResponseDto dto) {
        if (dto == null) return null;
        User user = new User();
        user.setUserId(dto.getUserId());
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setHoVaTen(dto.getHoVaTen());
        user.setEmail(dto.getEmail());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setStatus(dto.getStatus());
        user.setIsActive(dto.getIsActive());
        user.setIsDeleted(dto.getIsDeleted());
        user.setRoleId(dto.getRoleId());
        user.setCreatedAt(dto.getCreatedAt());
        user.setCreatedBy(dto.getCreatedBy());
        user.setUpdatedAt(dto.getUpdatedAt());
        user.setUpdatedBy(dto.getUpdatedBy());
        user.setCodeIotUser(dto.getCodeIotUser());
        return user;
    }

    /*** Entity -> ResponseDto ***/
    public static UserResponseDto toDto(User user) {
        if (user == null) return null;
        return UserResponseDto.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .password(user.getPassword())
                .hoVaTen(user.getHoVaTen())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .status(user.getStatus())
                .isActive(user.getIsActive())
                .isDeleted(user.getIsDeleted())
                .roleId(user.getRoleId())
                .createdAt(user.getCreatedAt())
                .createdBy(user.getCreatedBy())
                .updatedAt(user.getUpdatedAt())
                .updatedBy(user.getUpdatedBy())
                .codeIotUser(user.getCodeIotUser())
                .build();
    }

    /*** List<Entity> -> List<ResponseDto> ***/
    public static List<UserResponseDto> toDtoList(List<User> users) {
        if (users == null || users.isEmpty()) return List.of();
        return users.stream().map(UserConverter::toDto).collect(Collectors.toList());
    }

    /*** List<ResponseDto> -> List<Entity> ***/
    public static List<User> toEntityList(List<UserResponseDto> dtos) {
        if (dtos == null || dtos.isEmpty()) return List.of();
        return dtos.stream().map(UserConverter::toEntity).collect(Collectors.toList());
    }

}
