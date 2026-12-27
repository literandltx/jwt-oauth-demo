package com.literandltx.jwtoauthdemo.email.strategy;

public record GreetingEmail() implements EmailStrategy {

    @Override
    public String subject() {
        return "Welcome!";
    }

    @Override
    public String body() {
        return "Your email is verified. Welcome aboard!";
    }

}
