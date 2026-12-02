package com.jikgwan.auth;

import com.jikgwan.global.error.BusinessException;
import com.jikgwan.global.error.ErrorCode;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 로컬 개발과 테스트용. 토큰 문자열을 그대로 제공자 사용자 ID로 씁니다.
 * 실제 카카오·네이버·애플 검증기는 social.provider=real일 때 등록합니다.
 */
@Component
@ConditionalOnProperty(name = "social.provider", havingValue = "mock", matchIfMissing = true)
public class MockSocialTokenVerifier implements SocialTokenVerifier {

    @Override
    public String verify(SocialProvider provider, String token) {
        if (token == null || token.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }
        return token;
    }
}
