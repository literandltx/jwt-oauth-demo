package com.literandltx.jwtoauthdemo.security;

import com.literandltx.jwtoauthdemo.dto.AuthResponseDto;
import com.literandltx.jwtoauthdemo.dto.register.RegisterRequestDto;
import com.literandltx.jwtoauthdemo.dto.register.RegisterResponseDto;
import com.literandltx.jwtoauthdemo.exception.custom.UserAlreadyExistsException;
import com.literandltx.jwtoauthdemo.mapper.UserMapper;
import com.literandltx.jwtoauthdemo.model.Role;
import com.literandltx.jwtoauthdemo.model.RoleName;
import com.literandltx.jwtoauthdemo.model.User;
import com.literandltx.jwtoauthdemo.repository.RoleRepository;
import com.literandltx.jwtoauthdemo.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class AuthenticationService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;

    public RegisterResponseDto register(RegisterRequestDto request) {
        log.info("Attempting to register new user with email: {}", request.email());

        checkEmailAvailability(request.email());

        Role userRole = roleRepository.findByName(RoleName.USER)
                .orElseThrow(() -> new EntityNotFoundException("Role '" + RoleName.USER + "' not found in the database."));

        User user = userMapper.toEntity(
                request,
                passwordEncoder.encode(request.password()),
                userRole
        );

        User savedUser = userRepository.save(user);
        log.info("User registered with id: {} and email: {}", savedUser.getId(), savedUser.getEmail());

        return userMapper.toResponseDto(savedUser);
    }

    public void login() {

    }

    public void refresh() {

    }

    public void logout() {

    }

    private void checkEmailAvailability(String email) {
        if (userRepository.existsByEmail(email)) {
            log.warn("Operation failed. The email '{}' is already in use.", email);
            throw new UserAlreadyExistsException("The email address '" + email + "' is already in use.");
        }
    }

}