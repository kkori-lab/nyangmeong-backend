package com.nyangmeong.community.dto;

/**
 * [최저시급 조회 응답]
 * - 관리자 설정(SYS_STNG)의 현재 값
 * - lowstHrwgAplcnYr는 적용 연도, lowstHrwgAmt는 시간당 최저시급(원)
 */
public record MinimumWageResponse(String lowstHrwgAplcnYr, Long lowstHrwgAmt) {
}
