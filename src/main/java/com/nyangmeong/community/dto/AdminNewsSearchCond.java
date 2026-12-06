package com.nyangmeong.community.dto;

import lombok.Data;

/**
 * [관리자 뉴스 검색 조건]
 * - newsSrcCd는 출처 코드(CMUG07), 없으면 전체
 * - newsClsfCd는 카테고리 코드(CMUG06), 없으면 전체
 */
@Data
public class AdminNewsSearchCond {
    private String newsSrcCd;
    private String newsClsfCd;
}
