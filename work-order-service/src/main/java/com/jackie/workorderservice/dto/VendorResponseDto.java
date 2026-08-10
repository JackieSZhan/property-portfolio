package com.jackie.workorderservice.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class VendorResponseDto {
    private Long id;
    private String fullName;
    private String companyName;
    private String displayName;
    private Instant createdAt;
    private Instant updatedAt;
}
