package com.nyangmeong.ai.dto;

import java.time.LocalDate;

import lombok.Data;

/**
 * [관리자 대시보드 일별 AI 대화 수]
 * - 사용자 메시지 수만 세고 내용은 안 읽음
 */
@Data
public class AdminDailyAiChatSummary {
    /** 일자 */
    private LocalDate ymd;
    /** 사용자 메시지 수 */
    private long cnt;
}
