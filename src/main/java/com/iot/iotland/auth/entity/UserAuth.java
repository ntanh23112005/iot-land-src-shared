package com.iot.iotland.auth.entity;

import com.iot.iotland.common.entity.BaseEntity;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserAuth extends BaseEntity {
    private int userId;
    private String username;
    private String password;
    private String hoVaTen;
    private String phoneNumber;
    private String description;
    private Boolean isActive;
    private String status;
    private String noted;
    private Boolean isDeleted;

    private int roleId;
    private String roleName;
}
