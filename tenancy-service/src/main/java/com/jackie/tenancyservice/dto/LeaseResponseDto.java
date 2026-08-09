package com.jackie.tenancyservice.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
public class LeaseResponseDto {
    private Long id;
    private Long propertyId;
    private Long unitId;
    private List<LeaseTenantResponseDto> tenants;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal monthlyRent;
    private LocalDate terminatedOn;
    private Instant createdAt;
    private Instant updatedAt;
}
