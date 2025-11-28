package com.iot.iotland.user.controller.api;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.iot.iotland.common.enums.ApiPath;
import com.iot.iotland.common.handlers.ApiResponse;
import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.landplot.service.LandPlotService;
import com.iot.iotland.user.dto.request.UserRequestDto;
import com.iot.iotland.user.dto.response.UserResponseDto;
import com.iot.iotland.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Slf4j
@RestController
@RequestMapping(ApiPath.User.ROOT)
@RequiredArgsConstructor
public class UserApiController {

    private final UserService userService;
    private final LandPlotService landPlotService;
    private final com.iot.iotland.domain.service.DomainService domainService;

    @GetMapping
    public ApiResponse<PageResponse<UserResponseDto>> getAll(
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String hoVaTen,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) Integer roleId,
            @RequestParam(required = false) Boolean status,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) Boolean isDeleted,
            @RequestParam(required = false) String codeIotUser,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication
    ) {
        String currentUsername = authentication.getName();
        log.info("current username: {}", currentUsername);

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        log.info("isAdmin: ", isAdmin);
        if (!isAdmin) {
            // User thường -> chỉ được xem dữ liệu của chính nó
            UserResponseDto currentUser = userService.findByUserName(currentUsername);
            return ApiResponse.<PageResponse<UserResponseDto>>builder()
                    .success(true)
                    .data(PageResponse.<UserResponseDto>builder()
                            .content(List.of(currentUser))
                            .totalElements(1L)
                            .totalPages(1)
                            .pageNumber(1)
                            .pageSize(1)
                            .build())
                    .message("Lấy thông tin người dùng hiện tại thành công")
                    .build();
        }
        return ApiResponse.<PageResponse<UserResponseDto>>builder()
                .success(true)
                .data(userService.findAllPaged(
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
                        page,
                        size
                ))
                .message("Lấy danh sách người dùng thành công")
                .build();

    }

    @GetMapping("/{id}")
    public ApiResponse<UserResponseDto> getById(@PathVariable Integer id) {
        return ApiResponse.<UserResponseDto>builder()
                .success(true)
                .message("Lấy người dùng thành công")
                .data(userService.findById(id))
                .build();
    }

    @PostMapping
    public ApiResponse<UserResponseDto> create(@RequestBody @Valid UserRequestDto request) {
        return ApiResponse.<UserResponseDto>builder()
                .success(true)
                .message("Tạo người dùng thành công")
                .data(userService.createUser(request))
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<UserResponseDto> update(@PathVariable Integer id, @RequestBody UserRequestDto request) {
        return ApiResponse.<UserResponseDto>builder()
                .success(true)
                .message("Cập nhật người dùng thành công")
                .data(userService.updateUser(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ApiResponse<Object> delete(@PathVariable Integer id) {
        return ApiResponse.builder()
                .success(true)
                .message("Xóa người dùng thành công")
                .data(userService.deleteUser(id))
                .build();
    }

    @GetMapping("/{userId}/landplots")
    public ApiResponse<Object> getLandPlotOfUser(@PathVariable Integer userId) {
        return ApiResponse.builder()
                .success(true)
                .data(landPlotService.findByUserId(userId))
                .message("Lấy landplot theo người dùng thành công")
                .build();
    }

    @GetMapping("/{userId}/domains")
    public ApiResponse<Object> getDomainsOfUser(@PathVariable Integer userId) {
        return ApiResponse.builder()
                .success(true)
                .data(domainService.findAllByUserId(userId))
                .message("Lấy danh sách domain của người dùng thành công")
                .build();
    }
}
