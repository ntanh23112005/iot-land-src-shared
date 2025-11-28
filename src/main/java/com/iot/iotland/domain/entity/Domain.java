package com.iot.iotland.domain.entity;

import com.iot.iotland.common.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Domain extends BaseEntity {
    private int domainId;
    private String name;
    private String description;
    private String codeIotDomain;

    private int userId;


    // Hợp nhất db
    private String plotName;
    private BigDecimal plotArea;
    private Double plotLatitude;
    private Double plotLongitude;
    private String plotDescription;
}
