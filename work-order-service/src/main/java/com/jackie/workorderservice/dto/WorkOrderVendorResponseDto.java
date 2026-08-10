package com.jackie.workorderservice.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class WorkOrderVendorResponseDto {
    private Long id;
    private String displayName;
}
