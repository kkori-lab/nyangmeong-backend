package com.nyangmeong.pet.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * [일별미션 VO]
 * - DAY_MSN 1:1, MBR_SN은 출제 때의 주양육자, CMPTN_MBR_SN은 완료한 회원
 */
@Data
public class DayMsn {
    private Long dayMsnSn;
    private Long careMsnSn;
    private Long petSn;
    private Long mbrSn;
    private Long cmptnMbrSn;
    private LocalDate msnCrtrYmd;
    private Integer prgrsNmtm;
    private Integer givePnt;
    private Integer scorPnt;
    /** 출제 때 CARE_MSN에서 복사한 달성 기준 횟수 (FN-ADM-071-03) */
    private Integer achvCrtrNmtm;
    private LocalDateTime cmptnDt;
    private String cmptnYn;
    private String clclnCfmtnYn;
    private LocalDateTime regDt;
    private LocalDateTime mdfcnDt;
}
