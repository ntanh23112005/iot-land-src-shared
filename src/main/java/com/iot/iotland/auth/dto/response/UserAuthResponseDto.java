package com.iot.iotland.auth.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@ToString
public class UserAuthResponseDto {
    private int userId;
    private String username;
    private String password;
    private String hoVaTen;
    private String phoneNumber;
    private String description;
    private Boolean isActive;
    private String status;
    private String noted;
    private int createdBy;
    private int updatedBy;
    private Boolean isDeleted;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    private int roleId;
    private String roleName;
}
