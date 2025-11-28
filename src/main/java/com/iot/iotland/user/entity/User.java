package com.iot.iotland.user.entity;

import com.iot.iotland.common.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User extends BaseEntity {

    private int userId;

    private String username;
    private String password;
    private String hoVaTen;
    private String email;
    private String phoneNumber;
    private Boolean status;

    private Boolean isActive;
    private Boolean isDeleted;

    private Integer roleId;

    private String codeIotUser;
}
