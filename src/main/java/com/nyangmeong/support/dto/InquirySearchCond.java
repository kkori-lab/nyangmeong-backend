package com.nyangmeong.support.dto;

import com.nyangmeong.global.aitool.AiCode;

import lombok.Data;

/**
 * [1:1 문의 검색 조건]
 * - 처리 상태 필터, 없으면 전체
 */
@Data
public class InquirySearchCond {
    @AiCode("CSCG03")
    private String inqryPrcsSttsCd;
}
