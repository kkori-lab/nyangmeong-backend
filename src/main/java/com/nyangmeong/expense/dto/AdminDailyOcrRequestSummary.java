package com.nyangmeong.expense.dto;

import java.time.LocalDate;

import lombok.Data;

/**
 * [관리자 대시보드 일별 OCR 요청 수]
 * - 영수증 등록 수, 출처/상태 가리지 않음
 */
@Data
public class AdminDailyOcrRequestSummary {
    /** 일자 */
    private LocalDate ymd;
    /** 요청 수 */
    private long cnt;
}
