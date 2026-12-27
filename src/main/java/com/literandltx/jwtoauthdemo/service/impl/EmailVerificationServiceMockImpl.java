package com.literandltx.jwtoauthdemo.service.impl;

import com.literandltx.jwtoauthdemo.model.User;
import com.literandltx.jwtoauthdemo.repository.UserRepository;
import com.literandltx.jwtoauthdemo.service.EmailVerificationService;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailVerificationServiceMockImpl implements EmailVerificationService {

    private final UserRepository userRepository;
    private final Map<String, Long> tokens = new ConcurrentHashMap<>();

    @Override
    public void sendVerification(User user) {
        String token = UUID.randomUUID().toString();
        tokens.put(token, user.getId());
        log.info("MOCK EMAIL: http://localhost:8080/api/auth/verify-email?token={}", token);
    }

    @Override
    @Transactional
    public boolean verify(String token) {
        Long userId = tokens.remove(token);
        if (userId == null) {
            return false;
        }
        userRepository.findById(userId).ifPresent(u -> u.setEmailVerified(true));
        return true;
    }

}
