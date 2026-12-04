package com.nyangmeong.community.dto;

import java.util.List;

/**
 * [관리자 대시보드 게시글 현황]
 * - 정상/블라인드/삭제 글 전부
 */
public record AdminDashboardPostResponse(long totPstCnt, List<AdminRecentPostSummary> recentPsts) {
}
