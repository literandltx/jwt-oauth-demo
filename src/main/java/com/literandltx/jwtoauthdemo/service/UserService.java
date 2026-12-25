package com.literandltx.jwtoauthdemo.service;

import com.literandltx.jwtoauthdemo.dto.UserResponseDto;
import com.literandltx.jwtoauthdemo.dto.UserUpdateRequestDto;
import com.literandltx.jwtoauthdemo.model.User;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public interface UserService {

    UserResponseDto me(User user);

    List<UserResponseDto> findAllUsers(User user);

    UserResponseDto findUserById(Long userId, User user);

    UserResponseDto updateUserRole(Long userId, UserUpdateRequestDto updateRequestDto, User user);

    void deleteUserById(Long userId, User user);

}