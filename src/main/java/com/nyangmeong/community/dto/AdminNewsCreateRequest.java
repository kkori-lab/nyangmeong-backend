package com.nyangmeong.community.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * [관리자 뉴스 등록 요청]
 * - 출처는 관리자 등록(CMUC0023)
 * - newsTtl은 1~200자, newsCn(요약)은 1~1000자, 앞뒤 공백 제거
 * - atchFileSn은 먼저 올린 썸네일, 없으면 null
 */
public record AdminNewsCreateRequest(@NotBlank String newsTtl, @NotBlank String newsCn, @NotBlank String newsClsfCd,
        Long atchFileSn) {
}
