package com.nyangmeong.auth.dto;

import com.nyangmeong.global.error.ErrorCode;

/**
 * [로그인 결과]
 * - 실패도 예외 대신 결과로 돌려줌, 실패 횟수 기록이 롤백되지 않고 data에 상태를 실을 수 있게
 * - 성공이면 mbrSn/response, 실패면 error/limits
 */
public record LoginResult(Long mbrSn, LoginResponse response, ErrorCode error, LoginAttemptLimitResponse limits) {

    public static LoginResult success(Long mbrSn, LoginResponse response) {
        return new LoginResult(mbrSn, response, null, null);
    }

    public static LoginResult fail(ErrorCode error, LoginAttemptLimitResponse limits) {
        return new LoginResult(null, null, error, limits);
    }

    public boolean succeeded() {
        return error == null;
    }
}
