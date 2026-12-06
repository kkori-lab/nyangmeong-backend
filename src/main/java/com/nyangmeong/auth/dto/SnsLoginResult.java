package com.nyangmeong.auth.dto;

/**
 * [SNS 로그인 결과]
 * - loginMbrSn은 로그인에 성공했을 때만 값이 있고, 있을 때만 컨트롤러가 로그인 쿠키 발급
 */
public record SnsLoginResult(Long loginMbrSn, SnsLoginResponse response) {

    public static SnsLoginResult login(Long mbrSn, SnsLoginResponse response) {
        return new SnsLoginResult(mbrSn, response);
    }

    public static SnsLoginResult notLoggedIn(SnsLoginResponse response) {
        return new SnsLoginResult(null, response);
    }
}
