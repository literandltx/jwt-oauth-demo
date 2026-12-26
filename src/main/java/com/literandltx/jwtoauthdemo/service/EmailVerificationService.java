package com.literandltx.jwtoauthdemo.service;

import com.literandltx.jwtoauthdemo.model.User;
import org.springframework.stereotype.Service;

@Service
public interface EmailVerificationService {

    void sendVerification(User user);

    boolean verify(String token);

}