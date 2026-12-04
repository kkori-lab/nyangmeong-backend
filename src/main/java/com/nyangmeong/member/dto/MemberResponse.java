package com.nyangmeong.member.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * [회원 응답]
 * - 이메일/휴대전화번호는 복호화한 값
 * - joinDt/lastLgnDt는 계정 정보 표시용, 첫 로그인 전이면 lastLgnDt는 null
 */
public record MemberResponse(String acntEml, String mbrNcnm, String mblTelno, Long atchFileSn, String joinPathCd,
        boolean ncnmStngCmptnYn, List<MemberSnsAccountSummary> snsAcntLinks, LocalDateTime joinDt,
        LocalDateTime lastLgnDt) {
}
