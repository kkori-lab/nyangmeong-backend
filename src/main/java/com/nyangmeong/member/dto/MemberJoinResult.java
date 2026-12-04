package com.nyangmeong.member.dto;

/**
 * [회원가입 결과]
 * - 닉네임 설정 쿠키 발급에 응답에 없는 회원번호가 필요
 */
public record MemberJoinResult(Long mbrSn, MemberResponse response) {
}
