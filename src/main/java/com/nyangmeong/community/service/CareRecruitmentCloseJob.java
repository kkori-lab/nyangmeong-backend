package com.nyangmeong.community.service;

import org.springframework.stereotype.Component;

import com.nyangmeong.global.batch.BatchJob;
import com.nyangmeong.global.batch.BatchType;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * [펫돌봄 지난 모집 자동 마감 배치]
 * - 매일 00:00 KST, 매칭 없는 모집중 글 중 일정이 지났거나 일정 없이 30일 지난 글을 거래완료로
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CareRecruitmentCloseJob implements BatchJob {

    private final CareRecruitmentService careRecruitmentService;

    @Override
    public BatchType type() {
        return BatchType.CARE_RECRUITMENT_CLOSE;
    }

    @Override
    public String cron() {
        return "0 0 0 * * *";
    }

    @Override
    public Integer execute() {
        int processed = 0;
        for (Long petPrtcRcrtSn : careRecruitmentService.findCloseTargets()) {
            try {
                if (careRecruitmentService.closeExpired(petPrtcRcrtSn)) {
                    processed++;
                }
            } catch (RuntimeException e) {
                log.warn("지난 모집 자동 마감 실패 : petPrtcRcrtSn={}", petPrtcRcrtSn, e);
            }
        }
        log.info("지난 모집 자동 마감 : {}건", processed);
        return processed;
    }
}
