package com.jackie.accountingservice.dto;

import com.jackie.accountingservice.enums.PaymentDirection;
import com.jackie.accountingservice.enums.PaymentMethod;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Builder
public class PaymentResponseDto {
    private Long id;
    private Long propertyId;
    private Long chargeId;
    private Long vendorBillId;
    private PaymentDirection direction;
    private BigDecimal amount;
    private LocalDate paymentDate;
    private PaymentMethod paymentMethod;
    private String referenceNumber;
    private String note;
    private String createdByEmail;
    private Instant createdAt;
}
