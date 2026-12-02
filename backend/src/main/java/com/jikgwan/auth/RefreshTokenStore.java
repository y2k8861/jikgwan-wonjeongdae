package com.jikgwan.auth;

import com.jikgwan.global.security.JwtProperties;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Refresh 토큰은 무작위 문자열로 만들어 Redis에 "refresh:{token}" → userId로 저장합니다.
 * 재발급하면 기존 토큰을 지우고 새 토큰을 줍니다(회전).
 */
@Component
@RequiredArgsConstructor
public class RefreshTokenStore {

    private static final String PREFIX = "refresh:";

    private final StringRedisTemplate redis;
    private final JwtProperties properties;

    public String issue(Long userId) {
        String token = UUID.randomUUID().toString() + UUID.randomUUID();
        redis.opsForValue().set(PREFIX + token, String.valueOf(userId), properties.refreshTtl());
        return token;
    }

    /** 토큰을 꺼내면서 지웁니다. 같은 토큰은 한 번만 쓸 수 있습니다. */
    public Optional<Long> consume(String token) {
        String value = redis.opsForValue().getAndDelete(PREFIX + token);
        return Optional.ofNullable(value).map(Long::valueOf);
    }

    public void revoke(String token) {
        redis.delete(PREFIX + token);
    }
}
