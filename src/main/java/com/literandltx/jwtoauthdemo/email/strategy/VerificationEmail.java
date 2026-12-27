package com.literandltx.jwtoauthdemo.email.strategy;

public record VerificationEmail(String link) implements EmailStrategy {

    @Override
    public String subject() {
        return "Verify your email";
    }

    @Override
    public String body() {
        return "Open this link to verify your email (valid for 24 hours):\n" + link;
    }

}
