package com.nyangmeong.support.dto;

/**
 * [공지 본문 이미지 업로드 응답]
 * - POST /api/admin/notices/images
 * - 본문에는 ![](/api/files/{atchFileSn}) 한 줄로 넣음
 */
public record AdminNoticeImageResponse(Long atchFileSn) {
}
