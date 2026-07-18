package com.jackie.propertyportfolio.dto;

import com.jackie.propertyportfolio.enums.PropertyType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyRequestDto {
    @Size(max = 100, message = "Property Name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Address is Required")
    @Size(max = 200, message = "Address must not exceed 200 characters")
    private String address1;

    @Size(max = 100, message = "Address line 2 must not exceed 100 characters")
    private String address2;

    @NotBlank(message = "City is Required")
    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @NotBlank(message = "State is Required")
    @Size(max = 2, message = "State must not exceed 2 characters")
    private String state;

    @NotBlank(message = "ZipCode is Required")
    @Size(max = 20, message = "ZipCode must not exceed 20 characters")
    private String zipCode;

    @NotNull(message = "Property type is required")
    private PropertyType type;

    private Boolean active;
}
