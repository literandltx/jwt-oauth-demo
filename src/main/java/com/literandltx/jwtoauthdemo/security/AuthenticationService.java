package com.literandltx.jwtoauthdemo.security;

import com.literandltx.jwtoauthdemo.config.env.JwtConfig;
import com.literandltx.jwtoauthdemo.dto.AuthTokenDto;
import com.literandltx.jwtoauthdemo.dto.login.LoginRequestDto;
import com.literandltx.jwtoauthdemo.dto.register.RegisterRequestDto;
import com.literandltx.jwtoauthdemo.dto.register.RegisterResponseDto;
import com.literandltx.jwtoauthdemo.exception.custom.TokenRefreshException;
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
import com.literandltx.jwtoauthdemo.service.EmailVerificationService;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
public class AuthenticationService {

    private final JwtConfig jwtConfig;
    private final PasswordEncoder passwordEncoder;
    private final AccessTokenGenerator accessTokenGenerator;
    private final RefreshTokenGenerator refreshTokenGenerator;
    private final AuthenticationManager authenticationManager;
    private final EmailVerificationService emailVerificationService;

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
        emailVerificationService.sendVerification(savedUser);

        log.info("User registered with id: {} and email: {}", savedUser.getId(), savedUser.getEmail());
        return userMapper.toResponseDto(savedUser);
    }

    public AuthTokenDto login(LoginRequestDto request) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        } catch (AuthenticationException e) {
            log.warn("Login failed: reason={}", e.getClass().getSimpleName());
            throw e;
        }

        User user = (User) authentication.getPrincipal();

        // TODO: Replace hard login block with limited-access role (e.g., ROLE_UNVERIFIED)
        // so unverified users can still resend the verification email or update their address.
//        if (user != null && !user.isEmailVerified()) {
//            log.warn("Login failed: reason=email_not_verified, userId={}", user.getId());
//            throw new DisabledException("Email is not verified");
//        }

        String refreshTokenString = refreshTokenGenerator.generateRefreshToken();
        String accessTokenString = accessTokenGenerator.generateAccessToken(user, jwtConfig.expiration());

        refreshTokenRepository.save(RefreshToken.builder()
                .user(user)
                .tokenHash(TokenHashUtil.sha256(refreshTokenString))
                .expiresAt(Instant.now().plusMillis(jwtConfig.refresh().expiration()))
                .build());

        log.info("Login succeeded: userId={}", user.getId());
        return new AuthTokenDto(accessTokenString, refreshTokenString);
    }

    @Transactional(noRollbackFor = TokenRefreshException.class)
    public AuthTokenDto refresh(String oldRefreshTokenRaw) {
        String oldRefreshTokenHash = TokenHashUtil.sha256(oldRefreshTokenRaw);

        RefreshToken oldRefreshToken = refreshTokenRepository.findByTokenHash(oldRefreshTokenHash)
                .orElseThrow(() -> new TokenRefreshException("Invalid refresh token"));

        User user = oldRefreshToken.getUser();

        if (oldRefreshToken.isRevoked()) {
            if (oldRefreshToken.getReplacedByHash() != null) {
                log.warn("Refresh token reuse detected, revoking all tokens: userId={}, tokenId={}",
                        user.getId(), oldRefreshToken.getId());
                refreshTokenRepository.revokeAllByUserId(user.getId());
            } else {
                log.warn("Token refresh failed: reason=revoked, userId={}, tokenId={}",
                        user.getId(), oldRefreshToken.getId());
            }
            throw new TokenRefreshException("Invalid refresh token");
        }

        if (oldRefreshToken.isExpired()) {
            log.info("Token refresh failed: reason=expired, userId={}", user.getId());
            throw new TokenRefreshException("Refresh token has expired");
        }

        if (user.isDeleted()) {
            log.warn("Token refresh failed: reason=user_deleted, userId={}", user.getId());
            refreshTokenRepository.revokeAllByUserId(user.getId());
            throw new TokenRefreshException("Invalid refresh token");
        }

        String newRefreshTokenRaw = refreshTokenGenerator.generateRefreshToken();
        String newRefreshTokenHash = TokenHashUtil.sha256(newRefreshTokenRaw);

        oldRefreshToken.setRevoked(true);
        oldRefreshToken.setReplacedByHash(newRefreshTokenHash);

        refreshTokenRepository.save(RefreshToken.builder()
                .user(user)
                .tokenHash(newRefreshTokenHash)
                .expiresAt(Instant.now().plusMillis(jwtConfig.refresh().expiration()))
                .build());

        String accessTokenString = accessTokenGenerator.generateAccessToken(user, jwtConfig.expiration());

        log.info("Token refreshed: userId={}", user.getId());
        return new AuthTokenDto(accessTokenString, newRefreshTokenRaw);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        String hashRefreshToken = TokenHashUtil.sha256(rawRefreshToken);

        refreshTokenRepository.findByTokenHash(hashRefreshToken)
                .filter(token -> !token.isRevoked())
                .ifPresent(token -> {
                    token.setRevoked(true);
                    log.info("Logout succeeded: userId={}", token.getUser().getId());
                });
    }

    @Transactional
    public AuthTokenDto issueTokens(User user) {
        String refreshTokenString = refreshTokenGenerator.generateRefreshToken();
        String accessTokenString = accessTokenGenerator.generateAccessToken(user, jwtConfig.expiration());

        refreshTokenRepository.save(RefreshToken.builder()
                .user(user)
                .tokenHash(TokenHashUtil.sha256(refreshTokenString))
                .expiresAt(Instant.now().plusMillis(jwtConfig.refresh().expiration()))
                .build());

        return new AuthTokenDto(accessTokenString, refreshTokenString);
    }

    private void checkEmailAvailability(String email) {
        if (userRepository.existsByEmail(email)) {
            log.warn("Operation failed. The email '{}' is already in use.", email);
            throw new UserAlreadyExistsException("The email address '" + email + "' is already in use.");
        }
    }

}
