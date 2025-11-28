package com.iot.iotland.auth.converter;

import com.iot.iotland.auth.dto.response.UserAuthResponseDto;
import com.iot.iotland.auth.entity.UserAuth;

public class UserAuthConverter {

    // Entity -> DTO
    public static UserAuthResponseDto toDto(UserAuth userAuth) {
        if (userAuth == null) return null;

        return UserAuthResponseDto.builder()
                .userId(userAuth.getUserId())
                .username(userAuth.getUsername())
                .password(userAuth.getPassword())
                .hoVaTen(userAuth.getHoVaTen())
                .phoneNumber(userAuth.getPhoneNumber())
                .description(userAuth.getDescription())
                .isActive(userAuth.getIsActive())
                .status(userAuth.getStatus())
                .noted(userAuth.getNoted())
                .createdAt(userAuth.getCreatedAt())
                .createdBy(userAuth.getCreatedBy())
                .updatedAt(userAuth.getUpdatedAt())
                .updatedBy(userAuth.getUpdatedBy())
                .isDeleted(userAuth.getIsDeleted())
                .roleId(userAuth.getRoleId())
                .roleName(userAuth.getRoleName())
                .build();
    }

    // DTO -> Entity
    public static UserAuth toEntity(UserAuthResponseDto dto) {
        if (dto == null) return null;

        UserAuth userAuth = new UserAuth();
        userAuth.setUserId(dto.getUserId());
        userAuth.setUsername(dto.getUsername());
        userAuth.setPassword(dto.getPassword());
        userAuth.setHoVaTen(dto.getHoVaTen());
        userAuth.setPhoneNumber(dto.getPhoneNumber());
        userAuth.setDescription(dto.getDescription());
        userAuth.setIsActive(dto.getIsActive());
        userAuth.setStatus(dto.getStatus());
        userAuth.setNoted(dto.getNoted());
        userAuth.setCreatedAt(dto.getCreatedAt());
        userAuth.setCreatedBy(dto.getCreatedBy());
        userAuth.setUpdatedAt(dto.getUpdatedAt());
        userAuth.setUpdatedBy(dto.getUpdatedBy());
        userAuth.setIsDeleted(dto.getIsDeleted());
        userAuth.setRoleId(dto.getRoleId());
        return userAuth;
    }
}
