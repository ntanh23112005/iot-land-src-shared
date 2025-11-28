package com.iot.iotland.auth.service;

import com.iot.iotland.auth.dto.response.UserAuthResponseDto;

public interface UserAuthService {

    /**
     * Find User by username
     *
     * @param String username
     * @return UserResponseDto
     */
    UserAuthResponseDto findUserByUserName(String userName);

    /**
     * Check Login with username and password
     *
     * @param String username
     * @param String password
     * @return true if success
     */
    boolean checkLoginByUserNameAndPassword(String userName, String password);

    /**
     * Find roleId of user by username
     *
     * @param String username
     * @return int roleId of user
     */
    Integer getRoleIdByUserName(String userName);
}
