package com.jackie.accountingservice.dto;

import com.jackie.accountingservice.enums.AccountingStatus;
import com.jackie.accountingservice.enums.ExpenseCategory;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Builder
public class VendorBillResponseDto {
    private Long id;
    private Long propertyId;
    private Long unitId;
    private Long workOrderId;
    private Long vendorId;
    private String invoiceNumber;
    private String description;
    private BigDecimal amount;
    private BigDecimal amountPaid;
    private BigDecimal amountDue;
    private LocalDate billDate;
    private LocalDate dueDate;
    private ExpenseCategory category;
    private AccountingStatus status;
    private boolean overdue;
    private String createdByEmail;
    private Long version;
    private Instant createdAt;
    private Instant updatedAt;
}
