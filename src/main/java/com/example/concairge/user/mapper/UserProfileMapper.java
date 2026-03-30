package com.example.concairge.user.mapper;

import com.example.concairge.user.dto.UserProfileResponse;
import com.example.concairge.user.entity.UserProfile;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserProfileMapper {

    UserProfileResponse toResponse(UserProfile userProfile);
}
