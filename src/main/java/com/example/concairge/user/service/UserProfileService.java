package com.example.concairge.user.service;

import com.example.concairge.auth.entity.User;
import com.example.concairge.auth.repository.UserRepository;
import com.example.concairge.common.exception.NotFoundException;
import com.example.concairge.user.dto.UpdateUserProfileRequest;
import com.example.concairge.user.dto.UserProfileResponse;
import com.example.concairge.user.dto.UserSummaryResponse;
import com.example.concairge.user.entity.UserProfile;
import com.example.concairge.user.mapper.UserProfileMapper;
import com.example.concairge.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final UserRepository userRepository;
    private final UserProfileMapper mapper;

    @Transactional(readOnly = true)
    public UserProfileResponse getMyProfile(Long userId) {
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultProfile(userId));
        return mapper.toResponse(profile);
    }

    @Transactional
    public UserProfileResponse updateMyProfile(Long userId, UpdateUserProfileRequest request) {
        log.info("Updating profile for user: {}", userId);

        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultProfile(userId));

        if (request.getFirstName() != null) {
            profile.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            profile.setLastName(request.getLastName());
        }
        if (request.getPhoneNumber() != null) {
            profile.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getPhotoUrl() != null) {
            profile.setPhotoUrl(request.getPhotoUrl());
        }
        if (request.getBuildingName() != null) {
            profile.setBuildingName(request.getBuildingName());
        }
        if (request.getApartmentNumber() != null) {
            profile.setApartmentNumber(request.getApartmentNumber());
        }

        profile = userProfileRepository.save(profile);
        log.info("Profile updated for user: {}", userId);

        return mapper.toResponse(profile);
    }

    @Transactional
    public void deleteMyProfile(Long userId) {
        log.info("Deleting profile for user: {}", userId);
        userProfileRepository.deleteByUserId(userId);
    }

    @Transactional(readOnly = true)
    public UserSummaryResponse getUserSummary(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        UserProfile profile = userProfileRepository.findByUserId(userId).orElse(null);

        return UserSummaryResponse.builder()
                .id(user.getId())
                .login(user.getLogin())
                .email(user.getEmail())
                .role(user.getRole())
                .emailVerified(user.getEmailVerified())
                .firstName(profile != null ? profile.getFirstName() : null)
                .lastName(profile != null ? profile.getLastName() : null)
                .photoUrl(profile != null ? profile.getPhotoUrl() : null)
                .build();
    }

    @Transactional(readOnly = true)
    public boolean isProfileCompleted(Long userId) {
        return userProfileRepository.findByUserId(userId)
                .map(UserProfile::getProfileCompleted)
                .orElse(false);
    }

    private UserProfile createDefaultProfile(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("User not found");
        }

        UserProfile profile = UserProfile.builder()
                .userId(userId)
                .profileCompleted(false)
                .build();

        return userProfileRepository.save(profile);
    }
}
