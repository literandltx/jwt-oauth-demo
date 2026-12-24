package com.literandltx.jwtoauthdemo.dto.login;

public record LoginRequestDto(
    String email,
    String password
) {
}