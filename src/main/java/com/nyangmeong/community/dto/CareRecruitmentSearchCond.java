package com.nyangmeong.community.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.nyangmeong.global.aitool.AiCode;

import lombok.Data;

/**
 * [펫돌봄 모집 검색 조건]
 * - 모두 선택, 주면 AND
 * - rcrtSttsCd는 없으면 전체, 모집중은 PCAC0001
 * - rgnSn은 하위 지역 포함
 * - prtcBgngDe ~ prtcEndDe는 일정이 겹치는 글, 일정 없는 글은 빠짐
 * - petSizeCd는 강아지 포함 글의 크기 필터, 고양이만 고르면 무시
 * - mineYn true면 내 글만 조회
 */
@Data
public class CareRecruitmentSearchCond {
    @AiCode("PCAG01")
    private String rcrtSttsCd;
    private boolean mineYn;
    private Long rgnSn;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate prtcBgngDe;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate prtcEndDe;
    @AiCode("PETG01")
    private String petSeCd;
    private String petSizeCd;
}

