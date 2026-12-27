package com.literandltx.jwtoauthdemo.email;

import com.literandltx.jwtoauthdemo.email.strategy.EmailStrategy;

public record EmailRequest(String to, EmailStrategy strategy) {}
