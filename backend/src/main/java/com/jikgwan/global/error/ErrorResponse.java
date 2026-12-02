package com.jikgwan.global.error;

/** 실패 응답 { "error": { "code": ..., "message": ... } } */
public record ErrorResponse(Body error) {

    public static ErrorResponse of(ErrorCode code, String message) {
        return new ErrorResponse(new Body(code.name(), message));
    }

    public record Body(String code, String message) {
    }
}
