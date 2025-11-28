package com.iot.iotland.domain.service;

import com.iot.iotland.domain.dto.response.DomainWithUserDtoResponse;
import com.iot.iotland.common.handlers.PageResponse;

public interface DomainWithUserService {
    DomainWithUserDtoResponse findWithUserById(int domainId);

    DomainWithUserDtoResponse findWithUserByUserId(int userId);

    PageResponse<DomainWithUserDtoResponse> findAllPaged(String searchDomain, String searchUserName, String searchUserPhone, String searchUserEmail, int page, int size);

    PageResponse<DomainWithUserDtoResponse> findAllPagedByUsername(String searchDomain, String searchUserName, String searchUserPhone, String searchUserEmail, int page, int size);
}
