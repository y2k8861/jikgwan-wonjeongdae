package com.jikgwan.onboarding;

import com.jikgwan.global.common.ApiResponse;
import com.jikgwan.global.security.AuthUser;
import com.jikgwan.onboarding.OnboardingDtos.IdentityRequest;
import com.jikgwan.onboarding.OnboardingDtos.OnboardingStatus;
import com.jikgwan.onboarding.OnboardingDtos.PreferencesRequest;
import com.jikgwan.onboarding.OnboardingDtos.ProfileRequest;
import com.jikgwan.onboarding.OnboardingDtos.TermsRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/onboarding")
@RequiredArgsConstructor
public class OnboardingController {

    private final OnboardingService onboardingService;

    @GetMapping
    public ApiResponse<OnboardingStatus> status(@AuthenticationPrincipal AuthUser user) {
        return ApiResponse.of(onboardingService.getStatus(user.id()));
    }

    @PostMapping("/identity")
    public ApiResponse<OnboardingStatus> identity(@AuthenticationPrincipal AuthUser user,
                                                  @RequestBody IdentityRequest request) {
        return ApiResponse.of(onboardingService.verifyIdentity(user.id(), request));
    }

    @PutMapping("/profile")
    public ApiResponse<OnboardingStatus> profile(@AuthenticationPrincipal AuthUser user,
                                                 @Valid @RequestBody ProfileRequest request) {
        return ApiResponse.of(onboardingService.updateProfile(user.id(), request));
    }

    @PutMapping("/preferences")
    public ApiResponse<OnboardingStatus> preferences(@AuthenticationPrincipal AuthUser user,
                                                     @Valid @RequestBody PreferencesRequest request) {
        return ApiResponse.of(onboardingService.updatePreferences(user.id(), request));
    }

    @PostMapping("/terms")
    public ApiResponse<OnboardingStatus> terms(@AuthenticationPrincipal AuthUser user,
                                               @Valid @RequestBody TermsRequest request) {
        return ApiResponse.of(onboardingService.agreeTerms(user.id(), request));
    }
}
