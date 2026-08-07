package com.jackie.propertyservice.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UnitResponseDto {
    private Long id;
    private String unit;
    private Boolean vacant;
    private Long propertyId;
    private String propertyName;
}
