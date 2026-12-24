package com.literandltx.jwtoauthdemo.dto;

public record AuthResponseDto(
        String accessToken,
        UserResponseDto user
) {
}
