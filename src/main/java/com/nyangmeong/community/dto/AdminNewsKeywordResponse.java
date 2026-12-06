package com.nyangmeong.community.dto;

import com.nyangmeong.community.domain.NewsKeyword;

/**
 * [관리자 뉴스 분류 키워드 항목]
 * - mpngCd는 카테고리 코드(CMUG06), sortSeq는 수집 분류 때 검사 순서
 */
public record AdminNewsKeywordResponse(Long kwrdDictSn, String mpngCd, String kwrdCn, Integer sortSeq) {

    public static AdminNewsKeywordResponse from(NewsKeyword keyword) {
        return new AdminNewsKeywordResponse(keyword.getKwrdDictSn(), keyword.getMpngCd(), keyword.getKwrdCn(),
                keyword.getSortSeq());
    }
}
