package com.jackie.propertyportfolio.service;


import com.jackie.propertyportfolio.dto.UserRequestDto;
import com.jackie.propertyportfolio.dto.UserResponseDto;

import java.util.List;

public interface UserService {

    UserResponseDto createUser(UserRequestDto request);

    UserResponseDto findUserById(Long id);

    List<UserResponseDto> getAllUsers();

    List<UserResponseDto> searchUsers(String keyword);

    UserResponseDto updateUser (UserRequestDto request, Long id);

    void deleteUser (Long id);

    UserResponseDto updateUserStatus(Boolean active, Long id);

}
