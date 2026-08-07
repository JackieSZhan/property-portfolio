package com.jackie.propertyportfolio.controller;

import com.jackie.propertyportfolio.dto.AuthResponseDto;
import com.jackie.propertyportfolio.dto.LoginRequestDto;
import com.jackie.propertyportfolio.dto.UserRequestDto;
import com.jackie.propertyportfolio.dto.UserResponseDto;
import com.jackie.propertyportfolio.security.CustomUserDetails;
import com.jackie.propertyportfolio.security.CustomUserDetailsService;
import com.jackie.propertyportfolio.security.JwtService;
import com.jackie.propertyportfolio.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(@Valid @RequestBody UserRequestDto request) {
        UserResponseDto created = userService.createUser(request);
        return ResponseEntity.ok(created);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        String token = jwtService.generateToken(userDetails);

        return ResponseEntity.ok(AuthResponseDto.builder()
                .token(token)
                .email(userDetails.getUsername())
                .build());
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> getCurrentUser(@AuthenticationPrincipal CustomUserDetails currentUser) {
        Long currentUserId = currentUser.getUser().getId();
        return ResponseEntity.ok(userService.getUserById(currentUserId));
    }
}

