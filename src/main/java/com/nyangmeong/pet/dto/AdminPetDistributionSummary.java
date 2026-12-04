package com.nyangmeong.pet.dto;

import lombok.Data;

/**
 * [관리자 대시보드 반려동물 종/품종 분포]
 * - 기간 조건 없이 지금 등록된 반려동물 기준
 */
@Data
public class AdminPetDistributionSummary {
    /** 종 이름 */
    private String petSeNm;
    /** 품종 이름, 직접 입력한 품종이면 "직접 입력" */
    private String vrtyNm;
    /** 마릿수 */
    private long cnt;
}
