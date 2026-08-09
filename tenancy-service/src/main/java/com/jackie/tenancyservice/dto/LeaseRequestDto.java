package com.jackie.tenancyservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
public class LeaseRequestDto {

    @NotNull
    @Positive
    private Long propertyId;

    @Positive
    private Long unitId;

    @NotEmpty
    private Set<@NotNull @Positive Long> tenantIds;

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal monthlyRent;

}
