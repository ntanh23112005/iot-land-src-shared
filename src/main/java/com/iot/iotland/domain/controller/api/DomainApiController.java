package com.iot.iotland.domain.controller.api;

import java.util.List;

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
import com.iot.iotland.common.utils.IoTCodeGenerator;
import com.iot.iotland.domain.dto.request.DomainDtoRequest;
import com.iot.iotland.domain.dto.response.DomainDtoResponse;
import com.iot.iotland.domain.dto.response.DomainWithUserDtoResponse;
import com.iot.iotland.domain.service.DomainService;
import com.iot.iotland.domain.service.DomainWithUserService;
import com.iot.iotland.sensor.dto.response.SensorDtoResponse;
import com.iot.iotland.sensor.service.SensorService;
import com.iot.iotland.user.dto.response.UserResponseDto;
import com.iot.iotland.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiPath.Domain.ROOT)
@RequiredArgsConstructor
public class DomainApiController {

    private final DomainService domainService;
    private final DomainWithUserService domainWithUserService;
    private final UserService userService;
    private final SensorService sensorService;
    private final IoTCodeGenerator codeGenerator;

    @GetMapping
    public ApiResponse<PageResponse<DomainWithUserDtoResponse>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String searchDomain,
            @RequestParam(defaultValue = "") String searchUserName,
            @RequestParam(defaultValue = "") String searchUserPhone,
            @RequestParam(defaultValue = "") String searchUserEmail,
            Authentication authentication) {

        if (page < 1) page = 1;
        if (size <= 0) size = 10;
        if (size > 100) size = 100;

        String currentUsername = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) {
            return ApiResponse.<PageResponse<DomainWithUserDtoResponse>>builder()
                    .success(true)
                    .data(domainWithUserService.findAllPagedByUsername(searchDomain, currentUsername, searchUserPhone, searchUserEmail, page, size))
                    .message("Lấy danh sách domain theo user thành công")
                    .build();
        }

        return ApiResponse.<PageResponse<DomainWithUserDtoResponse>>builder()
                .success(true)
                .data(domainWithUserService.findAllPaged(searchDomain, searchUserName, searchUserPhone, searchUserEmail, page, size))
                .message("Lấy danh sách domain thành công")
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<DomainWithUserDtoResponse> getById(@PathVariable Integer id) {
        return ApiResponse.<DomainWithUserDtoResponse>builder()
                .success(true)
                .message("Lấy domain thành công")
                .data(domainWithUserService.findWithUserById(id))
                .build();
    }

    @GetMapping("/newDomain")
    public ApiResponse<DomainDtoResponse> getNewDomain() {
        return ApiResponse.<DomainDtoResponse>builder()
                .success(true)
                .message("Lấy domain thành công")
                .data(domainService.findNewDomain())
                .build();
    }

    @GetMapping("/code/{code}")
    public ApiResponse<DomainDtoResponse> getByCode(@PathVariable String code) {
        if (!codeGenerator.isValidCodeFormat(code, "DM")) {
            return ApiResponse.<DomainDtoResponse>builder()
                    .success(false)
                    .message("Định dạng code không hợp lệ")
                    .build();
        }
        var data = domainService.findByCodeIotDomain(code);
        if (data == null) {
            return ApiResponse.<DomainDtoResponse>builder()
                    .success(false)
                    .message("Không tìm thấy domain")
                    .build();
        }
        return ApiResponse.<DomainDtoResponse>builder()
                .success(true)
                .message("Lấy domain theo code thành công")
                .data(data)
                .build();
    }

    @PostMapping
    public ApiResponse<Integer> create(@RequestBody @Valid DomainDtoRequest request) {
        UserResponseDto user = userService.findById(request.getUserId());
        if (user == null) {
            return ApiResponse.<Integer>builder()
                    .success(false)
                    .message("Người dùng không tồn tại")
                    .build();
        }
        return ApiResponse.<Integer>builder()
                .success(true)
                .message("Tạo domain thành công")
                .data(domainService.insertDomain(request))
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<Integer> update(@PathVariable Integer id,
                                       @RequestBody @Valid DomainDtoRequest request) {
        UserResponseDto user = userService.findById(request.getUserId());
        if (user == null) {
            return ApiResponse.<Integer>builder()
                    .success(false)
                    .message("Người dùng không tồn tại")
                    .build();
        }
        return ApiResponse.<Integer>builder()
                .success(true)
                .message("Cập nhật domain thành công")
                .data(domainService.updateDomain(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> delete(@PathVariable Integer id) {
        domainService.deleteDomain(id);
        return ApiResponse.builder()
                .success(true)
                .message("Xóa domain thành công")
                .build();
    }

    @GetMapping("/{phone}/users")
    public ApiResponse<UserResponseDto> searchByPhone(@PathVariable Integer phone) {
        return ApiResponse.<UserResponseDto>builder()
                .success(true)
                .message("Lấy người dùng thành công")
                .data(userService.findByPhone(phone))
                .build();
    }

    @GetMapping("/{domainId}/sensors")
    public ApiResponse<List<SensorDtoResponse>> getSensorsOfDomain(
            @PathVariable Integer domainId) {
        return ApiResponse.<List<SensorDtoResponse>>builder()
                .success(true)
                .message("Lấy thành công cảm biến của máy chủ")
                .data(sensorService.findByDomainId(domainId))
                .build();
    }
}
