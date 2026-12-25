package com.literandltx.jwtoauthdemo.security;

import com.literandltx.jwtoauthdemo.config.env.JwtConfig;
import com.literandltx.jwtoauthdemo.dto.AuthTokenDto;
import com.literandltx.jwtoauthdemo.dto.login.LoginRequestDto;
import com.literandltx.jwtoauthdemo.dto.register.RegisterRequestDto;
import com.literandltx.jwtoauthdemo.dto.register.RegisterResponseDto;
import com.literandltx.jwtoauthdemo.exception.custom.UserAlreadyExistsException;
import com.literandltx.jwtoauthdemo.mapper.UserMapper;
import com.literandltx.jwtoauthdemo.model.RefreshToken;
import com.literandltx.jwtoauthdemo.model.Role;
import com.literandltx.jwtoauthdemo.model.RoleName;
import com.literandltx.jwtoauthdemo.model.User;
import com.literandltx.jwtoauthdemo.repository.RefreshTokenRepository;
import com.literandltx.jwtoauthdemo.repository.RoleRepository;
import com.literandltx.jwtoauthdemo.repository.UserRepository;
import com.literandltx.jwtoauthdemo.security.util.AccessTokenGenerator;
import com.literandltx.jwtoauthdemo.security.util.RefreshTokenGenerator;
import com.literandltx.jwtoauthdemo.security.util.TokenHashUtil;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@RequiredArgsConstructor
@Service
public class AuthenticationService {

    private final JwtConfig jwtConfig;
    private final PasswordEncoder passwordEncoder;
    private final AccessTokenGenerator accessTokenGenerator;
    private final RefreshTokenGenerator refreshTokenGenerator;
    private final AuthenticationManager authenticationManager;

    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    public RegisterResponseDto register(RegisterRequestDto request) {
        log.info("Attempting to register new user with email: {}", request.email());

        checkEmailAvailability(request.email());

        Role userRole = roleRepository.findByName(RoleName.USER)
                .orElseThrow(() -> new EntityNotFoundException("Role '" + RoleName.USER + "' not found in the database."));

        User user = userMapper.toEntity(
                request,
                passwordEncoder.encode(request.password()),
                userRole
        );

        User savedUser = userRepository.save(user);
        log.info("User registered with id: {} and email: {}", savedUser.getId(), savedUser.getEmail());

        return userMapper.toResponseDto(savedUser);
    }

    public AuthTokenDto login(LoginRequestDto request) {
        log.info("Attempting authentication for user: {}", request.email());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        String username = authentication.getName();
        log.info("User successfully authenticated: {}", username);

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> {
                    log.error("Authenticated user not found in database: {}", username);
                    return new RuntimeException("User not found");
                });

        String refreshTokenString = refreshTokenGenerator.generateRefreshToken();
        String accessTokenString = accessTokenGenerator.generateAccessToken(user, jwtConfig.expiration());

        log.info("Attempting refresh and access tokens generation: {}", username);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(TokenHashUtil.sha256(refreshTokenString))
                .expiresAt(Instant.now().plusMillis(jwtConfig.refresh().expiration()))
                .build();

        refreshTokenRepository.save(refreshToken);
        log.info("Generated new access and refresh tokens for user: {}", username);

        return new AuthTokenDto(accessTokenString, refreshTokenString);
    }

    public void refresh() {

    }

    public void logout() {

    }

    private void checkEmailAvailability(String email) {
        if (userRepository.existsByEmail(email)) {
            log.warn("Operation failed. The email '{}' is already in use.", email);
            throw new UserAlreadyExistsException("The email address '" + email + "' is already in use.");
        }
    }

}