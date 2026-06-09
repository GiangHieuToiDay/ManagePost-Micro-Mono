package com.demo.profileservice.service;


import com.demo.profileservice.dto.request.UserProfileRequest;
import com.demo.profileservice.dto.response.UserProfileResponse;
import com.demo.profileservice.entity.UserProfile;
import com.demo.profileservice.mapper.UserProfileMapper;
import com.demo.profileservice.repository.UserProfileRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserProfileService {

    UserProfileRepository repo;
    UserProfileMapper mapper;

    public UserProfileResponse createUserProfile(UserProfileRequest userProfileRequest) {
        UserProfile userProfile = mapper.toUserProfile(userProfileRequest);
        repo.save(userProfile);
        return mapper.toUserProfileResponse(userProfile);
    }

    public UserProfileResponse getProfile(String id) {
        UserProfile user = repo.findById(id).orElse(null);
        return mapper.toUserProfileResponse(user);
    }

    public List<UserProfileResponse> getProfiles() {
        List<UserProfile> userProfiles = repo.findAll();
        return  userProfiles.stream().map(mapper :: toUserProfileResponse).toList();
    }





}
