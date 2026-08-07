package com.jackie.userservice.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponseDto {
    private String token;
    private String tokenType;
    private Long expiresIn;
    private String email;
}
