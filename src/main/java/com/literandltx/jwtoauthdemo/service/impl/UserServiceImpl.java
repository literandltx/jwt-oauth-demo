package com.literandltx.jwtoauthdemo.service.impl;

import com.literandltx.jwtoauthdemo.dto.UserResponseDto;
import com.literandltx.jwtoauthdemo.dto.UserUpdateRequestDto;
import com.literandltx.jwtoauthdemo.mapper.UserMapper;
import com.literandltx.jwtoauthdemo.model.Role;
import com.literandltx.jwtoauthdemo.model.User;
import com.literandltx.jwtoauthdemo.repository.RefreshTokenRepository;
import com.literandltx.jwtoauthdemo.repository.RoleRepository;
import com.literandltx.jwtoauthdemo.repository.UserRepository;
import com.literandltx.jwtoauthdemo.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto me(User user) {
        return userMapper.toUserResponseDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDto> findAllUsers(User user) {
        return userRepository.findAllByIsDeletedFalse().stream()
                .map(userMapper::toUserResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto findUserById(Long userId, User user) {
        return userMapper.toUserResponseDto(getActiveUser(userId));
    }

    @Override
    @Transactional
    public UserResponseDto updateUserRole(Long userId, UserUpdateRequestDto updateRequestDto, User user) {
        User target = getActiveUser(userId);
        Role role = roleRepository.findByName(updateRequestDto.role())
                .orElseThrow(() -> new IllegalStateException("Role not seeded: " + updateRequestDto.role()));

        target.getRoles().clear();
        target.getRoles().add(role);

        log.info("User role updated: actorId={}, targetId={}, role={}", user.getId(), userId, updateRequestDto.role());
        return userMapper.toUserResponseDto(target);
    }

    @Override
    @Transactional
    public void deleteUserById(Long userId, User user) {
        if (user.getId().equals(userId)) {
            throw new ValidationException("User cannot delete yourself");
        }
        User target = getActiveUser(userId);
        target.setDeleted(true);
        refreshTokenRepository.revokeAllByUserId(userId);

        log.info("User deleted: actorId={}, targetId={}", user.getId(), userId);
    }

    private User getActiveUser(Long id) {
        return userRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

}
