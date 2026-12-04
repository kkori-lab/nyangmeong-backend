package com.nyangmeong.health.dto;

import com.nyangmeong.global.aitool.AiCode;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * [검진기록 목록 검색 조건]
 * - year 없으면 전체 연도 조회
 */
@Data
public class CheckupSearchCond {

    /** 조회 연도 */
    @Min(1900)
    @Max(2200)
    private Integer year;
    /** 검진유형공통코드 */
    @AiCode("HLTG01")
    private String ckupTypeCd;
}

