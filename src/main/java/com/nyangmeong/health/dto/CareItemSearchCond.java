package com.nyangmeong.health.dto;

import lombok.Data;

/**
 * [케어 항목 검색 조건]
 * - careArtclNm 으로 같은 이름 항목 확인
 */
@Data
public class CareItemSearchCond {

    /** 케어항목명 */
    private String careArtclNm;
}
