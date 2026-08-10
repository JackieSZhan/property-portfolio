package com.jackie.accountingservice.dto;

import com.jackie.accountingservice.enums.ChargeCategory;
import com.jackie.accountingservice.enums.ChargeType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class ChargeRequestDto {

    @NotNull
    @Positive
    private Long propertyId;

    @Positive
    private Long unitId;

    @Positive
    private Long leaseId;

    @NotNull
    private ChargeType chargeType;

    @NotNull
    private ChargeCategory category;

    @NotBlank
    @Size(max = 500)
    private String description;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal amount;

    @NotNull
    private LocalDate chargeDate;

    @NotNull
    private LocalDate dueDate;

    @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$", message = "must use YYYY-MM format")
    private String billingPeriod;

    @PositiveOrZero
    private Long version;
}
