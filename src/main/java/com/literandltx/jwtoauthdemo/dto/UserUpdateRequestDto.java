package com.literandltx.jwtoauthdemo.dto;

import com.literandltx.jwtoauthdemo.model.RoleName;

public record UserUpdateRequestDto(
        RoleName role
) {
}
