package com.nyangmeong.health.dto;

import com.nyangmeong.global.aitool.AiCode;

import lombok.Data;

/**
 * [검사 수치 목록 검색 조건]
 * - 검진기록 1건 단위, ckupRcdSn이 없으면 반려동물 전체
 */
@Data
public class InspectionValueSearchCond {

    /** 검진기록일련번호 */
    private Long ckupRcdSn;
    /** 검사항목공통코드(HLTG12) */
    @AiCode("HLTG12")
    private String inspArtclCd;
}
