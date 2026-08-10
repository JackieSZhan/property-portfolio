package com.jackie.accountingservice.dto;

import com.jackie.accountingservice.enums.AccountingStatus;
import com.jackie.accountingservice.enums.ChargeCategory;
import com.jackie.accountingservice.enums.ChargeType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Builder
public class ChargeResponseDto {
    private Long id;
    private Long propertyId;
    private Long unitId;
    private Long leaseId;
    private ChargeType chargeType;
    private ChargeCategory category;
    private String description;
    private BigDecimal amount;
    private BigDecimal amountPaid;
    private BigDecimal amountDue;
    private LocalDate chargeDate;
    private LocalDate dueDate;
    private String billingPeriod;
    private AccountingStatus status;
    private boolean overdue;
    private String createdByEmail;
    private Long version;
    private Instant createdAt;
    private Instant updatedAt;
}
