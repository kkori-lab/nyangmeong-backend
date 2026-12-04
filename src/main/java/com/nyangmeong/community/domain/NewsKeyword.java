package com.nyangmeong.community.domain;

import lombok.Data;

/**
 * [뉴스 분류 키워드]
 * - KWRD_DICT 중 뉴스 분류 용도(AIMC0039)의 행
 * - kwrdCn: 키워드, 관리자 화면은 한 행에 하나, 예전 데이터는 쉼표로 이어진 행일 수 있음
 * - kwrdDictSn/sortSeq 는 관리자 키워드 관리에서만 채움
 */
@Data
public class NewsKeyword {
    private Long kwrdDictSn;
    private String mpngCd;
    private String kwrdCn;
    private Integer sortSeq;
}
