package com.iot.iotland.domain.service.impl;

import com.iot.iotland.common.enums.ErrorCode;
import com.iot.iotland.common.exception.AppException;
import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.domain.converter.DomainConvert;
import com.iot.iotland.domain.dto.request.DomainDtoRequest;
import com.iot.iotland.domain.dto.response.DomainDtoResponse;
import com.iot.iotland.domain.entity.Domain;
import com.iot.iotland.domain.mapper.DomainMapper;
import com.iot.iotland.domain.service.DomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class DomainServiceImpl implements DomainService {

    private final DomainMapper domainMapper;
    private final com.iot.iotland.common.utils.IoTCodeGenerator codeGenerator;

    @Override
    public List<DomainDtoResponse> findAll() {
        // Validate: Domain must exist
        try  {
            return DomainConvert.listEntityToListResponse(domainMapper.findAll());
        } catch (Exception e) {
            log.error("Lỗi khi lấy danh sách domain", e);
            throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public DomainDtoResponse findById(int domainId) {
        if (domainId <= 0) {
            log.warn("ID domain không hợp lệ: {}", domainId);
            throw new AppException(ErrorCode.INVALID_INPUT);
        }
        
        try {
            Domain domain = domainMapper.findById(domainId);
            if (domain == null) {
                log.warn("Không tìm thấy domain với ID: {}", domainId);
                throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
            }
            return DomainConvert.entityToResponse(domain);
        } catch (Exception e) {
            log.error("Lỗi khi tìm kiếm domain với ID: " + domainId, e);
            throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public DomainDtoResponse findNewDomain() {
        try {
            Domain domain = domainMapper.findNewDomain();
            System.out.println(domain);
            return DomainConvert.entityToResponse(domain);
        } catch (Exception e) {
            throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public DomainDtoResponse findByUserId(int userId) {
        if (!domainMapper.existsByUserId(userId)) {
            log.warn("Không tìm thấy domain với ID: {}", userId);
            throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
        }
        List<Domain> domains = domainMapper.findByUserId(userId);
        if (domains == null || domains.isEmpty()) {
            throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
        }
        return DomainConvert.entityToResponse(domains.get(0));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DomainDtoResponse> findAllByUserId(int userId) {
        try {
            List<Domain> domains = domainMapper.findByUserId(userId);
            return DomainConvert.listEntityToListResponse(domains);
        } catch (Exception e) {
            log.error("Lỗi khi tìm kiếm domains của user: " + userId, e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional
    public Integer insertDomain(DomainDtoRequest domainDtoRequest) {
        if (domainDtoRequest == null) {
            log.warn("Tham số đầu vào không hợp lệ");
            throw new AppException(ErrorCode.INVALID_INPUT);
        }
    
        try {
            Domain insert = DomainConvert.convertDtoRequestToEntity(domainDtoRequest);
            if (insert == null) {
                log.warn("Lỗi khi chuyển đổi DTO thành Entity");
                throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
            }
    
            // Validate business rules
            if (domainDtoRequest.getCodeIotDomain() != null && 
                domainMapper.existsByCodeIotDomain(domainDtoRequest.getCodeIotDomain())) {
                log.warn("Mã IoT domain đã tồn tại: {}", domainDtoRequest.getCodeIotDomain());
                throw new AppException(ErrorCode.DOMAIN_DUPLICATE_CODE_IOT_DOMAIN);
            }
    
            int rows = domainMapper.insert(insert);
            if (rows <= 0) {
                throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
            }
    
            // Generate and update code
            String code = codeGenerator.generateCodeWithCurrentTime("DM", insert.getDomainId());
            domainMapper.updateCode(insert.getDomainId(), code);
    
            return rows;
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("Lỗi khi thêm mới domain", e);
            throw new AppException(ErrorCode.INSERT_DOMAIN_FAILED);
        }
    }

    @Override
    public Integer updateDomain(int domainId, DomainDtoRequest domainDtoRequest) {
        // Validate: domain must exist
        if (!domainMapper.existsById(domainId)) {
            throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
        }
        // Nếu code trống thì sinh lại theo đúng chuẩn
        if (domainDtoRequest.getCodeIotDomain() != null && !domainDtoRequest.getCodeIotDomain().trim().isEmpty()) {
            String newCode = domainDtoRequest.getCodeIotDomain().trim();
            if (!codeGenerator.isValidCodeFormat(newCode, "DM")) {
                domainDtoRequest.setCodeIotDomain(codeGenerator.generateCodeWithCurrentTime("DM", domainId));
            }
        }

        var update = DomainConvert.convertDtoRequestToEntity(domainDtoRequest);
        if (update == null) {
            log.warn("Lỗi khi chuyển đổi DTO thành Entity");
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
        update.setDomainId(domainId);
        return domainMapper.update(update);
    }
    
    @Override
    @Transactional
    public Integer deleteDomain(int domainId) {
        if (domainId <= 0) {
            log.warn("ID domain không hợp lệ: {}", domainId);
            throw new AppException(ErrorCode.INVALID_INPUT);
        }

        try {
            // Kiểm tra domain có tồn tại không
            if (!domainMapper.existsById(domainId)) {
                log.warn("Không tìm thấy domain với ID: {}", domainId);
                throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
            }

            // Thực hiện xóa
            int result = domainMapper.deleteById(domainId);
            if (result <= 0) {
                throw new AppException(ErrorCode.DELETE_DOMAIN_FAILED);
            }
            return result;
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("Lỗi khi xóa domain với ID: " + domainId, e);
            throw new AppException(ErrorCode.DELETE_DOMAIN_FAILED);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DomainDtoResponse> findAllPaged(int page, int size) {
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 10; // Giá trị mặc định
        }

        try {
            int offset = (page - 1) * size;
            List<DomainDtoResponse> domains = DomainConvert
                    .listEntityToListResponse(domainMapper.findAllPaged(offset, size));
            long totalElements = domainMapper.countAll();
            int totalPages = (int) Math.ceil((double) totalElements / size);

            return PageResponse.<DomainDtoResponse>builder()
                    .content(domains)
                    .pageNumber(page)
                    .pageSize(size)
                    .totalElements(totalElements)
                    .totalPages(totalPages)
                    .build();
        } catch (Exception e) {
            log.error("Lỗi khi lấy danh sách domain phân trang", e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public DomainDtoResponse findByReference(String referenceCode) {
        Domain domain = domainMapper.findByReference(referenceCode);
        if (domain == null) {
            log.warn("Không tìm thấy domain với code IoT domain: {}", referenceCode);
            throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
        }
        return DomainConvert.entityToResponse(domain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(int domainId) {
        try {
            return domainMapper.existsById(domainId);
        } catch (Exception e) {
            log.error("Lỗi khi kiểm tra tồn tại domain với ID: " + domainId, e);
            throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUserId(int userId) {
        try {
            return domainMapper.existsByUserId(userId);
        } catch (Exception e) {
            log.error("Lỗi khi kiểm tra tồn tại domain với ID: " + userId, e);
            throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
        }
    }

    // @Override
    // public boolean existsByReference(String referenceCode) {
    //     return domainMapper.existsByReference(referenceCode);
    // }

    @Override
    @Transactional(readOnly = true)
    public long countAll() {
        try {
            return domainMapper.countAll();
        } catch (Exception e) {
            log.error("Lỗi khi đếm số lượng domain", e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCodeIotDomain(String codeIotDomain) {
        try {
            return domainMapper.existsByCodeIotDomain(codeIotDomain);
        } catch (Exception e) {
            log.error("Lỗi khi kiểm tra tồn tại domain với code IoT domain: " + codeIotDomain, e);
            throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
        }
    }

    @Override
    @Transactional
    public Integer updateCode(int domainId, String code) {
        if (domainId <= 0) {
            log.warn("ID domain không hợp lệ: {}", domainId);
            throw new AppException(ErrorCode.INVALID_INPUT);
        }
        
        if (code == null || code.trim().isEmpty()) {
            log.warn("Mã code không được để trống");
            throw new AppException(ErrorCode.INVALID_INPUT);
        }

        try {
            // Kiểm tra domain có tồn tại không
            if (!domainMapper.existsById(domainId)) {
                log.warn("Không tìm thấy domain với ID: {}", domainId);
                throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
            }

            // Kiểm tra code đã tồn tại chưa
            if (domainMapper.existsByCodeIotDomain(code)) {
                log.warn("Mã code đã tồn tại: {}", code);
                throw new AppException(ErrorCode.DOMAIN_DUPLICATE_CODE_IOT_DOMAIN);
            }

            return domainMapper.updateCode(domainId, code);
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("Lỗi khi cập nhật mã code cho domain ID: " + domainId, e);
            throw new AppException(ErrorCode.UPDATE_DOMAIN_FAILED);
        }
    }

    @Override
    public DomainDtoResponse findByCodeIotDomain(String codeIotDomain) {
        if (codeIotDomain == null || codeIotDomain.trim().isEmpty()) {
            throw new AppException(ErrorCode.INVALID_DOMAIN);
        }
        Domain domain = domainMapper.findByCodeIotDomain(codeIotDomain);
        if (domain == null) {
            log.warn("Không tìm thấy domain với code IoT domain: {}", codeIotDomain);
            throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
        }
        return DomainConvert.entityToResponse(domain);
    }

    @Override
    public int countByCodeIotDomain(String codeIotDomain) {
        try {
            return domainMapper.countByCodeIotDomain(codeIotDomain);
        } catch (Exception e) {
            log.error("Lỗi khi đếm số lượng domain với code IoT domain: " + codeIotDomain, e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }
}