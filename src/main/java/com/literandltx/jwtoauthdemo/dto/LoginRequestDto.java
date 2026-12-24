package com.literandltx.jwtoauthdemo.dto;

public record LoginRequestDto(
    String email,
    String password
) {
}