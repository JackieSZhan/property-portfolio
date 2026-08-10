package com.jackie.workorderservice.dto;

import com.jackie.workorderservice.enums.WorkOrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkOrderStatusRequestDto {

    @NotNull
    private WorkOrderStatus status;

    @NotNull
    @PositiveOrZero
    private Long version;
}
