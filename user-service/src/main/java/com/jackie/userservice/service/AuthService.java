package com.jackie.userservice.service;

import com.jackie.userservice.dto.AuthResponseDto;
import com.jackie.userservice.dto.LoginRequestDto;

public interface AuthService {

    AuthResponseDto login(LoginRequestDto request);
}
