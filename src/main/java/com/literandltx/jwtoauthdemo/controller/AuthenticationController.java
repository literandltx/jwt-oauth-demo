package com.literandltx.jwtoauthdemo.controller;

import com.literandltx.jwtoauthdemo.dto.AuthResponseDto;
import com.literandltx.jwtoauthdemo.dto.register.RegisterRequestDto;
import com.literandltx.jwtoauthdemo.dto.register.RegisterResponseDto;
import com.literandltx.jwtoauthdemo.security.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponseDto> register(@RequestBody @Valid RegisterRequestDto requestDto) {
        RegisterResponseDto response = authenticationService.register(requestDto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login() {
        return null;
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDto> refresh() {
        return null;
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return null;
    }

    @GetMapping("/me")
    public ResponseEntity<AuthResponseDto> me() {
        return null;
    }

}
