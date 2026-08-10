package com.jackie.workorderservice.dto;

import com.jackie.workorderservice.enums.WorkOrderStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Builder
public class WorkOrderResponseDto {
    private Long id;
    private Long propertyId;
    private Long unitId;
    private WorkOrderVendorResponseDto vendor;
    private String title;
    private String description;
    private WorkOrderStatus status;
    private BigDecimal estimate;
    private String invoiceNumber;
    private BigDecimal amountDue;
    private LocalDate paymentDueDate;
    private String createdByEmail;
    private Long version;
    private Instant createdAt;
    private Instant updatedAt;
}
