package com.demo.profileservice.mapper;


import com.demo.profileservice.dto.request.UserProfileRequest;
import com.demo.profileservice.dto.response.UserProfileResponse;
import com.demo.profileservice.entity.UserProfile;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserProfileMapper {
    UserProfile toUserProfile(UserProfileRequest userProfileRequest);
    UserProfileResponse toUserProfileResponse(UserProfile userProfile);
}
