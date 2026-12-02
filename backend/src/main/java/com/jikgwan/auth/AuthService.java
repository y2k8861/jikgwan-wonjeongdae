package com.jikgwan.auth;

import com.jikgwan.auth.AuthDtos.TokenResponse;
import com.jikgwan.global.error.BusinessException;
import com.jikgwan.global.error.ErrorCode;
import com.jikgwan.global.security.JwtProvider;
import com.jikgwan.user.User;
import com.jikgwan.user.UserRepository;
import com.jikgwan.user.UserStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SocialTokenVerifier socialTokenVerifier;
    private final SocialAccountRepository socialAccountRepository;
    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;
    private final RefreshTokenStore refreshTokenStore;

    /** 처음 보는 소셜 계정이면 PENDING_ONBOARDING 회원을 만들고 토큰을 줍니다. */
    @Transactional
    public TokenResponse login(SocialProvider provider, String token) {
        String providerUserId = socialTokenVerifier.verify(provider, token);
        User user = socialAccountRepository.findByProviderAndProviderUserId(provider, providerUserId)
                .flatMap(account -> userRepository.findById(account.getUserId()))
                .filter(u -> u.getStatus() != UserStatus.WITHDRAWN)
                .orElseGet(() -> register(provider, providerUserId));
        if (user.getStatus() == UserStatus.SUSPENDED) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "이용이 제한된 계정이에요");
        }
        return issue(user);
    }

    @Transactional(readOnly = true)
    public TokenResponse refresh(String refreshToken) {
        Long userId = refreshTokenStore.consume(refreshToken)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_TOKEN));
        User user = userRepository.findById(userId)
                .filter(u -> u.getStatus() != UserStatus.WITHDRAWN)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_TOKEN));
        return issue(user);
    }

    public void logout(String refreshToken) {
        refreshTokenStore.revoke(refreshToken);
    }

    private User register(SocialProvider provider, String providerUserId) {
        // 탈퇴 회원의 소셜 연결은 지우지 않으므로, 같은 소셜 계정으로 다시 오면 연결을 새 회원으로 옮깁니다.
        socialAccountRepository.findByProviderAndProviderUserId(provider, providerUserId)
                .ifPresent(socialAccountRepository::delete);
        socialAccountRepository.flush();
        User user = userRepository.save(User.newPending());
        socialAccountRepository.save(new SocialAccount(user.getId(), provider, providerUserId));
        return user;
    }

    private TokenResponse issue(User user) {
        return new TokenResponse(
                jwtProvider.createAccessToken(user.getId(), user.getRole().name()),
                refreshTokenStore.issue(user.getId()),
                user.getStatus() == UserStatus.PENDING_ONBOARDING);
    }
}
