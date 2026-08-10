package com.jackie.workorderservice.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VendorRequestDto {

    @Size(max = 100)
    private String fullName;

    @Size(max = 150)
    private String companyName;
}
