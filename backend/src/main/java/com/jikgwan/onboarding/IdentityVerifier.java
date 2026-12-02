package com.jikgwan.onboarding;

import com.jikgwan.user.Gender;
import java.time.LocalDate;

/**
 * 본인인증 결과를 확인합니다. 실서비스는 포트원 구현이 인증 ID로 CI, 성별, 생년월일을 조회하고,
 * 포트폴리오 단계에서는 MockIdentityVerifier가 입력값으로 CI 대용 해시를 만듭니다.
 */
public interface IdentityVerifier {

    Result verify(OnboardingDtos.IdentityRequest request);

    record Result(String ci, Gender gender, LocalDate birthDate) {
    }
}
