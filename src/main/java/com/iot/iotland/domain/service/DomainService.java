package com.iot.iotland.domain.service;

import com.iot.iotland.domain.dto.request.DomainDtoRequest;
import com.iot.iotland.domain.dto.response.DomainDtoResponse;
import com.iot.iotland.common.handlers.PageResponse;

import java.util.List;

public interface DomainService {
    List<DomainDtoResponse> findAll();

    DomainDtoResponse findById(int domainId);

    DomainDtoResponse findByUserId(int userId);

    List<DomainDtoResponse> findAllByUserId(int userId);

    DomainDtoResponse findNewDomain();

    DomainDtoResponse findByCodeIotDomain(String codeIotDomain);

    Integer insertDomain(DomainDtoRequest domainDtoRequest);

    Integer updateDomain(int domainId, DomainDtoRequest domainDtoRequest);

    Integer deleteDomain(int domainId);

    PageResponse<DomainDtoResponse> findAllPaged(int page, int size);

    DomainDtoResponse findByReference(String referenceCode);

    boolean existsById(int domainId);

    boolean existsByUserId(int userId);

    // boolean existsByReference(String referenceCode);

    boolean existsByCodeIotDomain(String codeIotDomain);

    long countAll();

    Integer updateCode(int domainId, String code);

    int countByCodeIotDomain(String codeIotDomain);
}