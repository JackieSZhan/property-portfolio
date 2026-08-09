package com.jackie.tenancyservice.dto;

import com.jackie.tenancyservice.enums.TenantStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TenantResponseDto {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private TenantStatus status;
}
