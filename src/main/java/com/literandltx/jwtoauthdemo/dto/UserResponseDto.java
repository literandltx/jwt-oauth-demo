package com.literandltx.jwtoauthdemo.dto;

import com.literandltx.jwtoauthdemo.model.RoleName;

public record UserResponseDto(
        Long id,
        String name,
        String email,
        RoleName role
) {
}
