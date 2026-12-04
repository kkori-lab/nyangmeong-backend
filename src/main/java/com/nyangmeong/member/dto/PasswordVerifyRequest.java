package com.nyangmeong.member.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * [현재 비밀번호 확인 요청]
 * - 회원정보 수정 진입 전 본인 확인
 * - 형식 규칙 없음(로그인과 같음), 원문이 로그에 남지 않게 toString 막음
 */
public record PasswordVerifyRequest(
        @NotBlank(message = "비밀번호를 입력해 주세요.") String pswd) {

    @Override
    public String toString() {
        return "PasswordVerifyRequest[***]";
    }
}
