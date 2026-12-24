package com.literandltx.jwtoauthdemo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserManagementController {

    @GetMapping
    public void findAllUsers() {

    }

    @GetMapping("/{id}")
    public void findUserById() {

    }

    @PatchMapping("/{id}/role")
    public void updateUserRole() {

    }

    @DeleteMapping("/{id}")
    public void deleteUserById() {

    }

}
