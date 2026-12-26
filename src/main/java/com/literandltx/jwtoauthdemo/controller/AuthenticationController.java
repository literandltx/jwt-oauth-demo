package com.literandltx.jwtoauthdemo.controller;

import com.literandltx.jwtoauthdemo.config.env.JwtConfig;
import com.literandltx.jwtoauthdemo.config.env.WebPropertiesConfig;
import com.literandltx.jwtoauthdemo.dto.AuthTokenDto;
import com.literandltx.jwtoauthdemo.dto.UserResponseDto;
import com.literandltx.jwtoauthdemo.dto.login.LoginRequestDto;
import com.literandltx.jwtoauthdemo.dto.login.LoginResponseDto;
import com.literandltx.jwtoauthdemo.dto.register.RegisterRequestDto;
import com.literandltx.jwtoauthdemo.dto.register.RegisterResponseDto;
import com.literandltx.jwtoauthdemo.model.User;
import com.literandltx.jwtoauthdemo.security.AuthenticationService;
import com.literandltx.jwtoauthdemo.security.util.SecurityConstants;
import com.literandltx.jwtoauthdemo.service.EmailVerificationService;
import com.literandltx.jwtoauthdemo.service.UserService;
import jakarta.validation.Valid;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final JwtConfig jwtConfig;
    private final WebPropertiesConfig webPropertiesConfig;
    private final AuthenticationService authenticationService;
    private final UserService userService;
    private final EmailVerificationService emailVerificationService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponseDto> register(@RequestBody @Valid RegisterRequestDto requestDto) {
        RegisterResponseDto response = authenticationService.register(requestDto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody @Valid LoginRequestDto requestDto) {
        AuthTokenDto tokens = authenticationService.login(requestDto);
        ResponseCookie cookie = refreshCookie(tokens.refreshToken(), refreshTtl());

        LoginResponseDto response = new LoginResponseDto(tokens.accessToken());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDto> refresh(
            @CookieValue(name = SecurityConstants.REFRESH_TOKEN_COOKIE_NAME) String refreshToken
    ) {
        AuthTokenDto tokens = authenticationService.refresh(refreshToken);
        ResponseCookie cookie = refreshCookie(tokens.refreshToken(), refreshTtl());

        LoginResponseDto response = new LoginResponseDto(tokens.accessToken());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = SecurityConstants.REFRESH_TOKEN_COOKIE_NAME, required = false) String refreshToken
    ) {
        if (refreshToken != null) {
            authenticationService.logout(refreshToken);
        }

        ResponseCookie cookie = refreshCookie("", Duration.ZERO);

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }

    @GetMapping("/verify-email")
    public ResponseEntity<Void> verifyEmail(@RequestParam String token) {
        return emailVerificationService.verify(token)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.badRequest().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> me(@AuthenticationPrincipal User user) {
        UserResponseDto response = userService.me(user);
        return ResponseEntity
                .ok(response);
    }

    private ResponseCookie refreshCookie(String value, Duration maxAge) {
        return ResponseCookie.from(SecurityConstants.REFRESH_TOKEN_COOKIE_NAME, value)
                .httpOnly(true)
                .secure(webPropertiesConfig.cookie().secure())
                .sameSite(webPropertiesConfig.cookie().sameSite())
                .path("/api/auth")
                .maxAge(maxAge)
                .build();
    }

    private Duration refreshTtl() {
        return Duration.ofMillis(jwtConfig.refresh().expiration());
    }

}
