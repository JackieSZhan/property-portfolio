package com.jackie.userservice.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserResponseDto {
    private Long id;
    private String email;
    private String fullName;
    private String role;
    private Boolean status;
}
