package com.jackie.accountingservice.dto;

import com.jackie.accountingservice.enums.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class PaymentRequestDto {

    @Positive
    private Long chargeId;

    @Positive
    private Long vendorBillId;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal amount;

    @NotNull
    private LocalDate paymentDate;

    @NotNull
    private PaymentMethod paymentMethod;

    @Size(max = 100)
    private String referenceNumber;

    @Size(max = 500)
    private String note;
}
