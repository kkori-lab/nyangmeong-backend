package com.nyangmeong.community.dto;

/**
 * [관리자 뉴스 수정 요청]
 * - 보낸 칸만 바꿈
 * - newsTtl/newsCn/atchFileSn은 관리자 등록 기사만 허용
 * - useYn=false면 사용자 뉴스에서 빠짐
 */
public record AdminNewsUpdateRequest(String newsTtl, String newsCn, String newsClsfCd, Long atchFileSn,
        Boolean useYn) {
}

