package com.nyangmeong.community.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * [관리자 뉴스 분류 키워드 등록 요청]
 * - mpngCd는 카테고리 코드(CMUG06), kwrdCn은 1~50자, 쉼표 불가
 */
public record AdminNewsKeywordCreateRequest(@NotBlank String mpngCd, @NotBlank String kwrdCn) {
}
