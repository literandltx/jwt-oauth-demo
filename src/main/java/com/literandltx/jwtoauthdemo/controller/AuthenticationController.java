package com.literandltx.jwtoauthdemo.controller;

import com.literandltx.jwtoauthdemo.dto.AuthResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthenticationController {

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDto> register() {
        return null;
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
