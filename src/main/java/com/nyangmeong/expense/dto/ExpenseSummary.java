package com.nyangmeong.expense.dto;

import java.time.LocalDate;

import lombok.Data;

/**
 * [지출 목록 항목]
 * - 목록과 중복 지출 확인 모달에서 같이 씀
 * - petDelYn은 공용이면 null
 */
@Data
public class ExpenseSummary {
    private Long expndSn;
    private LocalDate expndYmd;
    private String expndClsfCd;
    private Long petSn;
    private String petNm;
    private Boolean petDelYn;
    private String dtlMttr;
    private String expndPlcusNm;
    private Long expndAmt;
    private Long recptSn;
}
