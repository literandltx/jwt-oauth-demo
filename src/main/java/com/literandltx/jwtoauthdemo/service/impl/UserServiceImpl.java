package com.literandltx.jwtoauthdemo.service.impl;

import com.literandltx.jwtoauthdemo.dto.UserResponseDto;
import com.literandltx.jwtoauthdemo.mapper.UserMapper;
import com.literandltx.jwtoauthdemo.model.User;
import com.literandltx.jwtoauthdemo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    @Override
    public UserResponseDto me(User user) {
        return userMapper.toUserResponseDto(user);
    }

}
