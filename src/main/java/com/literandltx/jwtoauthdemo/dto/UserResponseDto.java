package com.literandltx.jwtoauthdemo.dto;

import com.literandltx.jwtoauthdemo.model.Role;

public record UserResponseDto(
        Long id,
        String name,
        String email,
        Role role
) {
}
