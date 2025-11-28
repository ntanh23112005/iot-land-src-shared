package com.iot.iotland.domain.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DomainDtoRequest {

    // @NotBlank(message = "Mã domain không được để trống")
    private String codeIotDomain;

    @NotBlank(message = "Tên domain không được để trống")
    private String name;

    //    @NotBlank(message = "Mô tả không được để trống")
    private String description;

    @NotNull(message = "UserId không được null")
    private int userId;

    // Hợp nhất db
    private String plotName;
    private BigDecimal plotArea;
    private Double plotLatitude;
    private Double plotLongitude;
    private String plotDescription;
}
