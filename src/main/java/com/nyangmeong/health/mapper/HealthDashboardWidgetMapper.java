package com.nyangmeong.health.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.nyangmeong.health.dto.HealthDashboardWidgetSummary;

/**
 * [건강기록 대시보드 항목 매퍼]
 * - MBR_DSHBD_WDGT
 */
@Mapper
public interface HealthDashboardWidgetMapper {

    /**
     * 대시보드 항목 전부, 회원이 저장한 순서 (없으면 공통코드 기본 순서)
     * - petSn이 null 이면 저장한 행 없이 기본 순서
     */
    List<HealthDashboardWidgetSummary> selectWidgetList(@Param("mbrSn") Long mbrSn, @Param("petSn") Long petSn,
            @Param("prntComCd") String prntComCd);

    /**
     * 회원이 저장한 행이 하나라도 있는지(반려동물 무관, 튜토리얼 자동 열림용)
     */
    boolean existsByMember(@Param("mbrSn") Long mbrSn);

    /**
     * 항목 하나의 표시여부/순서 저장 (이미 있으면 바꿈)
     */
    int upsertWidget(@Param("mbrSn") Long mbrSn, @Param("petSn") Long petSn,
            @Param("dshbdWdgtCd") String dshbdWdgtCd, @Param("indctYn") String indctYn,
            @Param("sortSeq") int sortSeq);

    /**
     * 반려동물의 행 전부 삭제(모든 회원)
     */
    int deleteByPetSn(@Param("petSn") Long petSn);
}
