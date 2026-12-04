package com.nyangmeong.member.dto;

/**
 * [SNS 가입 확인 토큰에 담은 값]
 * - SnsSignupTokenManager가 암호화해 signupTkn으로 주고받음
 * - mblTelno는 정규화한 번호, 제공자가 안 줬거나 형식이 틀리면 null, issuedAt/expiresAt은 에포크 초
 */
public record SnsSignupClaims(String snsOffrCd, String offrAcntId, String email, String mblTelno, boolean ageCnfrmd,
        long issuedAt, long expiresAt) {
}
