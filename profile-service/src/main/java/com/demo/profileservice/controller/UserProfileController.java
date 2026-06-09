package com.demo.profileservice.controller;


import com.demo.profileservice.dto.request.ApiResponse;
import com.demo.profileservice.dto.request.UserProfileRequest;
import com.demo.profileservice.dto.response.UserProfileResponse;
import com.demo.profileservice.service.UserProfileService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults( level = AccessLevel.PRIVATE, makeFinal = true)
public class UserProfileController {

    UserProfileService userProfileService;

    @GetMapping("/{profileId}")
    ResponseEntity<UserProfileResponse> getUserProfile(@PathVariable String profileId) {
        return ResponseEntity.ok(userProfileService.getProfile(profileId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/users")
    ResponseEntity<List<UserProfileResponse>> getUserProfiles() {
        return ResponseEntity.ok(userProfileService.getProfiles());
    }



}
