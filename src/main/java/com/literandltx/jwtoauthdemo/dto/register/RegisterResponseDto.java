package com.literandltx.jwtoauthdemo.dto.register;

import com.literandltx.jwtoauthdemo.model.RoleName;

public record RegisterResponseDto(
        String name,
        String email,
        RoleName role
) {
}
