package com.iot.iotland.auth.mapper;

import com.iot.iotland.auth.entity.UserAuth;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserAuthMapper {

    /**
     * Lấy user theo username
     * Get usser by username
     *
     * @param username
     * @return User entity
     */
    UserAuth findUserByUsername(@Param("username") String username);

    /**
     * Lấy roleId theo username
     *
     * @param username
     * @return roleId (int)
     */
    Integer getRoleIdByUsername(@Param("username") String username);
}
