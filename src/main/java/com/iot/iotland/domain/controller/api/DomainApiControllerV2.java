package com.iot.iotland.domain.controller.api;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.iot.iotland.common.enums.ApiPathV2;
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

/**
 * Domain API Controller V2
 * Flow mới:
 * 1. POST /api/v2/domains - Tạo domain cơ bản (modal) -> trả về domain với ID
 * 2. GET /api/v2/domains/{id} - Xem chi tiết domain (panel)
 * 3. PATCH /api/v2/domains/{id}/plot - Cập nhật thông tin plot (optional)
 * 4. PUT /api/v2/domains/{id} - Update toàn bộ domain
 */
@RestController
@RequestMapping(ApiPathV2.Domain.ROOT)
@RequiredArgsConstructor
public class DomainApiControllerV2 {

    private final DomainService domainService;
    private final DomainWithUserService domainWithUserService;
    private final UserService userService;
    private final SensorService sensorService;
    private final IoTCodeGenerator codeGenerator;

    /**
     * Lấy danh sách domains với phân trang
     */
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

    /**
     * Lấy chi tiết domain theo ID (dùng để mở panel)
     */
    @GetMapping("/{id}")
    public ApiResponse<DomainWithUserDtoResponse> getById(@PathVariable Integer id) {
        return ApiResponse.<DomainWithUserDtoResponse>builder()
                .success(true)
                .message("Lấy domain thành công")
                .data(domainWithUserService.findWithUserById(id))
                .build();
    }

    /**
     * Lấy domain mới nhất
     */
    @GetMapping("/latest")
    public ApiResponse<DomainDtoResponse> getLatest() {
        return ApiResponse.<DomainDtoResponse>builder()
                .success(true)
                .message("Lấy domain mới nhất thành công")
                .data(domainService.findNewDomain())
                .build();
    }

    /**
     * Tìm domain theo code
     */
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

    /**
     * Tạo domain cơ bản (chỉ cần: name, description, userId)
     * Trả về domain với ID để FE có thể redirect sang detail
     */
    @PostMapping
    public ApiResponse<DomainDtoResponse> create(@RequestBody @Valid DomainDtoRequest request) {
        // Validate user exists
        UserResponseDto user = userService.findById(request.getUserId());
        if (user == null) {
            return ApiResponse.<DomainDtoResponse>builder()
                    .success(false)
                    .message("Người dùng không tồn tại")
                    .build();
        }

        // Create domain (plot fields are optional)
        Integer domainId = domainService.insertDomain(request);

        // Fetch created domain to return full details
        DomainDtoResponse createdDomain = domainService.findById(domainId);

        return ApiResponse.<DomainDtoResponse>builder()
                .success(true)
                .message("Tạo domain thành công")
                .data(createdDomain)
                .build();
    }

    /**
     * Cập nhật thông tin plot (PATCH - partial update)
     * Chỉ update các field plot, không động đến name/description/userId
     */
    @PatchMapping("/{id}/plot")
    public ApiResponse<DomainDtoResponse> updatePlotInfo(
            @PathVariable Integer id,
            @RequestBody DomainDtoRequest request) {

        // Get existing domain
        DomainDtoResponse existingDomain = domainService.findById(id);
        if (existingDomain == null) {
            return ApiResponse.<DomainDtoResponse>builder()
                    .success(false)
                    .message("Domain không tồn tại")
                    .build();
        }

        // Create update request with only plot fields
        DomainDtoRequest updateRequest = DomainDtoRequest.builder()
                .name(existingDomain.getName())
                .description(existingDomain.getDescription())
                .userId(existingDomain.getUserId())
                .codeIotDomain(existingDomain.getCodeIotDomain())
                // Update plot fields from request
                .plotName(request.getPlotName())
                .plotArea(request.getPlotArea())
                .plotLatitude(request.getPlotLatitude())
                .plotLongitude(request.getPlotLongitude())
                .plotDescription(request.getPlotDescription())
                .build();

        domainService.updateDomain(id, updateRequest);
        DomainDtoResponse updatedDomain = domainService.findById(id);

        return ApiResponse.<DomainDtoResponse>builder()
                .success(true)
                .message("Cập nhật thông tin plot thành công")
                .data(updatedDomain)
                .build();
    }

    /**
     * Cập nhật toàn bộ domain (PUT - full update)
     */
    @PutMapping("/{id}")
    public ApiResponse<DomainDtoResponse> update(
            @PathVariable Integer id,
            @RequestBody @Valid DomainDtoRequest request) {

        UserResponseDto user = userService.findById(request.getUserId());
        if (user == null) {
            return ApiResponse.<DomainDtoResponse>builder()
                    .success(false)
                    .message("Người dùng không tồn tại")
                    .build();
        }

        domainService.updateDomain(id, request);
        DomainDtoResponse updatedDomain = domainService.findById(id);

        return ApiResponse.<DomainDtoResponse>builder()
                .success(true)
                .message("Cập nhật domain thành công")
                .data(updatedDomain)
                .build();
    }

    /**
     * Xóa domain
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Object> delete(@PathVariable Integer id) {
        domainService.deleteDomain(id);
        return ApiResponse.builder()
                .success(true)
                .message("Xóa domain thành công")
                .build();
    }

    /**
     * Tìm user theo số điện thoại (dùng cho form tạo domain)
     */
    @GetMapping("/users/search")
    public ApiResponse<UserResponseDto> searchUserByPhone(@RequestParam Integer phone) {
        UserResponseDto user = userService.findByPhone(phone);
        if (user == null) {
            return ApiResponse.<UserResponseDto>builder()
                    .success(false)
                    .message("Không tìm thấy người dùng với số điện thoại này")
                    .build();
        }
        return ApiResponse.<UserResponseDto>builder()
                .success(true)
                .message("Lấy người dùng thành công")
                .data(user)
                .build();
    }

    /**
     * Lấy danh sách sensors của domain
     */
    @GetMapping("/{domainId}/sensors")
    public ApiResponse<List<SensorDtoResponse>> getSensorsOfDomain(@PathVariable Integer domainId) {
        return ApiResponse.<List<SensorDtoResponse>>builder()
                .success(true)
                .message("Lấy danh sách cảm biến thành công")
                .data(sensorService.findByDomainId(domainId))
                .build();
    }
}
