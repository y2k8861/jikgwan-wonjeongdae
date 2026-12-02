package com.jikgwan.global.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "입력값을 확인해 주세요"),
    AUTH_REQUIRED(HttpStatus.UNAUTHORIZED, "로그인이 필요해요"),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "다시 로그인해 주세요"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "권한이 없어요"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "찾을 수 없어요"),

    ONBOARDING_REQUIRED(HttpStatus.FORBIDDEN, "가입 절차를 먼저 마쳐 주세요"),
    IDENTITY_REQUIRED(HttpStatus.FORBIDDEN, "본인 확인을 먼저 해 주세요"),
    DUPLICATE_CI(HttpStatus.CONFLICT, "이미 가입한 계정이 있어요"),
    REJOIN_RESTRICTED(HttpStatus.FORBIDDEN, "탈퇴 후 30일이 지나야 다시 가입할 수 있어요"),
    UNDER_AGE(HttpStatus.FORBIDDEN, "만 19세 이상만 가입할 수 있어요"),
    NICKNAME_TAKEN(HttpStatus.CONFLICT, "이미 쓰고 있는 닉네임이에요"),
    BANNED_WORD(HttpStatus.BAD_REQUEST, "쓸 수 없는 단어가 들어 있어요"),
    REQUIRED_TERMS(HttpStatus.BAD_REQUEST, "필수 항목에 모두 동의해 주세요"),

    POST_FULL(HttpStatus.CONFLICT, "모집이 마감됐어요"),
    POST_CLOSED(HttpStatus.CONFLICT, "신청할 수 없는 모집글이에요"),
    ALREADY_APPLIED(HttpStatus.CONFLICT, "이미 신청한 모집글이에요"),
    CONDITION_MISMATCH(HttpStatus.FORBIDDEN, "모집 조건에 맞지 않아요"),
    APPLY_RESTRICTED(HttpStatus.FORBIDDEN, "노쇼 기록 때문에 지금은 신청하거나 모집할 수 없어요"),
    DUPLICATE_POST(HttpStatus.CONFLICT, "이 경기에 이미 열린 모집글이 있어요"),
    BLOCKED_USER(HttpStatus.FORBIDDEN, "차단 관계인 사용자예요"),
    OWN_POST(HttpStatus.BAD_REQUEST, "내 모집글에는 신청할 수 없어요"),
    INVALID_STATE(HttpStatus.CONFLICT, "지금 상태에서는 할 수 없어요"),
    GAME_NOT_AVAILABLE(HttpStatus.CONFLICT, "이미 시작했거나 취소된 경기예요");

    private final HttpStatus status;
    private final String message;
}
