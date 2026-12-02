package com.jikgwan.auth;

/**
 * 앱이 받은 소셜 토큰을 검증해 제공자 쪽 사용자 ID를 돌려줍니다.
 * 카카오·네이버는 access token으로 사용자 정보 API를, 애플은 identity token의 서명을 확인합니다.
 */
public interface SocialTokenVerifier {

    String verify(SocialProvider provider, String token);
}
