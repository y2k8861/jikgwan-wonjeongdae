package com.jikgwan.global.security;

import com.jikgwan.global.error.ErrorCode;
import com.jikgwan.user.UserRepository;
import com.jikgwan.user.UserStatus;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 온보딩을 마치지 않은 회원(PENDING_ONBOARDING)은 인증·온보딩 API만 쓸 수 있습니다.
 * 상태는 가입 중에 바뀌므로 토큰에 넣지 않고 요청마다 확인합니다.
 */
@Component
@RequiredArgsConstructor
public class OnboardingGuardFilter extends OncePerRequestFilter {

    private static final List<String> ALLOWED_PREFIXES = List.of(
            "/api/v1/auth/", "/api/v1/onboarding/", "/api/v1/users/nickname-availability", "/api/v1/uploads/");

    private final UserRepository userRepository;
    private final JsonErrorWriter errorWriter;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AuthUser user && !isAllowed(request.getRequestURI())) {
            var status = userRepository.findStatusById(user.id());
            if (status.isEmpty() || status.get() == UserStatus.WITHDRAWN) {
                errorWriter.write(response, ErrorCode.INVALID_TOKEN);
                return;
            }
            if (status.get() == UserStatus.PENDING_ONBOARDING) {
                errorWriter.write(response, ErrorCode.ONBOARDING_REQUIRED);
                return;
            }
            if (status.get() == UserStatus.SUSPENDED) {
                errorWriter.write(response, ErrorCode.FORBIDDEN);
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private boolean isAllowed(String uri) {
        return ALLOWED_PREFIXES.stream().anyMatch(uri::startsWith);
    }
}
