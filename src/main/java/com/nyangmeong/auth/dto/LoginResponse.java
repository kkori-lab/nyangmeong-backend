package com.nyangmeong.auth.dto;

/**
 * [이메일 로그인 응답]
 * - 토큰은 쿠키로만 내려줌
 * - ncnmReguide는 가입 후 첫 로그인인데 닉네임 설정이 안 끝났을 때만 true
 */
public record LoginResponse(boolean ncnmReguide, String mbrNcnm) {
}

