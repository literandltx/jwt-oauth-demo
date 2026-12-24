package com.literandltx.jwtoauthdemo.dto;

public record RegisterRequestDto(
        String name,
        String email,
        String password
) {
}
