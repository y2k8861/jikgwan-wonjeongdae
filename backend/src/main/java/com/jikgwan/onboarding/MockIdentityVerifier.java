package com.jikgwan.onboarding;

import com.jikgwan.global.error.BusinessException;
import com.jikgwan.global.error.ErrorCode;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** 테스트 모드 본인인증. 이름+생년월일+성별을 CI 대신 씁니다. 같은 입력이면 같은 사람으로 봅니다. */
@Component
@ConditionalOnProperty(name = "identity.provider", havingValue = "mock", matchIfMissing = true)
public class MockIdentityVerifier implements IdentityVerifier {

    @Override
    public Result verify(OnboardingDtos.IdentityRequest request) {
        if (request.name() == null || request.name().isBlank() || request.birthDate() == null || request.gender() == null) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "이름, 생년월일, 성별을 입력해 주세요");
        }
        String ci = "mock:" + request.name().strip() + ":" + request.birthDate() + ":" + request.gender();
        return new Result(ci, request.gender(), request.birthDate());
    }
}
