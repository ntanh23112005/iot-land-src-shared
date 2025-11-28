package com.iot.iotland.user.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import com.iot.iotland.common.utils.IoTCodeGenerator;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iot.iotland.common.enums.ErrorCode;
import com.iot.iotland.common.exception.AppException;
import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.user.converter.UserConverter;
import com.iot.iotland.user.dto.request.UserRequestDto;
import com.iot.iotland.user.dto.response.UserResponseDto;
import com.iot.iotland.user.entity.User;
import com.iot.iotland.user.mapper.UserMapper;
import com.iot.iotland.user.service.UserService;

import lombok.RequiredArgsConstructor;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final IoTCodeGenerator iotCodeGenerator;

    @Override
    @Transactional
    public UserResponseDto createUser(UserRequestDto request) {

        // Validate unique
        if (userMapper.countByUsername(request.getUsername()) > 0) {
            throw new AppException(ErrorCode.DUPLICATE_USERNAME);
        }

        if (userMapper.countByEmail(request.getEmail()) > 0) {
            throw new AppException(ErrorCode.DUPLICATE_EMAIL);
        }

        if (userMapper.countByPhoneNumber(request.getPhoneNumber()) > 0) {
            throw new AppException(ErrorCode.DUPLICATE_PHONE);
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Integer userId = null;
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetails userDetails) {
            String username = userDetails.getUsername();
            User userAuth = userMapper.findByUsername(username);
            userId = userAuth.getUserId();
        }

        User user = UserConverter.toEntity(request);
        user.setStatus(true);
        user.setIsActive(true);
        user.setIsDeleted(false);
        user.setCreatedAt(LocalDateTime.now());
        user.setCreatedBy(userId);
        user.setUpdatedAt(LocalDateTime.now());
        user.setUpdatedBy(userId);

        String password = user.getPassword();
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        user.setPassword(hashedPassword);

        try {
            // Insert user trước
            userMapper.insert(user);

            // Generate code theo format chuẩn
            String code = iotCodeGenerator.generateUserCode(user.getUserId(), user.getCreatedAt());

            // Update code lại vào DB
            userMapper.updateCodeIotUser(user.getUserId(), code);

            return UserConverter.toDto(user);
        } catch (DuplicateKeyException duplicateKeyException) {
            throw new AppException(ErrorCode.SQL_ERROR);
        } catch (DataIntegrityViolationException dataIntegrityViolationException) {
            throw new AppException(ErrorCode.SQL_ERROR);
        } catch (DataAccessException dataAccessException) {
            throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
        } catch (Exception exception) {
            throw new AppException(ErrorCode.INSERT_USER_FAILED);
        }

    }

    @Override
    @Transactional
    public UserResponseDto updateUser(Integer id, UserRequestDto request) {

        // Validate unique
        if (request.getUsername() != null && userMapper.countByUsernameExcludingId(request.getUsername(), id) > 0) {
            throw new AppException(ErrorCode.DUPLICATE_USERNAME);
        }

        if (request.getEmail() != null && userMapper.countByEmailExcludingId(request.getEmail(), id) > 0) {
            throw new AppException(ErrorCode.DUPLICATE_EMAIL);
        }

        if (request.getPhoneNumber() != null && userMapper.countByPhoneNumberExcludingId(request.getPhoneNumber(), id) > 0) {
            throw new AppException(ErrorCode.DUPLICATE_PHONE);
        }

        User user = userMapper.findById(id);
        if (user == null) {
            throw new AppException(ErrorCode.NOT_FOUND_USER);
        }

        if (request.getUsername() != null) {
            user.setUsername(request.getUsername());
        }

        String passwordBeforeUpdate;
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            log.info("REQUEST PASS: " + request.getPassword());
            log.info("USER PASS IN DB: " + user.getPassword());
            if (request.getPassword().equals(user.getPassword())) {
                passwordBeforeUpdate = request.getPassword();
                log.info("SAME:" + request.getPassword());
                user.setPassword(passwordBeforeUpdate);
            } else {
                passwordBeforeUpdate = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt());
                log.info("DIPOSIT:" + request.getPassword());
                user.setPassword(passwordBeforeUpdate);
            }

            log.info("USER PASS CHECK: " + BCrypt.checkpw(request.getPassword(), passwordBeforeUpdate));

        }

        if (request.getHoVaTen() != null) {
            user.setHoVaTen(request.getHoVaTen());
        }

        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }

        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }

        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }

        if (request.getIsActive() != null) {
            user.setIsActive(request.getIsActive());
        }

        if (request.getIsDeleted() != null) {
            user.setIsDeleted(request.getIsDeleted());
        }

        if (request.getRoleId() != null) {
            user.setRoleId(request.getRoleId());
        }
        user.setUpdatedAt(LocalDateTime.now());


        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Integer userId = null;
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetails userDetails) {
            String username = userDetails.getUsername();
            User userAuth = userMapper.findByUsername(username);
            userId = userAuth.getUserId();
        }
        if (userId != null) {
            user.setUpdatedBy(userId);
        }

        try {
            userMapper.update(user);

            return UserConverter.toDto(user);
        } catch (DuplicateKeyException duplicateKeyException) {
            throw new AppException(ErrorCode.SQL_ERROR);
        } catch (DataIntegrityViolationException dataIntegrityViolationException) {
            throw new AppException(ErrorCode.SQL_ERROR);
        } catch (DataAccessException dataAccessException) {
            throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
        } catch (Exception ex) {
            throw new AppException(ErrorCode.UPDATE_USER_FAILED);
        }
    }

    @Override
    @Transactional
    public int deleteUser(Integer id) {
        User exists = userMapper.findById(id);

        if (exists == null) {
            throw new AppException(ErrorCode.NOT_FOUND_USER);
        }

        try {
            return userMapper.deleteById(id);
        } catch (DuplicateKeyException duplicateKeyException) {
            throw new AppException(ErrorCode.SQL_ERROR);
        } catch (DataIntegrityViolationException dataIntegrityViolationException) {
            throw new AppException(ErrorCode.SQL_ERROR);
        } catch (DataAccessException dataAccessException) {
            throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
        } catch (Exception ex) {
            throw new AppException(ErrorCode.DELETE_USER_FAILED);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto findById(Integer id) {
        try {
            User user = userMapper.findById(id);

            if (user == null) {
                throw new AppException(ErrorCode.NOT_FOUND_USER);
            }

            return UserConverter.toDto(user);
        } catch (DataAccessException e) {
            throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
        }
    }


    @Override
    @Transactional(readOnly = true)
    public UserResponseDto findByPhone(Integer phone) {
        try {
            User user = userMapper.findByPhone(phone);

            if (user == null) {
                throw new AppException(ErrorCode.NOT_FOUND_USER);
            }

            return UserConverter.toDto(user);
        } catch (DataAccessException e) {
            throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
        }
    }

    @Override
    public UserResponseDto findByUserName(String username) {
        try {
            User user = userMapper.findByUsername(username);

            if (user == null) {
                throw new AppException(ErrorCode.NOT_FOUND_USER);
            }

            return UserConverter.toDto(user);
        } catch (DataAccessException e) {
            throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponseDto> findAllPaged(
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
    ) {
        int offset = (page - 1) * size;
        try {
            List<UserResponseDto> users = UserConverter.toDtoList(
                    userMapper.findAllPaged(
                            userId,
                            username,
                            hoVaTen,
                            email,
                            phoneNumber,
                            roleId,
                            status,
                            isActive,
                            isDeleted,
                            codeIotUser,
                            offset,
                            size
                    )
            );
            long totalElements = userMapper.countAll(userId,
                    username,
                    hoVaTen,
                    email,
                    phoneNumber,
                    roleId,
                    status,
                    isActive,
                    isDeleted,
                    codeIotUser);
            int totalPages = (int) Math.ceil((double) totalElements / size);

            return PageResponse.<UserResponseDto>builder()
                    .content(users)
                    .pageNumber(page)
                    .pageSize(size)
                    .totalElements(totalElements)
                    .totalPages(totalPages)
                    .build();
        } catch (DuplicateKeyException duplicateKeyException) {
            throw new AppException(ErrorCode.SQL_ERROR);
        } catch (DataIntegrityViolationException dataIntegrityViolationException) {
            throw new AppException(ErrorCode.SQL_ERROR);
        } catch (DataAccessException e) {
            throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
        }
    }
}
