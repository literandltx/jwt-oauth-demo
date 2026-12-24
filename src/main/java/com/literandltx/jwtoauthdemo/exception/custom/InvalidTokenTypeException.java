package com.literandltx.jwtoauthdemo.exception.custom;

public class InvalidTokenTypeException extends RuntimeException {
    public InvalidTokenTypeException(String message) {
        super(message);
    }
}
