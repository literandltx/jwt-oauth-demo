package com.literandltx.jwtoauthdemo.email.strategy;

public record PasswordResetEmail(String link) implements EmailStrategy {

    @Override
    public String subject() {
        return "Reset your password";
    }

    @Override
    public String body() {
        return "Open this link to set a new password:\n" + link;
    }

}
