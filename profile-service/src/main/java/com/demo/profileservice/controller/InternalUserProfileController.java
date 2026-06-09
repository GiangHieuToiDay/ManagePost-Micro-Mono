package com.demo.profileservice.controller;


import com.demo.profileservice.dto.request.ApiResponse;
import com.demo.profileservice.dto.request.UserProfileRequest;
import com.demo.profileservice.dto.response.UserProfileResponse;
import com.demo.profileservice.service.UserProfileService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@FieldDefaults( level = AccessLevel.PRIVATE, makeFinal = true)
public class InternalUserProfileController {

    UserProfileService userProfileService;

    @PostMapping("/internal/user")
    ApiResponse<UserProfileResponse> createUserProfile(@RequestBody UserProfileRequest req) {
        return ApiResponse.<UserProfileResponse>builder()
                .result(userProfileService.createUserProfile(req))
                .build();
    }

}
