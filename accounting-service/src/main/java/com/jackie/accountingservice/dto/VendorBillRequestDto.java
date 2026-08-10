package com.jackie.accountingservice.dto;

import com.jackie.accountingservice.enums.ExpenseCategory;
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
public class VendorBillRequestDto {

    @NotNull
    @Positive
    private Long propertyId;

    @Positive
    private Long unitId;

    @Positive
    private Long workOrderId;

    @NotNull
    @Positive
    private Long vendorId;

    @Size(max = 100)
    private String invoiceNumber;

    @NotBlank
    @Size(max = 500)
    private String description;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal amount;

    @NotNull
    private LocalDate billDate;

    private LocalDate dueDate;

    @NotNull
    private ExpenseCategory category;

    @PositiveOrZero
    private Long version;
}
