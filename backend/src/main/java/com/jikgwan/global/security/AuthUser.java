package com.jikgwan.global.security;

/** 인증된 요청의 주체. 컨트롤러에서 @AuthenticationPrincipal AuthUser로 받습니다. */
public record AuthUser(Long id, String role) {
}
