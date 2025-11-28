package com.iot.iotland.domain.converter;

import com.iot.iotland.domain.dto.request.DomainDtoRequest;
import com.iot.iotland.domain.dto.response.DomainDtoResponse;
import com.iot.iotland.domain.entity.Domain;

import java.util.List;

public class DomainConvert {

    //Convert Entity -> DtoResponse
    public static DomainDtoResponse entityToResponse(Domain domain){
        if(domain == null) return null;
        return DomainDtoResponse.builder()
                .domainId(domain.getDomainId())
                .name(domain.getName())
                .description(domain.getDescription())
                .codeIotDomain(domain.getCodeIotDomain())
                .userId(domain.getUserId())
                .createdBy(domain.getCreatedBy())
                .createdAt(domain.getCreatedAt())
                .updatedBy(domain.getUpdatedBy())
                .updatedAt(domain.getUpdatedAt())
                // Plot fields (optional)
                .plotName(domain.getPlotName())
                .plotArea(domain.getPlotArea())
                .plotLatitude(domain.getPlotLatitude())
                .plotLongitude(domain.getPlotLongitude())
                .plotDescription(domain.getPlotDescription())
                .build();
    }

    //Convert List<Entity> -> List<DtoResponse>
    public static List<DomainDtoResponse> listEntityToListResponse(List<Domain> listDomain){
        if(listDomain.isEmpty()) return null;
        return listDomain
                .stream()
                .map(DomainConvert::entityToResponse)
                .toList();
    }

    //Convert DtoRequest -> Entity
    public static Domain convertDtoRequestToEntity(DomainDtoRequest domainDtoRequest) {
        if (domainDtoRequest == null) return null;
        Domain domain = new Domain();
        domain.setName(domainDtoRequest.getName());
        domain.setDescription(domainDtoRequest.getDescription());
        domain.setCodeIotDomain(domainDtoRequest.getCodeIotDomain());
        domain.setUserId(domainDtoRequest.getUserId());
        // Plot fields (optional)
        domain.setPlotName(domainDtoRequest.getPlotName());
        domain.setPlotArea(domainDtoRequest.getPlotArea());
        domain.setPlotLatitude(domainDtoRequest.getPlotLatitude());
        domain.setPlotLongitude(domainDtoRequest.getPlotLongitude());
        domain.setPlotDescription(domainDtoRequest.getPlotDescription());
        return domain;
    }

    //Convert List<DtoRequest> -> Entity
    public static List<Domain> listRequestToEntity(List<DomainDtoRequest> listRequest) {
        if (listRequest == null || listRequest.isEmpty()) return null;
        return listRequest.stream().map(DomainConvert::convertDtoRequestToEntity).toList();
    }
}
