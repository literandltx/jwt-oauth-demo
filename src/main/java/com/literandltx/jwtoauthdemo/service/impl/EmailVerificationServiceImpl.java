package com.literandltx.jwtoauthdemo.service.impl;

import com.literandltx.jwtoauthdemo.email.EmailService;
import com.literandltx.jwtoauthdemo.email.strategy.GreetingEmail;
import com.literandltx.jwtoauthdemo.email.strategy.VerificationEmail;
import com.literandltx.jwtoauthdemo.model.User;
import com.literandltx.jwtoauthdemo.model.VerificationToken;
import com.literandltx.jwtoauthdemo.repository.VerificationTokenRepository;
import com.literandltx.jwtoauthdemo.security.util.RefreshTokenGenerator;
import com.literandltx.jwtoauthdemo.security.util.TokenHashUtil;
import com.literandltx.jwtoauthdemo.service.EmailVerificationService;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Primary
@Service
@RequiredArgsConstructor
public class EmailVerificationServiceImpl implements EmailVerificationService {

    private static final Duration TTL = Duration.ofHours(24);

    private final VerificationTokenRepository tokenRepository;
    private final RefreshTokenGenerator tokenGenerator;
    private final EmailService emailService;

    @Value("${app.public-url}")
    private String publicUrl;

    @Override
    @Transactional
    public void sendVerification(User user) {
        String token = tokenGenerator.generateRefreshToken();
        tokenRepository.deleteAllByUserId(user.getId());
        tokenRepository.save(new VerificationToken(
                null, TokenHashUtil.sha256(token), user, Instant.now().plus(TTL)));

        emailService.send(user.getEmail(),
                new VerificationEmail(publicUrl + "/api/auth/verify-email?token=" + token));
        log.info("Verification email requested: userId={}", user.getId());
    }

    @Override
    @Transactional
    public boolean verify(String token) {
        VerificationToken stored = tokenRepository
                .findByTokenHash(TokenHashUtil.sha256(token))
                .orElse(null);

        if (stored == null) {
            log.warn("Email verification failed: reason=unknown_token");
            return false;
        }

        User user = stored.getUser();

        if (!Instant.now().isBefore(stored.getExpiresAt())) {
            log.info("Email verification failed: reason=expired, userId={}", user.getId());
            return false;
        }

        if (user.isEmailVerified()) {
            log.info("Email verification skipped: reason=already_verified, userId={}", user.getId());
            tokenRepository.delete(stored);
            return false;
        }

        user.setEmailVerified(true);
        tokenRepository.delete(stored);
        emailService.send(user.getEmail(), new GreetingEmail());
        log.info("Email verified: userId={}", user.getId());
        return true;
    }

}
