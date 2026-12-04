package com.nyangmeong.health.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * [기타검사 목록 검색 조건]
 */
@Data
public class EtcInspectionSearchCond {

    /** 검진기록일련번호 */
    @NotNull
    private Long ckupRcdSn;
}
