package com.nyangmeong.pet.dto;

/**
 * [포인트 내역이 있는 연월]
 * - GET /point-ledgers/months, 최신순
 * - yearMonth는 yyyy-MM
 */
public record PointLedgerMonthSummary(String yearMonth) {
}
