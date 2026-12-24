package com.literandltx.jwtoauthdemo.mapper;

import com.literandltx.jwtoauthdemo.dto.register.RegisterRequestDto;
import com.literandltx.jwtoauthdemo.dto.register.RegisterResponseDto;
import com.literandltx.jwtoauthdemo.dto.UserResponseDto;
import com.literandltx.jwtoauthdemo.model.Role;
import com.literandltx.jwtoauthdemo.model.User;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(RegisterRequestDto requestDto, String encodedPassword, Role defaultRole) {
        return User.builder()
                .email(requestDto.email())
                .password(encodedPassword)
                .roles(Set.of(defaultRole))
                .build();
    }

    public UserResponseDto toUserResponseDto(User user) {
        Role primaryRole = user.getRoles().stream()
                .filter(role -> !role.isDeleted())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("User has no active roles assigned"));

        return new UserResponseDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                primaryRole.getName()
        );
    }

    public RegisterResponseDto toResponseDto(User user) {
        Role primaryRole = user.getRoles().stream()
                .filter(role -> !role.isDeleted())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("User has no active roles assigned"));

        return new RegisterResponseDto(
                user.getUsername(),
                user.getEmail(),
                primaryRole.getName()
        );
    }
}
