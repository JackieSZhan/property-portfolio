package com.jackie.workorderservice.dto;

import com.jackie.workorderservice.enums.WorkOrderStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class WorkOrderRequestDto {

    @NotNull
    @Positive
    private Long propertyId;

    @Positive
    private Long unitId;

    @Positive
    private Long vendorId;

    @NotBlank
    @Size(max = 150)
    private String title;

    @NotBlank
    @Size(max = 2000)
    private String description;

    private WorkOrderStatus status;

    @DecimalMin(value = "0.00")
    private BigDecimal estimate;

    @Size(max = 100)
    private String invoiceNumber;

    @DecimalMin(value = "0.00")
    private BigDecimal amountDue;

    private LocalDate paymentDueDate;

    @PositiveOrZero
    private Long version;
}
