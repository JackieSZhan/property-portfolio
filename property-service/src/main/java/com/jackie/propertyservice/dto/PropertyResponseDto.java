package com.jackie.propertyservice.dto;

import com.jackie.propertyservice.enums.PropertyType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PropertyResponseDto {
    private Long id;
    private String name;
    private String address;
    private String city;
    private String state;
    private String zipCode;
    private PropertyType type;
    private Boolean status;
}
