package com.iot.iotland.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.iot.iotland.user.entity.User;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {

    List<User> findAll();

    User findById(Integer id);

    User findByPhone(Integer phone);

    int insert(User user);

    int update(User user);

    int deleteById(Integer id);

    List<User> findAllPaged(
            @Param("userId") Integer userId
            , @Param("username") String username
            , @Param("hoVaTen") String hoVaTen
            , @Param("email") String email
            , @Param("phoneNumber") String phoneNumber
            , @Param("roleId") Integer roleId
            , @Param("status") Boolean status
            , @Param("isActive") Boolean isActive
            , @Param("isDeleted") Boolean isDeleted
            , @Param("codeIotUser") String codeIotUser
            , @Param("offset") int offset
            , @Param("size") int size);

    User findByUsername(@Param("username") String username);

    long countAll(@Param("userId") Integer userId
            , @Param("username") String username
            , @Param("hoVaTen") String hoVaTen
            , @Param("email") String email
            , @Param("phoneNumber") String phoneNumber
            , @Param("roleId") Integer roleId
            , @Param("status") Boolean status
            , @Param("isActive") Boolean isActive
            , @Param("isDeleted") Boolean isDeleted
            , @Param("codeIotUser") String codeIotUser);


    // USE FOR VALIDATE
    // Kiểm tra username
    @Select("SELECT COUNT(user_id) FROM sys_user WHERE username = #{username} AND is_deleted = false")
    int countByUsername(@Param("username") String username);

    // Kiểm tra email
    @Select("SELECT COUNT(user_id) FROM sys_user WHERE email = #{email} AND is_deleted = false")
    int countByEmail(@Param("email") String email);

    // Kiểm tra phone
    @Select("SELECT COUNT(user_id) FROM sys_user WHERE phone_number = #{phoneNumber} AND is_deleted = false")
    int countByPhoneNumber(@Param("phoneNumber") String phoneNumber);

    // Update bỏ qua chính id
    @Select("SELECT COUNT(user_id) FROM sys_user WHERE username = #{username} AND user_id != #{id} AND is_deleted = false")
    int countByUsernameExcludingId(@Param("username") String username, @Param("id") Integer id);

    @Select("SELECT COUNT(user_id) FROM sys_user WHERE email = #{email} AND user_id != #{id} AND is_deleted = false")
    int countByEmailExcludingId(@Param("email") String email, @Param("id") Integer id);

    @Select("SELECT COUNT(user_id) FROM sys_user WHERE phone_number = #{phoneNumber} AND user_id != #{id} AND is_deleted = false")
    int countByPhoneNumberExcludingId(@Param("phoneNumber") String phoneNumber, @Param("id") Integer id);

    @Update("UPDATE sys_user u SET u.code_iot_user = #{codeIotUser} WHERE u.user_id = #{userId} ")
    int updateCodeIotUser(@Param("userId") Integer user_id, @Param("codeIotUser") String codeIotUser);
}
