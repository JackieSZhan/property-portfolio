package com.jackie.propertyportfolio.service;

import com.jackie.propertyportfolio.aop.LogExecutionTime;
import com.jackie.propertyportfolio.dto.UserRequestDto;
import com.jackie.propertyportfolio.dto.UserResponseDto;
import com.jackie.propertyportfolio.entity.User;
import com.jackie.propertyportfolio.exception.DuplicateResourceException;
import com.jackie.propertyportfolio.exception.ResourceNotFoundException;
import com.jackie.propertyportfolio.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    @LogExecutionTime
    public UserResponseDto createUser(UserRequestDto request) {
        userRepository.findByEmailIgnoreCase(request.getEmail()).ifPresent(existing -> {
            throw new DuplicateResourceException(
                    "A user with email " + request.getEmail() + " already exists");
        });

        User user = User.builder()
                .email(request.getEmail())
                .fullName(request.getFullName())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("USER")
                .active(true)
                .build();

        return toResponseDto(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    @LogExecutionTime
    public UserResponseDto findUserById(Long id) {
        User user = findUserOrThrow(id);
        return toResponseDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDto> getAllUsers() {
        return new ArrayList<UserResponseDto>(userRepository.findAll().stream()
                .map(this::toResponseDto)
                .toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDto> searchUsers(String keyword) {
        return new ArrayList<UserResponseDto>(userRepository.searchByKeyword(keyword).stream()
                .map(this::toResponseDto)
                .toList());
    }

    @Override
    @Transactional
    @LogExecutionTime
    public UserResponseDto updateUser(UserRequestDto request, Long id) {
        User user = findUserOrThrow(id);

        if (!user.getEmail().equalsIgnoreCase(request.getEmail())) {
            userRepository.findByEmailIgnoreCase(request.getEmail()).ifPresent(existing -> {
                throw new DuplicateResourceException(
                        "A User with Email: " + request.getEmail() + " Already Exist!");
            });
        }

        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        return toResponseDto(userRepository.save(user));
    }

    @Override
    @Transactional
    @LogExecutionTime
    public void deleteUser(Long id) {
        User user = findUserOrThrow(id);
        userRepository.delete(user);
    }

    @Override
    @Transactional
    @LogExecutionTime
    public UserResponseDto updateUserStatus(Boolean active, Long id) {
        User user = findUserOrThrow(id);
        user.setActive(active);
        return toResponseDto(userRepository.save(user));
    }

    public User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    public UserResponseDto toResponseDto(User user) {

        return UserResponseDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .active(user.getActive())
                .build();
    }
}
