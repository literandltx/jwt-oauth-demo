package com.literandltx.jwtoauthdemo.controller;

import com.literandltx.jwtoauthdemo.dto.UserResponseDto;
import com.literandltx.jwtoauthdemo.dto.UserUpdateRequestDto;
import com.literandltx.jwtoauthdemo.mapper.UserMapper;
import com.literandltx.jwtoauthdemo.model.User;
import com.literandltx.jwtoauthdemo.repository.UserRepository;
import com.literandltx.jwtoauthdemo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserManagementController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponseDto>> findAllUsers(@AuthenticationPrincipal User user) {
        List<UserResponseDto> response = userService.findAllUsers(user);
        return ResponseEntity
                .ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public ResponseEntity<UserResponseDto> findUserById(
            @PathVariable Long id,
            @AuthenticationPrincipal User user
    ) {
        UserResponseDto response = userService.findUserById(id, user);
        return ResponseEntity
                .ok(response);
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDto> updateUserRole(
            @PathVariable Long id,
            @RequestBody @Valid UserUpdateRequestDto updateRequestDto,
            @AuthenticationPrincipal User user
    ) {
        UserResponseDto response = userService.updateUserRole(id, updateRequestDto, user);
        return ResponseEntity
                .ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUserById(
            @PathVariable Long id,
            @AuthenticationPrincipal User user
    ) {
        userService.deleteUserById(id, user);
        return ResponseEntity
                .noContent()
                .build();
    }

}
