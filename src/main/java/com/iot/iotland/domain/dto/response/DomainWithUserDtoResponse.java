package com.iot.iotland.domain.dto.response;

import com.iot.iotland.user.dto.response.UserResponseDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DomainWithUserDtoResponse {
    private DomainDtoResponse domain;
    private UserResponseDto user;
}
