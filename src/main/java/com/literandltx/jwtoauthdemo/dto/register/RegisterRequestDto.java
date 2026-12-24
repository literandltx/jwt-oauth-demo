package com.literandltx.jwtoauthdemo.dto.register;

public record RegisterRequestDto(
        String name,
        String email,
        String password
) {
}
