package com.literandltx.jwtoauthdemo.security.oauth2;

import com.literandltx.jwtoauthdemo.dto.AuthTokenDto;
import com.literandltx.jwtoauthdemo.email.EmailService;
import com.literandltx.jwtoauthdemo.email.strategy.GreetingEmail;
import com.literandltx.jwtoauthdemo.model.OAuthAccount;
import com.literandltx.jwtoauthdemo.model.Role;
import com.literandltx.jwtoauthdemo.model.RoleName;
import com.literandltx.jwtoauthdemo.model.User;
import com.literandltx.jwtoauthdemo.repository.OAuthAccountRepository;
import com.literandltx.jwtoauthdemo.repository.RefreshTokenRepository;
import com.literandltx.jwtoauthdemo.repository.RoleRepository;
import com.literandltx.jwtoauthdemo.repository.UserRepository;
import com.literandltx.jwtoauthdemo.security.AuthenticationService;
import jakarta.persistence.EntityNotFoundException;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OAuth2AuthenticationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final OAuthAccountRepository oauthAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationService authenticationService;
    private final EmailService emailService;

    @Transactional
    public AuthTokenDto login(String provider, String providerUserId, String email) {
        User user = oauthAccountRepository.findByProviderAndProviderUserId(provider, providerUserId)
                .map(OAuthAccount::getUser)
                .map(this::ensureActiveUser)
                .orElseGet(() -> linkOrCreateUser(provider, providerUserId, email));

        AuthTokenDto tokens = authenticationService.issueTokens(user);
        log.info("OAuth2 authentication succeeded: provider={}, userId={}", provider, user.getId());
        return tokens;
    }

    private User linkOrCreateUser(String provider, String providerUserId, String email) {
        if (email == null || email.isBlank()) {
            log.warn("OAuth2 login rejected: missing email for provider={}, providerUserId={}", provider, providerUserId);
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("email_not_found", "Email is required to sign in with OAuth2", null)
            );
        }

        User user = userRepository.findByEmail(email)
                .map(this::ensureActiveUser)
                .map(this::claimIfUnverified)
                .orElseGet(() -> createUser(email));

        OAuthAccount oauthAccount = OAuthAccount.builder()
                .user(user)
                .provider(provider)
                .providerUserId(providerUserId)
                .build();

        oauthAccountRepository.save(oauthAccount);
        log.info("Linked OAuth2 account: provider={}, userId={}", provider, user.getId());
        return user;
    }

    private User createUser(String email) {
        Role userRole = roleRepository.findByName(RoleName.USER)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Role '" + RoleName.USER + "' not found in the database."));

        User newUser = User.builder()
                .email(email)
                .emailVerified(true)
                .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                .roles(Set.of(userRole))
                .build();

        User savedUser = userRepository.save(newUser);
        emailService.send(savedUser.getEmail(), new GreetingEmail());
        log.info("Registered new user via OAuth2: userId={}", savedUser.getId());
        return savedUser;
    }

    private User ensureActiveUser(User user) {
        if (user.isDeleted()) {
            throw new DisabledException("User account is deleted");
        }
        return user;
    }

    private User claimIfUnverified(User user) {
        if (!user.isEmailVerified()) {
            user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            refreshTokenRepository.revokeAllByUserId(user.getId());
            user.setEmailVerified(true);
            emailService.send(user.getEmail(), new GreetingEmail());
        }
        return user;
    }

}
