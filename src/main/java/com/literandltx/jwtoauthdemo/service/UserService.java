package com.literandltx.jwtoauthdemo.service;

import com.literandltx.jwtoauthdemo.dto.UserResponseDto;
import com.literandltx.jwtoauthdemo.model.User;
import org.springframework.stereotype.Service;

@Service
public interface UserService {

    UserResponseDto me(User user);

}