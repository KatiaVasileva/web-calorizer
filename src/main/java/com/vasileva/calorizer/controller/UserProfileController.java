package com.vasileva.calorizer.controller;

import com.vasileva.calorizer.dto.DailyLimitRequest;
import com.vasileva.calorizer.model.user.UserProfileOut;
import com.vasileva.calorizer.model.user.UserProfileUpdateIn;
import com.vasileva.calorizer.service.UserProfileService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(("/api/v1/profile"))
@AllArgsConstructor
public class UserProfileController {

    private final UserProfileService userProfileService;

    @GetMapping
    public UserProfileOut getUserProfile (Authentication authentication) {
        return userProfileService.getUserProfile(authentication.getName());
    }

    @PatchMapping
    public UserProfileOut updateUserProfile (Authentication authentication,
                                             @RequestBody @Valid UserProfileUpdateIn request) {
        return userProfileService.updateUserProfile(authentication.getName(), request);
    }

    @PutMapping("/limits")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void saveLimits(Authentication authentication,
                           @RequestBody @Valid DailyLimitRequest request
    ) {
        userProfileService.saveLimits(authentication.getName(), request);
    }
}
