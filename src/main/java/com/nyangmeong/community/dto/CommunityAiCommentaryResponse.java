package com.nyangmeong.community.dto;

import java.time.LocalDate;

/**
 * [오늘의 이야기 응답]
 * - 그날 코멘트가 없으면 기본 문구
 */
public record CommunityAiCommentaryResponse(Long cmntyAiCmtrySn, LocalDate cmtryCrtrYmd, String cmtryCn) {
}
