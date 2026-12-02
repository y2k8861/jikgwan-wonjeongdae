package com.jikgwan.global.common;

import com.fasterxml.jackson.annotation.JsonInclude;

/** 성공 응답 { "data": ..., "meta": { "nextCursor": ... } } */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(T data, Meta meta) {

    public static <T> ApiResponse<T> of(T data) {
        return new ApiResponse<>(data, null);
    }

    public static <T> ApiResponse<T> page(T data, String nextCursor) {
        return new ApiResponse<>(data, new Meta(nextCursor));
    }

    public record Meta(String nextCursor) {
    }
}
