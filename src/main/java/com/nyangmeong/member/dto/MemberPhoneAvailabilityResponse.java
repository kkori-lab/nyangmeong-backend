package com.nyangmeong.member.dto;

/**
 * [휴대전화번호 중복확인 응답]
 * - normalizedMblTelno는 공백/하이픈 제거, +82는 국내 표기로 통일
 */
public record MemberPhoneAvailabilityResponse(String normalizedMblTelno, boolean available) {
}
