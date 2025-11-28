package com.iot.iotland.domain.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.iot.iotland.common.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DomainDtoResponse {
    private int domainId;
    private String name;
    private String description;
    private String codeIotDomain;

    private int userId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    private int createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    private int updatedBy;

    // Hợp nhất db
    private String plotName;
    private BigDecimal plotArea;
    private Double plotLatitude;
    private Double plotLongitude;
    private String plotDescription;
}
