package com.jackie.tenancyservice.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TenantSummaryDto {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
}
