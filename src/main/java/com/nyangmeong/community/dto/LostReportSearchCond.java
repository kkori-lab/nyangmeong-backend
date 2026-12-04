package com.nyangmeong.community.dto;

import com.nyangmeong.global.aitool.AiCode;

import lombok.Data;

/**
 * [실종 제보 검색 조건]
 * - 모두 선택, 주면 AND (FN-CMU-002-02/03/04)
 * - wtnsPrd는 최종 목격 일시 구간 TODAY/WEEK/MONTH/OVER_MONTH
 * - keyword는 제목/지역명/품종/특징에 든 글자
 * - rgnSn은 하위 지역 포함
 * - mineYn true면 내 글만, 만료 글 포함
 */
@Data
public class LostReportSearchCond {
    @AiCode("CMUG03")
    private String lostTpofSttsCd;
    private Long rgnSn;
    @AiCode("PETG01")
    private String petSeCd;
    private String wtnsPrd;
    private String keyword;
    private boolean mineYn;
}
