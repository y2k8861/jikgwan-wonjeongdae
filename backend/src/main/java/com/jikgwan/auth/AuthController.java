package com.jikgwan.auth;

import com.jikgwan.auth.AuthDtos.OAuthLoginRequest;
import com.jikgwan.auth.AuthDtos.RefreshRequest;
import com.jikgwan.auth.AuthDtos.TokenResponse;
import com.jikgwan.global.common.ApiResponse;
import jakarta.validation.Valid;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/oauth/{provider}")
    public ApiResponse<TokenResponse> login(@PathVariable String provider, @Valid @RequestBody OAuthLoginRequest request) {
        SocialProvider socialProvider = SocialProvider.valueOf(provider.toUpperCase(Locale.ROOT));
        return ApiResponse.of(authService.login(socialProvider, request.token()));
    }

    @PostMapping("/refresh")
    public ApiResponse<TokenResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ApiResponse.of(authService.refresh(request.refreshToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest request) {
        authService.logout(request.refreshToken());
        return ResponseEntity.noContent().build();
    }
}
