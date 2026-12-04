package com.nyangmeong.community.dto;

/**
 * [오늘의 건강팁 노출 자리]
 * - 지정 글은 hlthInfoExpsrSeq 값, 자동 선정 글은 null
 */
public record HealthTipSlot(Integer hlthInfoExpsrSeq, PostSummary post) {
}
