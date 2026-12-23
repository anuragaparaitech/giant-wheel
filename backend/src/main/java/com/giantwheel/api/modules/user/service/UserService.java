package com.giantwheel.api.modules.user.service;

import com.giantwheel.api.common.exception.DuplicateResourceException;
import com.giantwheel.api.common.exception.UnauthorizedException;
import com.giantwheel.api.modules.user.dto.UpdateProfileRequest;
import com.giantwheel.api.modules.user.dto.UserProfileResponse;
import com.giantwheel.api.modules.user.entity.User;
import com.giantwheel.api.modules.user.entity.UserStatus;
import com.giantwheel.api.modules.user.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long userId) {

        User user = getActiveUser(userId);

        return mapToProfileResponse(user);
    }

    @Transactional
    public UserProfileResponse updateProfile(
            Long userId,
            UpdateProfileRequest request) {

        User user = getActiveUser(userId);

        if (request.phone() != null &&
                userRepository.existsByPhoneAndIdNot(
                        request.phone(), userId)) {

            throw new DuplicateResourceException(
                    "Phone number is already registered"
            );
        }

        user.setFullName(request.fullName().trim());

        user.setPhone(request.phone());

        user.setLuckyColor(
                request.luckyColor() == null
                        ? null
                        : request.luckyColor().toUpperCase(Locale.ROOT)
        );

        User updatedUser = userRepository.save(user);

        return mapToProfileResponse(updatedUser);
    }

    private User getActiveUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UnauthorizedException("Invalid account")
                );

        if (user.getStatus() != UserStatus.ACTIVE) {

            throw new UnauthorizedException(
                    "Account is not active"
            );
        }

        return user;
    }

    private UserProfileResponse mapToProfileResponse(User user) {

        return new UserProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getLuckyColor(),
                user.getRole().name(),
                user.getStatus().name()
        );
    }
}