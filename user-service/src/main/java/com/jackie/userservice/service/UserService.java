package com.jackie.userservice.service;

import com.jackie.userservice.dto.RegisterRequestDto;
import com.jackie.userservice.dto.UserResponseDto;

import java.util.List;

public interface UserService {

    UserResponseDto register(RegisterRequestDto request);

    UserResponseDto getById(Long id);

    List<UserResponseDto> getAll();
}
