package com.literandltx.jwtoauthdemo.exception.custom;

public class InvalidFileFormatException extends FileProcessingException {
    public InvalidFileFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}

