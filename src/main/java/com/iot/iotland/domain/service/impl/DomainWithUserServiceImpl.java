package com.iot.iotland.domain.service.impl;

import com.iot.iotland.common.enums.ErrorCode;
import com.iot.iotland.common.exception.AppException;
import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.domain.dto.response.DomainWithUserDtoResponse;
import com.iot.iotland.domain.mapper.DomainMapper;
import com.iot.iotland.domain.mapper.DomainWithUserMapper;
import com.iot.iotland.domain.service.DomainWithUserService;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DomainWithUserServiceImpl implements DomainWithUserService {

    private final DomainWithUserMapper domainWithUserMapper;
    private final DomainMapper domainMapper;

    @Override
    public DomainWithUserDtoResponse findWithUserById(int domainId) {
        if (domainId <= 0) {
            log.warn("ID domain không hợp lệ: {}", domainId);
            throw new AppException(ErrorCode.INVALID_INPUT);
        }

        try {
            DomainWithUserDtoResponse dto = domainWithUserMapper.findWithUserById(domainId);
            if (dto == null) {
                log.warn("Không tìm thấy domain với ID: {}", domainId);
                throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
            }
            return dto;
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("Lỗi khi tìm kiếm domain với ID: " + domainId, e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public DomainWithUserDtoResponse findWithUserByUserId(int userId) {
        if (userId <= 0) {
            log.warn("ID người dùng không hợp lệ: {}", userId);
            throw new AppException(ErrorCode.INVALID_INPUT);
        }

        try {
            DomainWithUserDtoResponse dto = domainWithUserMapper.findWithUserByUserId(userId);
            if (dto == null) {
                log.warn("Không tìm thấy domain với user ID: {}", userId);
                throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
            }
            return dto;
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("Lỗi khi tìm kiếm domain với user ID: " + userId, e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public PageResponse<DomainWithUserDtoResponse> findAllPaged(String searchDomain, String searchUserName, String searchUserPhone, String searchUserEmail, int page, int size) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;

        try {
            int offset = (page - 1) * size;
            List<DomainWithUserDtoResponse> domains = domainWithUserMapper.findDomainWithUserAllPaged(searchDomain, searchUserName, searchUserPhone, searchUserEmail, offset, size);
            long totalElements;
            if ((searchDomain == null || searchDomain.isEmpty())
                    && (searchUserName == null || searchUserName.isEmpty())
                    && (searchUserPhone == null || searchUserPhone.isEmpty())
                    && (searchUserEmail == null || searchUserEmail.isEmpty())) {

                totalElements = domainMapper.countAll();

            } else {
                totalElements = domainWithUserMapper.countWithSearch(searchDomain, searchUserName, searchUserPhone, searchUserEmail);
            }
            int totalPages = (int) Math.ceil((double) totalElements / size);

            return PageResponse.<DomainWithUserDtoResponse>builder()
                    .content(domains)
                    .pageNumber(page)
                    .pageSize(size)
                    .totalElements(totalElements)
                    .totalPages(totalPages)
                    .build();
        } catch (Exception e) {
            log.error("Lỗi khi lấy danh sách domain phân trang với thông tin người dùng", e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public PageResponse<DomainWithUserDtoResponse> findAllPagedByUsername(String searchDomain, String searchUserName, String searchUserPhone, String searchUserEmail, int page, int size) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;

        try {
            int offset = (page - 1) * size;
            List<DomainWithUserDtoResponse> domains = domainWithUserMapper.findDomainWithUserAllPagedByUsername(searchDomain, searchUserName, searchUserPhone, searchUserEmail, offset, size);
            long totalElements;
            if ((searchDomain == null || searchDomain.isEmpty())
                    && (searchUserName == null || searchUserName.isEmpty())
                    && (searchUserPhone == null || searchUserPhone.isEmpty())
                    && (searchUserEmail == null || searchUserEmail.isEmpty())) {

                totalElements = domainMapper.countAll();

            } else {
                totalElements = domainWithUserMapper.countWithSearchByUsername(searchDomain, searchUserName, searchUserPhone, searchUserEmail);
            }
            int totalPages = (int) Math.ceil((double) totalElements / size);

            return PageResponse.<DomainWithUserDtoResponse>builder()
                    .content(domains)
                    .pageNumber(page)
                    .pageSize(size)
                    .totalElements(totalElements)
                    .totalPages(totalPages)
                    .build();
        } catch (Exception e) {
            log.error("Lỗi khi lấy danh sách domain phân trang với thông tin người dùng", e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }
}
