package com.iot.iotland.user.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.iot.iotland.common.entity.BaseEntity;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@ToString
public class UserResponseDto {
    private int userId;

    private String username;
    private String password;
    private String hoVaTen;
    private String email;
    private String phoneNumber;
    private Boolean status;

    private Boolean isActive;
    private Boolean isDeleted;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    private int createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    private int updatedBy;

    private Integer roleId;

    private String codeIotUser;
}
